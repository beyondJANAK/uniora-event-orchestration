package com.uniora.ems.service;

import com.uniora.ems.client.AuthServiceClient;
import com.uniora.ems.dto.req.EventStaffReq;
import com.uniora.ems.dto.req.RemoveStaffReq;
import com.uniora.ems.dto.req.SearchStaffUserReq;
import com.uniora.ems.dto.res.AuthUserRes;
import com.uniora.ems.dto.res.EventStaffRes;
import com.uniora.ems.dto.res.SearchStaffUserRes;
import com.uniora.ems.dto.res.StaffConflictRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.EventStaff;
import com.uniora.ems.enums.EventRole;
import com.uniora.ems.enums.StaffStatus;
import com.uniora.ems.mapper.EventStaffMapper;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.EventStaffRepository;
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

@Service
@RequiredArgsConstructor
public class EventStaffService {

    private final EventStaffRepository eventStaffRepository;
    private final EventRepository eventRepository;
    private final EventStaffMapper eventStaffMapper;
    private final AuthServiceClient authServiceClient;
    private final NotificationPublisher notificationPublisher;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    @Transactional
    public Long addStaff(Long eventId, EventStaffReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        EventRole role = EventRole.valueOf(req.getEventRole());
        assertCanAssign(event, role);

        if (eventStaffRepository.existsByEventIdAndEmailIgnoreCase(eventId, req.getEmail())) {
            throw new ResourceAlreadyExistsException("This person is already assigned to this event");
        }

        AuthUserRes authUser = authServiceClient.searchByEmailOrPhone(req.getEmail());

        EventStaff staff = EventStaff.builder()
                .eventId(eventId)
                .userId(authUser != null ? authUser.getId() : null)
                .fullName(req.getFullName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .eventRole(role)
                .assignmentNote(req.getAssignmentNote())
                .status(StaffStatus.INVITED)
                .accessToken(UUID.randomUUID().toString())
                .accessExpiresAt(LocalDateTime.of(event.getEndDate(), event.getEndTime()).plusHours(24))
                .assignedBy(authenticatedUser.getId())
                .assignedDate(LocalDateTime.now())
                .build();
        staff = eventStaffRepository.save(staff);

        sendInvitation(event, staff);
        return staff.getId();
    }

    public List<EventStaffRes> listStaff(Long eventId, String roleFilter, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertCanView(event);
        return eventStaffRepository.findByEventId(eventId).stream()
                .filter(s -> roleFilter == null || roleFilter.isBlank() || s.getEventRole().name().equalsIgnoreCase(roleFilter))
                .map(this::toRes)
                .toList();
    }

    public EventStaffRes getStaffDetail(Long eventId, Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertCanView(event);
        EventStaff staff = EntityLookupUtil.findByIdOrThrow(eventStaffRepository, id, "Staff");
        assertBelongsToEvent(staff, eventId);
        return toRes(staff);
    }

    @Transactional
    public Long removeStaff(Long eventId, Long id, RemoveStaffReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        EventStaff staff = EntityLookupUtil.findByIdOrThrow(eventStaffRepository, id, "Staff");
        assertBelongsToEvent(staff, eventId);
        assertCanRemove(event, staff.getEventRole());

        staff.setStatus(StaffStatus.REMOVED);
        staff.setRemovedAt(LocalDateTime.now());
        staff.setRemovedBy(authenticatedUser.getId());
        staff.setRemovalReason(req.getReason());
        return eventStaffRepository.save(staff).getId();
    }

    @Transactional
    public Long resendInvitation(Long eventId, Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        EventStaff staff = EntityLookupUtil.findByIdOrThrow(eventStaffRepository, id, "Staff");
        assertBelongsToEvent(staff, eventId);
        assertCanAssign(event, staff.getEventRole());
        if (staff.getStatus() != StaffStatus.INVITED) {
            throw new BadRequestException("Can only resend an invitation that is still pending");
        }
        sendInvitation(event, staff);
        return staff.getId();
    }

    public SearchStaffUserRes searchUser(Long eventId, SearchStaffUserReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertCanView(event);

        AuthUserRes authUser = authServiceClient.searchByEmailOrPhone(req.getSearchValue());
        List<StaffConflictRes> conflicts = eventStaffMapper.findConflicts(
                authUser != null ? authUser.getId() : null,
                authUser != null ? authUser.getEmail() : req.getSearchValue(),
                event.getStartDate(), event.getEndDate(), eventId);

        if (authUser == null) {
            return SearchStaffUserRes.builder().found(false).conflicts(conflicts).build();
        }
        return SearchStaffUserRes.builder()
                .found(true)
                .userId(authUser.getId())
                .fullName(authUser.getFullName())
                .email(authUser.getEmail())
                .phone(authUser.getPhoneNumber())
                .conflicts(conflicts)
                .build();
    }

    private void sendInvitation(Event event, EventStaff staff) {
        String accessLink = frontendUrl + "/staff-access?token=" + staff.getAccessToken();
        notificationPublisher.publish(NotificationEvent.builder()
                .userId(staff.getUserId())
                .recipientEmail(staff.getEmail())
                .recipientName(staff.getFullName())
                .templateName(NotificationTemplateName.STAFF_INVITATION)
                .channels(Set.of(NotificationChannel.EMAIL))
                .variables(Map.of(
                        "eventTitle", event.getTitle(),
                        "eventRole", staff.getEventRole().name(),
                        "staffAccessLink", accessLink
                ))
                .build());
    }

    private void assertCanAssign(Event event, EventRole role) {
        boolean isOrganizer = event.getOrganizerId().equals(authenticatedUser.getId());
        if (role == EventRole.EVENT_MANAGER) {
            if (!isOrganizer) {
                throw new AccessDeniedException("Only the event organizer can assign event managers");
            }
            return;
        }
        if (!isOrganizer && !isActiveManager(event.getId())) {
            throw new AccessDeniedException("Only the organizer or an active event manager can assign volunteers or ticket inspectors");
        }
    }

    private void assertCanRemove(Event event, EventRole role) {
        boolean isOrganizer = event.getOrganizerId().equals(authenticatedUser.getId());
        if (isOrganizer) {
            return;
        }
        if (role == EventRole.EVENT_MANAGER) {
            throw new AccessDeniedException("Only the event organizer can remove an event manager");
        }
        if (!isActiveManager(event.getId())) {
            throw new AccessDeniedException("Only the organizer or an active event manager can remove staff");
        }
    }

    private void assertCanView(Event event) {
        if (event.getOrganizerId().equals(authenticatedUser.getId())) {
            return;
        }
        if (!isActiveManager(event.getId()) && !isActiveStaff(event.getId())) {
            throw new AccessDeniedException("You do not have access to this event's staff");
        }
    }

    private boolean isActiveStaff(Long eventId) {
        return eventStaffRepository.findByEventId(eventId).stream()
                .anyMatch(s -> s.getStatus() == StaffStatus.ACTIVE && s.getUserId() != null && s.getUserId().equals(authenticatedUser.getId()));
    }

    private boolean isActiveManager(Long eventId) {
        return eventStaffRepository.findByEventId(eventId).stream()
                .anyMatch(s -> s.getEventRole() == EventRole.EVENT_MANAGER
                        && s.getStatus() == StaffStatus.ACTIVE
                        && s.getUserId() != null
                        && s.getUserId().equals(authenticatedUser.getId()));
    }

    private void assertBelongsToEvent(EventStaff staff, Long eventId) {
        if (!staff.getEventId().equals(eventId)) {
            throw new ResourceNotFoundException("Staff member not found for this event");
        }
    }

    private EventStaffRes toRes(EventStaff staff) {
        return EventStaffRes.builder()
                .id(staff.getId())
                .eventId(staff.getEventId())
                .userId(staff.getUserId())
                .fullName(staff.getFullName())
                .email(staff.getEmail())
                .phone(staff.getPhone())
                .eventRole(staff.getEventRole().name())
                .assignmentNote(staff.getAssignmentNote())
                .status(staff.getStatus().name())
                .assignedDate(staff.getAssignedDate())
                .respondedAt(staff.getRespondedAt())
                .removedAt(staff.getRemovedAt())
                .removalReason(staff.getRemovalReason())
                .isActive(staff.isActive())
                .build();
    }
}
