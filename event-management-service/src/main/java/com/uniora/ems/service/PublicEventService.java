package com.uniora.ems.service;

import com.uniora.ems.dto.req.EventSearchReq;
import com.uniora.ems.dto.res.EventRes;
import com.uniora.ems.dto.res.PublicEventDetailRes;
import com.uniora.ems.dto.res.PublicEventListRes;
import com.uniora.ems.dto.res.VenueRes;
import com.uniora.ems.entity.EventTag;
import com.uniora.ems.mapper.EventMapper;
import com.uniora.ems.mapper.VenueMapper;
import com.uniora.ems.repo.EventTagRepository;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.res.PaginatedRes;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import com.uniora.shared_library.utils.handler.PaginatedResHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PublicEventService {

    private static final Set<String> PUBLICLY_VISIBLE_STATUSES = Set.of("PUBLISHED", "ONGOING", "SOLD_OUT", "COMPLETED");
    // Cancelled events stay reachable by direct link (detail page only) so old bookmarks/shared
    // links can show a clear "this event was cancelled" state instead of a 404.
    private static final Set<String> DETAIL_VISIBLE_STATUSES = Set.of("PUBLISHED", "ONGOING", "SOLD_OUT", "COMPLETED", "CANCELLED");

    private final EventMapper eventMapper;
    private final EventTagRepository eventTagRepository;
    private final VenueMapper venueMapper;
    private final TicketTypeService ticketTypeService;
    private final EventScheduleService eventScheduleService;
    private final EventFaqService eventFaqService;
    private final EventImageService eventImageService;
    private final String className = this.getClass().getName();

    public PaginatedRes<PublicEventListRes> search(EventSearchReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        if (req.getSearchValue() == null || req.getSearchValue().isBlank()) {
            return PaginatedResHandler.getPaginatedData(eventMapper.search(
                    req.getSearchValue(), req.getCategoryId(), req.getEventTypeId(), req.getCity(),
                    req.getStartDate(), req.getEndDate(), req.getIsFree(), req.getIsFeatured(),
                    req.getMinPrice(), req.getMaxPrice(), req.getSortBy(), req.getPagination()));
        }
        return PaginatedResHandler.getPaginatedData(eventMapper.searchByKeyword(
                req.getSearchValue(), req.getCategoryId(), req.getEventTypeId(), req.getCity(),
                req.getStartDate(), req.getEndDate(), req.getIsFree(), req.getIsFeatured(),
                req.getMinPrice(), req.getMaxPrice(), req.getSortBy(), req.getPagination()));
    }

    public List<PublicEventListRes> getFeatured(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return eventMapper.findFeatured();
    }

    public List<PublicEventListRes> getUpcoming(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return eventMapper.findUpcoming();
    }

    public PublicEventDetailRes getPublicDetail(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EventRes event = eventMapper.findDetailById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (!event.isActive() || !event.isPublic() || !DETAIL_VISIBLE_STATUSES.contains(event.getStatus())) {
            throw new ResourceNotFoundException("Event not found");
        }

        VenueRes venue = event.getVenueId() != null ? venueMapper.findById(event.getVenueId()).orElse(null) : null;
        List<String> tags = eventTagRepository.findByEventId(id).stream().map(EventTag::getTagName).toList();

        return PublicEventDetailRes.builder()
                .id(event.getId())
                .title(event.getTitle())
                .slug(event.getSlug())
                .shortDescription(event.getShortDescription())
                .description(event.getDescription())
                .eventTypeName(event.getEventTypeName())
                .categoryName(event.getCategoryName())
                .startDate(event.getStartDate())
                .endDate(event.getEndDate())
                .startTime(event.getStartTime())
                .endTime(event.getEndTime())
                .timezone(event.getTimezone())
                .status(event.getStatus())
                .coverImageId(event.getCoverImageId())
                .isFeatured(event.isFeatured())
                .isFree(event.isFree())
                .registrationOpensAt(event.getRegistrationOpensAt())
                .registrationClosesAt(event.getRegistrationClosesAt())
                .cancellationPolicy(event.getCancellationPolicy())
                .termsAndConditions(event.getTermsAndConditions())
                .contactEmail(event.getContactEmail())
                .contactPhone(event.getContactPhone())
                .websiteUrl(event.getWebsiteUrl())
                .currencyCode(event.getCurrencyCode())
                .tags(tags)
                .venue(venue)
                .tickets(ticketTypeService.listTicketTypes(id, urn))
                .schedule(eventScheduleService.listSchedule(id, urn))
                .faqs(eventFaqService.listFaqs(id, urn))
                .images(eventImageService.listImages(id, urn))
                .build();
    }
}
