package com.uniora.ems.service;

import com.uniora.ems.dto.req.EventStaffReq;
import com.uniora.ems.dto.req.RemoveStaffReq;
import com.uniora.ems.dto.req.SearchStaffUserReq;
import com.uniora.ems.dto.req.UpdateAssignmentDatesReq;
import com.uniora.ems.dto.req.UpdateAssignmentRoleReq;
import com.uniora.ems.dto.res.EventStaffRes;
import com.uniora.ems.dto.res.SearchStaffUserRes;
import com.uniora.ems.dto.res.StaffConflictRes;
import com.uniora.ems.chat.ChatSessionRegistry;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.EventStaff;
import com.uniora.ems.entity.StaffIdentity;
import com.uniora.ems.enums.ChatSenderType;
import com.uniora.ems.enums.EventRole;
import com.uniora.ems.enums.StaffActivityAction;
import com.uniora.ems.enums.StaffStatus;
import com.uniora.ems.mapper.EventStaffMapper;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.EventStaffRepository;
import com.uniora.ems.repo.StaffIdentityRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.event.NotificationEvent;
import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import com.uniora.shared_library.exception.AccessDeniedException;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.exception.ResourceAlreadyExistsException;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.messaging.NotificationPublisher;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.cloud.context.config.annotation.RefreshScope;

@Service
@RefreshScope
@RequiredArgsConstructor
public class EventStaffService {

    private final EventStaffRepository eventStaffRepository;
    private final StaffIdentityRepository staffIdentityRepository;
    private final EventRepository eventRepository;
    private final EventStaffMapper eventStaffMapper;
    private final StaffActivityLogService activityLogService;
    private final NotificationPublisher notificationPublisher;
    private final AuthenticatedUser authenticatedUser;
    private final ChatSessionRegistry chatSessionRegistry;
    private final String className = this.getClass().getName();

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    @Transactional
    public Long addStaff(Long eventId, EventStaffReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertIsOrganizer(event);
        EventRole role = EventRole.valueOf(req.getEventRole());

        StaffIdentity identity = findOrCreateIdentity(req.getEmail(), req.getFullName(), req.getPhone());

        boolean duplicateRole = eventStaffRepository.findByEventIdAndStaffIdentityId(eventId, identity.getId()).stream()
                .anyMatch(a -> a.getEventRole() == role && isNonTerminal(a.getStatus()));
        if (duplicateRole) {
            throw new ResourceAlreadyExistsException("This person already has that role for this event");
        }

        // GATE_KEEPER can always scan; for VOLUNTEER the flag is set explicitly by the organizer.
        boolean canScan = role == EventRole.GATE_KEEPER || req.isCanScanTickets();
        EventStaff staff = EventStaff.builder()
                .eventId(eventId)
                .staffIdentityId(identity.getId())
                .eventRole(role)
                .assignmentNote(req.getAssignmentNote())
                .canScanTickets(canScan)
                .status(StaffStatus.INVITED)
                .invitationToken(UUID.randomUUID().toString())
                .invitationExpiresAt(LocalDateTime.of(event.getEndDate(), event.getEndTime()).plusHours(24))
                .assignedBy(authenticatedUser.getId())
                .assignedDate(LocalDateTime.now())
                .build();
        staff = eventStaffRepository.save(staff);

        sendInvitation(event, staff, identity);
        activityLogService.log(eventId, staff.getId(), identity.getId(), identity.getNormalizedEmail(), identity.getPhone(),
                role.name(), StaffActivityAction.STAFF_INVITED, "Invitation sent", authenticatedUser.getId(), "ORGANIZER", null, null);
        return staff.getId();
    }

    public List<EventStaffRes> listStaff(Long eventId, String roleFilter, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertIsOrganizer(event);
        return eventStaffRepository.findByEventId(eventId).stream()
                .filter(s -> roleFilter == null || roleFilter.isBlank() || s.getEventRole().name().equalsIgnoreCase(roleFilter))
                .map(this::toRes)
                .toList();
    }

    public List<EventStaffRes> listActiveStaffForNotification(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        return eventStaffRepository.findByEventId(eventId).stream()
                .filter(s -> isNonTerminal(s.getStatus()))
                .map(this::toRes)
                .toList();
    }

    public EventStaffRes getStaffDetail(Long eventId, Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertIsOrganizer(event);
        EventStaff staff = EntityLookupUtil.findByIdOrThrow(eventStaffRepository, id, "Staff");
        assertBelongsToEvent(staff, eventId);
        return toRes(staff);
    }

    @Transactional
    public Long removeStaff(Long eventId, Long id, RemoveStaffReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertIsOrganizer(event);
        EventStaff staff = EntityLookupUtil.findByIdOrThrow(eventStaffRepository, id, "Staff");
        assertBelongsToEvent(staff, eventId);

        staff.setStatus(StaffStatus.REMOVED);
        staff.setRemovedAt(LocalDateTime.now());
        staff.setRemovedBy(authenticatedUser.getId());
        staff.setRemovalReason(req.getReason());
        eventStaffRepository.save(staff);

        // Kick any live chat session immediately - they lose room access now, not at their
        // next reconnect attempt.
        chatSessionRegistry.disconnectParticipant(eventId, ChatSenderType.STAFF, staff.getStaffIdentityId(),
                "Removed from event");

        StaffIdentity identity = staffIdentityRepository.findById(staff.getStaffIdentityId()).orElse(null);
        activityLogService.log(eventId, staff.getId(), staff.getStaffIdentityId(),
                identity != null ? identity.getNormalizedEmail() : null, identity != null ? identity.getPhone() : null,
                staff.getEventRole().name(), StaffActivityAction.STAFF_REMOVED, req.getReason(), authenticatedUser.getId(), "ORGANIZER", null, null);

        if (identity != null) {
            notificationPublisher.publish(NotificationEvent.builder()
                    .recipientEmail(identity.getNormalizedEmail())
                    .recipientName(identity.getFullName())
                    .templateName(NotificationTemplateName.STAFF_REMOVED)
                    .channels(Set.of(NotificationChannel.EMAIL))
                    .variables(Map.of(
                            "eventTitle", event.getTitle(),
                            "eventRole", staff.getEventRole().name()
                    ))
                    .build());
        }
        return staff.getId();
    }

    @Transactional
    public Long resendInvitation(Long eventId, Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertIsOrganizer(event);
        EventStaff staff = EntityLookupUtil.findByIdOrThrow(eventStaffRepository, id, "Staff");
        assertBelongsToEvent(staff, eventId);
        if (staff.getStatus() != StaffStatus.INVITED) {
            throw new BadRequestException("Can only resend an invitation that is still pending");
        }
        StaffIdentity identity = EntityLookupUtil.findByIdOrThrow(staffIdentityRepository, staff.getStaffIdentityId(), "Staff identity");
        sendInvitation(event, staff, identity);
        activityLogService.log(eventId, staff.getId(), identity.getId(), identity.getNormalizedEmail(), identity.getPhone(),
                staff.getEventRole().name(), StaffActivityAction.INVITATION_RESENT, "Invitation resent", authenticatedUser.getId(), "ORGANIZER", null, null);
        return staff.getId();
    }

    @Transactional
    public Long updateAssignmentDates(Long eventId, Long id, UpdateAssignmentDatesReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertIsOrganizer(event);
        EventStaff staff = EntityLookupUtil.findByIdOrThrow(eventStaffRepository, id, "Staff");
        assertBelongsToEvent(staff, eventId);
        if (req.getAssignmentStartAt() != null && req.getAssignmentEndAt() != null
                && req.getAssignmentStartAt().isAfter(req.getAssignmentEndAt())) {
            throw new BadRequestException("Assignment start must be before assignment end");
        }
        staff.setAssignmentStartAt(req.getAssignmentStartAt());
        staff.setAssignmentEndAt(req.getAssignmentEndAt());
        eventStaffRepository.save(staff);
        activityLogService.log(eventId, staff.getId(), staff.getStaffIdentityId(), null, null, staff.getEventRole().name(),
                StaffActivityAction.ASSIGNMENT_UPDATED, "Assignment dates updated", authenticatedUser.getId(), "ORGANIZER", null, null);
        return staff.getId();
    }

    @Transactional
    public Long updateAssignmentRole(Long eventId, Long id, UpdateAssignmentRoleReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertIsOrganizer(event);
        EventStaff staff = EntityLookupUtil.findByIdOrThrow(eventStaffRepository, id, "Staff");
        assertBelongsToEvent(staff, eventId);
        staff.setEventRole(EventRole.valueOf(req.getEventRole()));
        staff.setAssignmentNote(req.getAssignmentNote());
        eventStaffRepository.save(staff);
        activityLogService.log(eventId, staff.getId(), staff.getStaffIdentityId(), null, null, staff.getEventRole().name(),
                StaffActivityAction.ASSIGNMENT_UPDATED, "Role/duties updated", authenticatedUser.getId(), "ORGANIZER", null, null);
        return staff.getId();
    }

    @Transactional
    public boolean toggleScanPermission(Long eventId, Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertIsOrganizer(event);
        EventStaff staff = EntityLookupUtil.findByIdOrThrow(eventStaffRepository, id, "Staff");
        assertBelongsToEvent(staff, eventId);
        if (staff.getEventRole() == EventRole.GATE_KEEPER) {
            throw new BadRequestException("Gate keepers always have scan permission — this cannot be changed");
        }
        staff.setCanScanTickets(!staff.isCanScanTickets());
        eventStaffRepository.save(staff);
        return staff.isCanScanTickets();
    }

    public SearchStaffUserRes searchUser(Long eventId, SearchStaffUserReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertIsOrganizer(event);

        String normalized = StaffIdentity.normalizeEmail(req.getSearchValue());
        StaffIdentity identity = staffIdentityRepository.findByNormalizedEmail(normalized).orElse(null);

        if (identity == null) {
            return SearchStaffUserRes.builder().found(false).conflicts(List.of()).build();
        }
        List<StaffConflictRes> conflicts = eventStaffMapper.findConflicts(
                identity.getId(), event.getStartDate(), event.getEndDate(), eventId);
        return SearchStaffUserRes.builder()
                .found(true)
                .staffIdentityId(identity.getId())
                .fullName(identity.getFullName())
                .email(identity.getNormalizedEmail())
                .phone(identity.getPhone())
                .conflicts(conflicts)
                .build();
    }

    private StaffIdentity findOrCreateIdentity(String email, String fullName, String phone) {
        String normalized = StaffIdentity.normalizeEmail(email);
        StaffIdentity identity = staffIdentityRepository.findByNormalizedEmail(normalized).orElse(null);
        if (identity == null) {
            identity = StaffIdentity.builder()
                    .normalizedEmail(normalized)
                    .fullName(fullName)
                    .phone(phone)
                    .build();
        } else {
            identity.setFullName(fullName);
            if (phone != null && !phone.isBlank()) {
                identity.setPhone(phone);
            }
        }
        return staffIdentityRepository.save(identity);
    }

    private void sendInvitation(Event event, EventStaff staff, StaffIdentity identity) {
        String acceptLink = frontendUrl + "/staff-access?token=" + staff.getInvitationToken();
        notificationPublisher.publish(NotificationEvent.builder()
                .recipientEmail(identity.getNormalizedEmail())
                .recipientName(identity.getFullName())
                .templateName(NotificationTemplateName.STAFF_INVITATION)
                .channels(Set.of(NotificationChannel.EMAIL))
                .variables(Map.of(
                        "eventTitle", event.getTitle(),
                        "eventRole", staff.getEventRole().name(),
                        "staffAccessLink", acceptLink
                ))
                .build());
    }

    private boolean isNonTerminal(StaffStatus status) {
        return status != StaffStatus.DECLINED && status != StaffStatus.REMOVED
                && status != StaffStatus.EXPIRED && status != StaffStatus.CANCELLED;
    }

    private void assertIsOrganizer(Event event) {
        if (!event.getOrganizerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("Only the event organizer can manage staff for this event");
        }
    }

    private void assertBelongsToEvent(EventStaff staff, Long eventId) {
        if (!staff.getEventId().equals(eventId)) {
            throw new ResourceNotFoundException("Staff member not found for this event");
        }
    }

    private EventStaffRes toRes(EventStaff staff) {
        StaffIdentity identity = staffIdentityRepository.findById(staff.getStaffIdentityId()).orElse(null);
        return EventStaffRes.builder()
                .id(staff.getId())
                .eventId(staff.getEventId())
                .staffIdentityId(staff.getStaffIdentityId())
                .fullName(identity != null ? identity.getFullName() : null)
                .email(identity != null ? identity.getNormalizedEmail() : null)
                .phone(identity != null ? identity.getPhone() : null)
                .eventRole(staff.getEventRole().name())
                .assignmentNote(staff.getAssignmentNote())
                .canScanTickets(staff.isCanScanTickets())
                .status(staff.getStatus().name())
                .assignmentStartAt(staff.getAssignmentStartAt())
                .assignmentEndAt(staff.getAssignmentEndAt())
                .assignedDate(staff.getAssignedDate())
                .respondedAt(staff.getRespondedAt())
                .removedAt(staff.getRemovedAt())
                .removalReason(staff.getRemovalReason())
                .isActive(staff.isActive())
                .build();
    }
}
