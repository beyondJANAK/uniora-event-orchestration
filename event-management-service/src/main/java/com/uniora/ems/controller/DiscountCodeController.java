package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.CreateDiscountCodeReq;
import com.uniora.ems.service.DiscountCodeService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.DiscountCode.DISCOUNT_CODES_URL)
public class DiscountCodeController extends BaseController {

    private final DiscountCodeService discountCodeService;

    @PostMapping
    public ResponseEntity<GlobalApiRes<?>> create(@Valid @RequestBody GlobalApiReq<CreateDiscountCodeReq> req,
                                                  @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(discountCodeService.createCode(req.getData(), urn), Message.SAVE, "Discount code"));
    }

    @GetMapping
    public ResponseEntity<GlobalApiRes<?>> listMyCodes(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(discountCodeService.listMyCodes(urn), Message.SUCCESS, "Discount codes fetched"));
    }

    @GetMapping(ApiConstants.DiscountCode.VALIDATE)
    public ResponseEntity<GlobalApiRes<?>> validate(@RequestParam String code,
                                                    @RequestParam Long eventId,
                                                    @RequestParam BigDecimal subtotal,
                                                    @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(discountCodeService.validate(code, eventId, subtotal, urn), Message.SUCCESS, "Code validated"));
    }

    @DeleteMapping(ApiConstants.DiscountCode.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> delete(@PathVariable Long id,
                                                  @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        discountCodeService.deleteCode(id, urn);
        return ResponseEntity.ok(successResponse(null, Message.SUCCESS, "Discount code deleted"));
    }
}
