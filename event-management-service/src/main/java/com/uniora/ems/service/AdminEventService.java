package com.uniora.ems.service;

import com.uniora.ems.dto.req.AdminEventFilterReq;
import com.uniora.ems.dto.req.ApproveEventReq;
import com.uniora.ems.dto.req.ForceStatusChangeReq;
import com.uniora.ems.dto.res.EventListRes;
import com.uniora.ems.dto.res.EventRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.enums.EventStatus;
import com.uniora.ems.mapper.EventMapper;
import com.uniora.ems.repo.EventRepository;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.event.NotificationEvent;
import com.uniora.shared_library.dto.res.PaginatedRes;
import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.messaging.NotificationPublisher;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import com.uniora.shared_library.utils.handler.PaginatedResHandler;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminEventService {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private final NotificationPublisher notificationPublisher;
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
    public Long approveEvent(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, id, "Event");
        if (event.getStatus() != EventStatus.PENDING_APPROVAL) {
            throw new BadRequestException("Only events pending approval can be approved");
        }
        event.setStatus(EventStatus.PUBLISHED);
        event.setRejectionReason(null);
        eventRepository.save(event);
        notificationPublisher.publish(NotificationEvent.builder()
                .userId(event.getOrganizerId())
                .templateName(NotificationTemplateName.EVENT_APPROVED)
                .channels(Set.of(NotificationChannel.EMAIL, NotificationChannel.IN_APP))
                .variables(Map.of("eventTitle", event.getTitle()))
                .build());
        return event.getId();
    }

    @Transactional
    public Long rejectEvent(Long id, ApproveEventReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, id, "Event");
        if (event.getStatus() != EventStatus.PENDING_APPROVAL) {
            throw new BadRequestException("Only events pending approval can be rejected");
        }
        event.setStatus(EventStatus.DRAFT);
        event.setRejectionReason(req.getReason());
        eventRepository.save(event);
        notificationPublisher.publish(NotificationEvent.builder()
                .userId(event.getOrganizerId())
                .templateName(NotificationTemplateName.EVENT_REJECTED)
                .channels(Set.of(NotificationChannel.EMAIL, NotificationChannel.IN_APP))
                .variables(Map.of("eventTitle", event.getTitle(), "rejectionReason", req.getReason()))
                .build());
        return event.getId();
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
