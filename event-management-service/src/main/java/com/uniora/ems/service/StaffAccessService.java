package com.uniora.ems.service;

import com.uniora.ems.dto.res.StaffAccessInfoRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.EventStaff;
import com.uniora.ems.entity.StaffIdentity;
import com.uniora.ems.entity.Venue;
import com.uniora.ems.enums.StaffActivityAction;
import com.uniora.ems.enums.StaffStatus;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.EventStaffRepository;
import com.uniora.ems.repo.StaffIdentityRepository;
import com.uniora.ems.repo.VenueRepository;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Powers the public invitation accept/decline link only. This is intentionally NOT a login
 * mechanism - staff authenticate separately via email + OTP (see StaffOtpService). The
 * invitation token is single-use and expires once responded to or once invitationExpiresAt
 * passes.
 */
@Service
@RequiredArgsConstructor
public class StaffAccessService {

    private final EventStaffRepository eventStaffRepository;
    private final StaffIdentityRepository staffIdentityRepository;
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final StaffActivityLogService activityLogService;
    private final String className = this.getClass().getName();

    public StaffAccessInfoRes validateToken(String token, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EventStaff staff = eventStaffRepository.findByInvitationToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid invitation link"));
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, staff.getEventId(), "Event");
        StaffIdentity identity = EntityLookupUtil.findByIdOrThrow(staffIdentityRepository, staff.getStaffIdentityId(), "Staff identity");
        String venueName = event.getVenueId() != null
                ? venueRepository.findById(event.getVenueId()).map(Venue::getName).orElse(null)
                : null;
        boolean expired = staff.getInvitationExpiresAt() != null && LocalDateTime.now().isAfter(staff.getInvitationExpiresAt());

        return StaffAccessInfoRes.builder()
                .staffId(staff.getId())
                .eventTitle(event.getTitle())
                .eventStartDate(event.getStartDate())
                .eventEndDate(event.getEndDate())
                .venueName(venueName)
                .eventRole(staff.getEventRole().name())
                .fullName(identity.getFullName())
                .status(staff.getStatus().name())
                .expired(expired)
                .build();
    }

    @Transactional
    public Long accept(String token, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EventStaff staff = getRespondableStaff(token);
        staff.setStatus(StaffStatus.ACCEPTED);
        staff.setRespondedAt(LocalDateTime.now());
        eventStaffRepository.save(staff);
        logResponse(staff, StaffActivityAction.INVITATION_ACCEPTED, "Invitation accepted");
        return staff.getId();
    }

    @Transactional
    public Long decline(String token, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EventStaff staff = getRespondableStaff(token);
        staff.setStatus(StaffStatus.DECLINED);
        staff.setRespondedAt(LocalDateTime.now());
        eventStaffRepository.save(staff);
        logResponse(staff, StaffActivityAction.INVITATION_DECLINED, "Invitation declined");
        return staff.getId();
    }

    private EventStaff getRespondableStaff(String token) {
        EventStaff staff = eventStaffRepository.findByInvitationToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid invitation link"));
        if (staff.getStatus() != StaffStatus.INVITED) {
            throw new BadRequestException("This invitation has already been responded to");
        }
        if (staff.getInvitationExpiresAt() != null && LocalDateTime.now().isAfter(staff.getInvitationExpiresAt())) {
            throw new BadRequestException("This invitation has expired");
        }
        return staff;
    }

    private void logResponse(EventStaff staff, StaffActivityAction action, String description) {
        StaffIdentity identity = staffIdentityRepository.findById(staff.getStaffIdentityId()).orElse(null);
        activityLogService.log(staff.getEventId(), staff.getId(), staff.getStaffIdentityId(),
                identity != null ? identity.getNormalizedEmail() : null, identity != null ? identity.getPhone() : null,
                staff.getEventRole().name(), action, description, staff.getStaffIdentityId(), "STAFF", null, null);
    }
}
