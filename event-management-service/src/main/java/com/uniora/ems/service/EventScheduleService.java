package com.uniora.ems.service;

import com.uniora.ems.dto.req.EventScheduleReq;
import com.uniora.ems.dto.res.EventScheduleRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.EventSchedule;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.EventScheduleRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.exception.AccessDeniedException;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import com.uniora.shared_library.utils.common.NullAwareBeanUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventScheduleService {

    private final EventScheduleRepository eventScheduleRepository;
    private final EventRepository eventRepository;
    private final NullAwareBeanUtils nullAwareBeanUtils;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

    @Transactional
    public Long saveSchedule(Long eventId, EventScheduleReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertOwnership(event);
        validateTimes(req);

        EventSchedule schedule;
        if (req.getId() != null) {
            schedule = EntityLookupUtil.findByIdOrThrow(eventScheduleRepository, req.getId(), "Schedule");
            assertBelongsToEvent(schedule, eventId);
        } else {
            schedule = new EventSchedule();
            schedule.setEventId(eventId);
        }
        nullAwareBeanUtils.copyNonNullProperties(req, schedule);
        if (req.getDisplayOrder() != null) {
            schedule.setDisplayOrder(req.getDisplayOrder());
        }
        return eventScheduleRepository.save(schedule).getId();
    }

    public Long deleteSchedule(Long eventId, Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertOwnership(event);
        EventSchedule schedule = EntityLookupUtil.findByIdOrThrow(eventScheduleRepository, id, "Schedule");
        assertBelongsToEvent(schedule, eventId);
        eventScheduleRepository.deleteById(id);
        return id;
    }

    public List<EventScheduleRes> listSchedule(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EntityLookupUtil.existsByIdOrThrow(eventRepository, eventId, "Event");
        return eventScheduleRepository.findByEventIdOrderBySessionDateAscStartTimeAscDisplayOrderAsc(eventId).stream()
                .map(this::toRes)
                .toList();
    }

    private void validateTimes(EventScheduleReq req) {
        if (!req.getEndTime().isAfter(req.getStartTime())) {
            throw new BadRequestException("Session end time must be after start time");
        }
    }

    private void assertOwnership(Event event) {
        if (!event.getOrganizerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("You can only manage schedule for your own events");
        }
    }

    private void assertBelongsToEvent(EventSchedule schedule, Long eventId) {
        if (!schedule.getEventId().equals(eventId)) {
            throw new ResourceNotFoundException("Schedule item not found for this event");
        }
    }

    private EventScheduleRes toRes(EventSchedule schedule) {
        return EventScheduleRes.builder()
                .id(schedule.getId())
                .eventId(schedule.getEventId())
                .title(schedule.getTitle())
                .description(schedule.getDescription())
                .sessionDate(schedule.getSessionDate())
                .startTime(schedule.getStartTime())
                .endTime(schedule.getEndTime())
                .locationDetail(schedule.getLocationDetail())
                .speakerName(schedule.getSpeakerName())
                .speakerTitle(schedule.getSpeakerTitle())
                .speakerImageId(schedule.getSpeakerImageId())
                .displayOrder(schedule.getDisplayOrder())
                .isActive(schedule.isActive())
                .build();
    }
}
