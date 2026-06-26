package com.uniora.ems.service;

import com.uniora.ems.dto.req.SubmitFeedbackReq;
import com.uniora.ems.dto.res.FeedbackRes;
import com.uniora.ems.dto.res.FeedbackSummaryRes;
import com.uniora.ems.entity.Booking;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.EventFeedback;
import com.uniora.ems.enums.BookingStatus;
import com.uniora.ems.enums.EventStatus;
import com.uniora.ems.repo.BookingRepository;
import com.uniora.ems.repo.EventFeedbackRepository;
import com.uniora.ems.repo.EventRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final EventFeedbackRepository eventFeedbackRepository;
    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

    @Transactional
    public Long submit(Long eventId, SubmitFeedbackReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Long customerId = authenticatedUser.getId();

        if (eventFeedbackRepository.findByEventIdAndCustomerId(eventId, customerId).isPresent()) {
            throw new BadRequestException("You have already submitted feedback for this event");
        }

        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        if (event.getStatus() != EventStatus.COMPLETED) {
            throw new BadRequestException("You can only review events after they have been completed");
        }

        Booking attendedBooking = bookingRepository.findByEventId(eventId).stream()
                .filter(b -> b.getCustomerId().equals(customerId) && b.getStatus() == BookingStatus.CONFIRMED)
                .findFirst()
                .orElseThrow(() -> new BadRequestException("You can only review events you attended"));

        EventFeedback feedback = EventFeedback.builder()
                .eventId(eventId)
                .bookingId(attendedBooking.getId())
                .customerId(customerId)
                .customerName(attendedBooking.getContactName())
                .rating(req.getRating())
                .comment(req.getComment())
                .build();
        return eventFeedbackRepository.save(feedback).getId();
    }

    public List<FeedbackRes> listForEvent(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return eventFeedbackRepository.findByEventId(eventId).stream()
                .sorted((a, b) -> b.getId().compareTo(a.getId()))
                .map(f -> FeedbackRes.builder()
                        .id(f.getId())
                        .eventId(f.getEventId())
                        .customerName(f.getCustomerName())
                        .rating(f.getRating())
                        .comment(f.getComment())
                        .createdDate(f.getCreatedDate())
                        .build())
                .toList();
    }

    public FeedbackSummaryRes getSummary(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        List<EventFeedback> all = eventFeedbackRepository.findByEventId(eventId);
        double avg = all.isEmpty() ? 0.0 : all.stream().mapToInt(EventFeedback::getRating).average().orElse(0.0);
        return FeedbackSummaryRes.builder().averageRating(avg).totalCount(all.size()).build();
    }
}
