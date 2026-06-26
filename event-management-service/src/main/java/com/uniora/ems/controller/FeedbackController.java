package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.SubmitFeedbackReq;
import com.uniora.ems.service.FeedbackService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.Feedback.FEEDBACK_URL)
public class FeedbackController extends BaseController {
    private final FeedbackService feedbackService;

    // Public - no auth required (whitelisted), feeds the public event detail page.
    @GetMapping
    public ResponseEntity<GlobalApiRes<?>> list(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(feedbackService.listForEvent(eventId, urn), Message.SUCCESS, "Feedback fetched"));
    }

    // Public - no auth required (whitelisted).
    @GetMapping(ApiConstants.Feedback.SUMMARY)
    public ResponseEntity<GlobalApiRes<?>> summary(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(feedbackService.getSummary(eventId, urn), Message.SUCCESS, "Feedback summary fetched"));
    }

    // Auth required - intentionally a different path than the public GET above (see
    // GlobalAppConstants.WHITELISTED_URLS comment: the whitelist matches by path only).
    @PostMapping(ApiConstants.Feedback.SUBMIT)
    public ResponseEntity<GlobalApiRes<?>> submit(@PathVariable Long eventId, @Valid @RequestBody GlobalApiReq<SubmitFeedbackReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(feedbackService.submit(eventId, req.getData(), urn), Message.SAVE, "Feedback"));
    }
}
