package com.uniora.ems.service;

import com.uniora.ems.dto.req.AddEventImagesReq;
import com.uniora.ems.dto.req.EventImageItemReq;
import com.uniora.ems.dto.req.ReorderImagesReq;
import com.uniora.ems.dto.res.EventImageRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.EventImage;
import com.uniora.ems.enums.ImageType;
import com.uniora.ems.repo.EventImageRepository;
import com.uniora.ems.repo.EventRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.exception.AccessDeniedException;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventImageService {

    private final EventImageRepository eventImageRepository;
    private final EventRepository eventRepository;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

    @Transactional
    public List<Long> addImages(Long eventId, AddEventImagesReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertOwnership(event);

        List<Long> ids = req.getImages().stream().map(item -> saveImage(event, item)).toList();
        return ids;
    }

    public Long deleteImage(Long eventId, Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertOwnership(event);
        EventImage image = EntityLookupUtil.findByIdOrThrow(eventImageRepository, id, "Event image");
        assertBelongsToEvent(image, eventId);
        eventImageRepository.deleteById(id);
        return id;
    }

    @Transactional
    public boolean reorderImages(Long eventId, ReorderImagesReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertOwnership(event);

        for (int i = 0; i < req.getImageIds().size(); i++) {
            EventImage image = EntityLookupUtil.findByIdOrThrow(eventImageRepository, req.getImageIds().get(i), "Event image");
            assertBelongsToEvent(image, eventId);
            image.setDisplayOrder(i);
            eventImageRepository.save(image);
        }
        return true;
    }

    public List<EventImageRes> listImages(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EntityLookupUtil.existsByIdOrThrow(eventRepository, eventId, "Event");
        return eventImageRepository.findByEventIdOrderByDisplayOrderAsc(eventId).stream().map(this::toRes).toList();
    }

    private Long saveImage(Event event, EventImageItemReq item) {
        ImageType imageType = ImageType.valueOf(item.getImageType());
        EventImage image = EventImage.builder()
                .eventId(event.getId())
                .storedObjectId(item.getStoredObjectId())
                .imageType(imageType)
                .displayOrder(item.getDisplayOrder() != null ? item.getDisplayOrder() : 0)
                .caption(item.getCaption())
                .build();
        image = eventImageRepository.save(image);

        if (imageType == ImageType.COVER) {
            event.setCoverImageId(item.getStoredObjectId());
            eventRepository.save(event);
        }
        return image.getId();
    }

    private void assertOwnership(Event event) {
        if (!event.getOrganizerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("You can only manage images for your own events");
        }
    }

    private void assertBelongsToEvent(EventImage image, Long eventId) {
        if (!image.getEventId().equals(eventId)) {
            throw new ResourceNotFoundException("Event image not found for this event");
        }
    }

    private EventImageRes toRes(EventImage image) {
        return EventImageRes.builder()
                .id(image.getId())
                .eventId(image.getEventId())
                .storedObjectId(image.getStoredObjectId())
                .imageType(image.getImageType().name())
                .displayOrder(image.getDisplayOrder())
                .caption(image.getCaption())
                .isActive(image.isActive())
                .build();
    }
}
