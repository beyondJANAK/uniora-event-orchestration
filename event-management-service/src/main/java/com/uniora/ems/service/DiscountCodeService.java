package com.uniora.ems.service;

import com.uniora.ems.dto.req.CreateDiscountCodeReq;
import com.uniora.ems.dto.res.DiscountCodeRes;
import com.uniora.ems.dto.res.ValidateDiscountRes;
import com.uniora.ems.entity.DiscountCode;
import com.uniora.ems.entity.Event;
import com.uniora.ems.enums.DiscountCodeType;
import com.uniora.ems.repo.DiscountCodeRepository;
import com.uniora.ems.repo.EventRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.exception.AccessDeniedException;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DiscountCodeService {

    private final DiscountCodeRepository discountCodeRepository;
    private final EventRepository eventRepository;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

    @Transactional
    public DiscountCodeRes createCode(CreateDiscountCodeReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        String normalizedCode = req.getCode().trim().toUpperCase();
        if (discountCodeRepository.findByCodeIgnoreCase(normalizedCode).isPresent()) {
            throw new BadRequestException("Discount code '" + normalizedCode + "' already exists");
        }
        if (req.getType() == DiscountCodeType.PERCENTAGE && req.getValue().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BadRequestException("Percentage discount cannot exceed 100%");
        }
        if (req.getEventId() != null) {
            Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, req.getEventId(), "Event");
            if (!event.getOrganizerId().equals(authenticatedUser.getId())) {
                throw new AccessDeniedException("You do not own this event");
            }
        }
        DiscountCode code = DiscountCode.builder()
                .code(normalizedCode)
                .organizerId(authenticatedUser.getId())
                .eventId(req.getEventId())
                .type(req.getType())
                .value(req.getValue())
                .maxUses(req.getMaxUses())
                .usedCount(0)
                .validFrom(req.getValidFrom())
                .validTo(req.getValidTo())
                .build();
        code = discountCodeRepository.save(code);
        return toRes(code, null);
    }

    public List<DiscountCodeRes> listMyCodes(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return discountCodeRepository.findByOrganizerId(authenticatedUser.getId()).stream()
                .map(dc -> {
                    String eventTitle = null;
                    if (dc.getEventId() != null) {
                        eventTitle = eventRepository.findById(dc.getEventId())
                                .map(Event::getTitle).orElse(null);
                    }
                    return toRes(dc, eventTitle);
                }).toList();
    }

    public ValidateDiscountRes validate(String code, Long eventId, BigDecimal subtotal, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        DiscountCode dc = discountCodeRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid discount code"));
        assertUsable(dc, eventId);
        BigDecimal discount = computeDiscount(dc, subtotal);
        BigDecimal finalAmount = subtotal.subtract(discount).max(BigDecimal.ZERO);
        String desc = dc.getType() == DiscountCodeType.PERCENTAGE
                ? dc.getValue().stripTrailingZeros().toPlainString() + "% off"
                : "NPR " + dc.getValue().setScale(2, RoundingMode.HALF_UP) + " off";
        return ValidateDiscountRes.builder()
                .code(dc.getCode())
                .discountAmount(discount)
                .finalAmount(finalAmount)
                .description(desc)
                .build();
    }

    @Transactional
    public BigDecimal applyCode(String code, Long eventId, BigDecimal subtotal) {
        DiscountCode dc = discountCodeRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid discount code"));
        assertUsable(dc, eventId);
        dc.setUsedCount(dc.getUsedCount() + 1);
        discountCodeRepository.save(dc);
        return computeDiscount(dc, subtotal);
    }

    @Transactional
    public void deleteCode(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        DiscountCode dc = EntityLookupUtil.findByIdOrThrow(discountCodeRepository, id, "Discount code");
        if (!dc.getOrganizerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("You do not own this discount code");
        }
        discountCodeRepository.deleteById(id);
    }

    private void assertUsable(DiscountCode dc, Long eventId) {
        if (!dc.isActive()) {
            throw new BadRequestException("This discount code is no longer active");
        }
        LocalDate today = LocalDate.now();
        if (dc.getValidFrom() != null && today.isBefore(dc.getValidFrom())) {
            throw new BadRequestException("This discount code is not valid yet");
        }
        if (dc.getValidTo() != null && today.isAfter(dc.getValidTo())) {
            throw new BadRequestException("This discount code has expired");
        }
        if (dc.getMaxUses() != null && dc.getUsedCount() >= dc.getMaxUses()) {
            throw new BadRequestException("This discount code has reached its maximum usage limit");
        }
        if (dc.getEventId() != null && !dc.getEventId().equals(eventId)) {
            throw new BadRequestException("This discount code is not valid for this event");
        }
    }

    private BigDecimal computeDiscount(DiscountCode dc, BigDecimal subtotal) {
        if (dc.getType() == DiscountCodeType.PERCENTAGE) {
            return subtotal.multiply(dc.getValue()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }
        return dc.getValue().min(subtotal);
    }

    private DiscountCodeRes toRes(DiscountCode dc, String eventTitle) {
        return DiscountCodeRes.builder()
                .id(dc.getId())
                .code(dc.getCode())
                .eventId(dc.getEventId())
                .eventTitle(eventTitle)
                .type(dc.getType())
                .value(dc.getValue())
                .maxUses(dc.getMaxUses())
                .usedCount(dc.getUsedCount())
                .validFrom(dc.getValidFrom())
                .validTo(dc.getValidTo())
                .active(dc.isActive())
                .createdDate(dc.getCreatedDate())
                .build();
    }
}
