package com.uniora.ems.service;

import com.uniora.ems.dto.req.TicketTypeReq;
import com.uniora.ems.dto.res.TicketSummaryRes;
import com.uniora.ems.dto.res.TicketTypeRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.TicketCategory;
import com.uniora.ems.entity.TicketType;
import com.uniora.ems.mapper.TicketTypeMapper;
import com.uniora.ems.repo.CurrencyRepository;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.SeatTypeRepository;
import com.uniora.ems.repo.TicketCategoryRepository;
import com.uniora.ems.repo.TicketTypeRepository;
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

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketTypeService {

    private final TicketTypeRepository ticketTypeRepository;
    private final TicketTypeMapper ticketTypeMapper;
    private final EventRepository eventRepository;
    private final TicketCategoryRepository ticketCategoryRepository;
    private final SeatTypeRepository seatTypeRepository;
    private final CurrencyRepository currencyRepository;
    private final NullAwareBeanUtils nullAwareBeanUtils;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

    @Transactional
    public Long saveTicketType(Long eventId, TicketTypeReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertOwnership(event);
        EntityLookupUtil.findByIdOrThrow(ticketCategoryRepository, req.getTicketCategoryId(), "Ticket category");
        if (req.getSeatTypeId() != null) {
            EntityLookupUtil.findByIdOrThrow(seatTypeRepository, req.getSeatTypeId(), "Seat type");
        }
        if (req.getCurrencyId() != null) {
            EntityLookupUtil.findByIdOrThrow(currencyRepository, req.getCurrencyId(), "Currency");
        }

        TicketType ticketType;
        boolean isCreate = req.getId() == null;
        if (isCreate) {
            ticketType = new TicketType();
            ticketType.setEventId(eventId);
            ticketType.setSoldQuantity(0);
            ticketType.setReservedQuantity(0);
        } else {
            ticketType = EntityLookupUtil.findByIdOrThrow(ticketTypeRepository, req.getId(), "Ticket type");
            assertBelongsToEvent(ticketType, eventId);
            if (req.getTotalQuantity() < ticketType.getSoldQuantity()) {
                throw new BadRequestException("Total quantity cannot be less than the quantity already sold");
            }
        }
        validatePriceAndCapacity(event, req, req.getId());

        // copyNonNullProperties handles name/description/price/currencyId/ticketCategoryId/
        // seatTypeId/sectionName/saleStartDate/saleEndDate; totalQuantity/minPerOrder/maxPerOrder/
        // displayOrder are Integer on the req but primitive int on the entity, so BeanUtils skips
        // them - set explicitly, defaulting only on create.
        nullAwareBeanUtils.copyNonNullProperties(req, ticketType);
        ticketType.setTotalQuantity(req.getTotalQuantity());
        if (isCreate) {
            ticketType.setMinPerOrder(req.getMinPerOrder() != null ? req.getMinPerOrder() : 1);
            ticketType.setMaxPerOrder(req.getMaxPerOrder() != null ? req.getMaxPerOrder() : 10);
            ticketType.setDisplayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : 0);
        } else {
            if (req.getMinPerOrder() != null) {
                ticketType.setMinPerOrder(req.getMinPerOrder());
            }
            if (req.getMaxPerOrder() != null) {
                ticketType.setMaxPerOrder(req.getMaxPerOrder());
            }
            if (req.getDisplayOrder() != null) {
                ticketType.setDisplayOrder(req.getDisplayOrder());
            }
        }
        return ticketTypeRepository.save(ticketType).getId();
    }

    public Long toggleTicketType(Long eventId, Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertOwnership(event);
        TicketType ticketType = EntityLookupUtil.findInactiveByIdOrThrow(ticketTypeRepository, id, "Ticket type");
        assertBelongsToEvent(ticketType, eventId);
        ticketType.setActive(!ticketType.isActive());
        return ticketTypeRepository.save(ticketType).getId();
    }

    public List<TicketTypeRes> listTicketTypes(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EntityLookupUtil.existsByIdOrThrow(eventRepository, eventId, "Event");
        List<TicketTypeRes> list = ticketTypeMapper.findByEventId(eventId);
        list.forEach(this::enrich);
        return list;
    }

    public TicketSummaryRes getSummary(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EntityLookupUtil.existsByIdOrThrow(eventRepository, eventId, "Event");
        List<TicketTypeRes> list = ticketTypeMapper.findByEventId(eventId);
        list.forEach(this::enrich);
        return TicketSummaryRes.builder()
                .totalCapacity(list.stream().mapToInt(TicketTypeRes::getTotalQuantity).sum())
                .totalSold(list.stream().mapToInt(TicketTypeRes::getSoldQuantity).sum())
                .totalReserved(list.stream().mapToInt(TicketTypeRes::getReservedQuantity).sum())
                .totalAvailable(list.stream().mapToInt(TicketTypeRes::getAvailableQuantity).sum())
                .breakdown(list)
                .build();
    }

    @Transactional
    public void createFreeEntryTicketType(Long eventId, Integer maxCapacity) {
        TicketCategory category = ticketCategoryRepository.findByNameIgnoreCase("Complimentary")
                .orElseGet(() -> ticketCategoryRepository.findAll().stream().findFirst()
                        .orElseThrow(() -> new ResourceNotFoundException("No ticket category configured")));
        TicketType ticketType = TicketType.builder()
                .eventId(eventId)
                .ticketCategoryId(category.getId())
                .name("Free Entry")
                .price(BigDecimal.ZERO)
                .totalQuantity(maxCapacity != null ? maxCapacity : 99999)
                .soldQuantity(0)
                .reservedQuantity(0)
                .minPerOrder(1)
                .maxPerOrder(10)
                .displayOrder(0)
                .build();
        ticketTypeRepository.save(ticketType);
    }

    public int countActiveTicketTypes(Long eventId) {
        return (int) ticketTypeRepository.findByEventId(eventId).stream()
                .filter(TicketType::isActive)
                .filter(t -> t.getTotalQuantity() > 0)
                .count();
    }

    private void validatePriceAndCapacity(Event event, TicketTypeReq req, Long excludeId) {
        if (event.isFree() && req.getPrice().compareTo(BigDecimal.ZERO) != 0) {
            throw new BadRequestException("Ticket price must be 0 for a free event");
        }
        if (event.getMaxCapacity() != null) {
            int existingTotal = ticketTypeRepository.findByEventId(event.getId()).stream()
                    .filter(t -> !t.getId().equals(excludeId))
                    .mapToInt(TicketType::getTotalQuantity)
                    .sum();
            if (existingTotal + req.getTotalQuantity() > event.getMaxCapacity()) {
                throw new BadRequestException("Total ticket quantity exceeds the event's max capacity");
            }
        }
    }

    private void assertOwnership(Event event) {
        if (!event.getOrganizerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("You can only manage tickets for your own events");
        }
    }

    private void assertBelongsToEvent(TicketType ticketType, Long eventId) {
        if (!ticketType.getEventId().equals(eventId)) {
            throw new ResourceNotFoundException("Ticket type not found for this event");
        }
    }

    private void enrich(TicketTypeRes res) {
        res.setSoldOut(res.getAvailableQuantity() <= 0);
    }
}
