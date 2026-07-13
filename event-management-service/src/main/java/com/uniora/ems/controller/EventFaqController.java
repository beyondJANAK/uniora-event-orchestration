package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.EventFaqReq;
import com.uniora.ems.service.EventFaqService;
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
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.Faq.FAQS_URL)
public class EventFaqController extends BaseController {
    private final EventFaqService eventFaqService;

    @PostMapping
    public ResponseEntity<GlobalApiRes<?>> saveFaq(@PathVariable Long eventId, @Valid @RequestBody GlobalApiReq<EventFaqReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventFaqService.saveFaq(eventId, req.getData(), urn),
                        Message.SAVE, "FAQ"));
    }

    @DeleteMapping(ApiConstants.Faq.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> deleteFaq(@PathVariable Long eventId, @PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventFaqService.deleteFaq(eventId, id, urn),
                        Message.DELETED, "FAQ"));
    }

    @GetMapping
    public ResponseEntity<GlobalApiRes<?>> listFaqs(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventFaqService.listFaqs(eventId, urn),
                        Message.SUCCESS, "FAQs fetched"));
    }
}
