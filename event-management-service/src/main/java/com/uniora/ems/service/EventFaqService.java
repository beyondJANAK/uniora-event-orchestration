package com.uniora.ems.service;

import com.uniora.ems.dto.req.EventFaqReq;
import com.uniora.ems.dto.res.EventFaqRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.EventFaq;
import com.uniora.ems.repo.EventFaqRepository;
import com.uniora.ems.repo.EventRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.exception.AccessDeniedException;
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
public class EventFaqService {

    private final EventFaqRepository eventFaqRepository;
    private final EventRepository eventRepository;
    private final NullAwareBeanUtils nullAwareBeanUtils;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

    @Transactional
    public Long saveFaq(Long eventId, EventFaqReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertOwnership(event);

        EventFaq faq;
        if (req.getId() != null) {
            faq = EntityLookupUtil.findByIdOrThrow(eventFaqRepository, req.getId(), "FAQ");
            assertBelongsToEvent(faq, eventId);
        } else {
            faq = new EventFaq();
            faq.setEventId(eventId);
        }
        nullAwareBeanUtils.copyNonNullProperties(req, faq);
        if (req.getDisplayOrder() != null) {
            faq.setDisplayOrder(req.getDisplayOrder());
        }
        return eventFaqRepository.save(faq).getId();
    }

    public Long deleteFaq(Long eventId, Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertOwnership(event);
        EventFaq faq = EntityLookupUtil.findByIdOrThrow(eventFaqRepository, id, "FAQ");
        assertBelongsToEvent(faq, eventId);
        eventFaqRepository.deleteById(id);
        return id;
    }

    public List<EventFaqRes> listFaqs(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EntityLookupUtil.existsByIdOrThrow(eventRepository, eventId, "Event");
        return eventFaqRepository.findByEventIdOrderByDisplayOrderAsc(eventId).stream().map(this::toRes).toList();
    }

    private void assertOwnership(Event event) {
        if (!event.getOrganizerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("You can only manage FAQs for your own events");
        }
    }

    private void assertBelongsToEvent(EventFaq faq, Long eventId) {
        if (!faq.getEventId().equals(eventId)) {
            throw new ResourceNotFoundException("FAQ not found for this event");
        }
    }

    private EventFaqRes toRes(EventFaq faq) {
        return EventFaqRes.builder()
                .id(faq.getId())
                .eventId(faq.getEventId())
                .question(faq.getQuestion())
                .answer(faq.getAnswer())
                .displayOrder(faq.getDisplayOrder())
                .isActive(faq.isActive())
                .build();
    }
}
