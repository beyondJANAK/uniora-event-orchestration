package com.uniora.ems.service;

import com.uniora.ems.dto.res.StaffAccessInfoRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.EventStaff;
import com.uniora.ems.entity.Venue;
import com.uniora.ems.enums.StaffStatus;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.EventStaffRepository;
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

@Service
@RequiredArgsConstructor
public class StaffAccessService {

    private final EventStaffRepository eventStaffRepository;
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final String className = this.getClass().getName();

    public StaffAccessInfoRes validateToken(String token, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EventStaff staff = eventStaffRepository.findByAccessToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid invitation link"));
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, staff.getEventId(), "Event");
        String venueName = event.getVenueId() != null
                ? venueRepository.findById(event.getVenueId()).map(Venue::getName).orElse(null)
                : null;
        boolean expired = staff.getAccessExpiresAt() != null && LocalDateTime.now().isAfter(staff.getAccessExpiresAt());

        return StaffAccessInfoRes.builder()
                .staffId(staff.getId())
                .eventTitle(event.getTitle())
                .eventStartDate(event.getStartDate())
                .eventEndDate(event.getEndDate())
                .venueName(venueName)
                .eventRole(staff.getEventRole().name())
                .fullName(staff.getFullName())
                .status(staff.getStatus().name())
                .expired(expired)
                .build();
    }

    @Transactional
    public Long accept(String token, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EventStaff staff = getRespondableStaff(token);
        staff.setStatus(StaffStatus.ACTIVE);
        staff.setRespondedAt(LocalDateTime.now());
        return eventStaffRepository.save(staff).getId();
    }

    @Transactional
    public Long decline(String token, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EventStaff staff = getRespondableStaff(token);
        staff.setStatus(StaffStatus.DECLINED);
        staff.setRespondedAt(LocalDateTime.now());
        return eventStaffRepository.save(staff).getId();
    }

    private EventStaff getRespondableStaff(String token) {
        EventStaff staff = eventStaffRepository.findByAccessToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid invitation link"));
        if (staff.getStatus() != StaffStatus.INVITED) {
            throw new BadRequestException("This invitation has already been responded to");
        }
        if (staff.getAccessExpiresAt() != null && LocalDateTime.now().isAfter(staff.getAccessExpiresAt())) {
            throw new BadRequestException("This invitation has expired");
        }
        return staff;
    }
}
