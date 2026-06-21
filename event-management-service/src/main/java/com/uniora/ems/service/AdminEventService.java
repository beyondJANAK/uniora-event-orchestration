package com.uniora.ems.service;

import com.uniora.ems.dto.req.AdminEventFilterReq;
import com.uniora.ems.dto.req.ForceStatusChangeReq;
import com.uniora.ems.dto.res.EventListRes;
import com.uniora.ems.dto.res.EventRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.enums.EventStatus;
import com.uniora.ems.mapper.EventMapper;
import com.uniora.ems.repo.EventRepository;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.res.PaginatedRes;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import com.uniora.shared_library.utils.handler.PaginatedResHandler;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminEventService {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private final String className = this.getClass().getName();

    public PaginatedRes<EventListRes> listAllEvents(AdminEventFilterReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PaginatedResHandler.getPaginatedData(eventMapper.adminListEvents(req.getSearchValue(), req.getStatus(), req.getPagination()));
    }

    public EventRes getFullDetail(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return eventMapper.findDetailById(id).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
    }

    @Transactional
    public Long toggleFeatured(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, id, "Event");
        event.setFeatured(!event.isFeatured());
        return eventRepository.save(event).getId();
    }

    @Transactional
    public Long forceStatusChange(Long id, ForceStatusChangeReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, id, "Event");
        EventStatus newStatus = EventStatus.valueOf(req.getStatus());

        event.setStatus(newStatus);
        if (newStatus == EventStatus.CANCELLED) {
            event.setCancellationReason(req.getReason());
            event.setCancelledAt(LocalDateTime.now());
        } else if (newStatus == EventStatus.COMPLETED) {
            event.setCompletedAt(LocalDateTime.now());
        }
        return eventRepository.save(event).getId();
    }
}
