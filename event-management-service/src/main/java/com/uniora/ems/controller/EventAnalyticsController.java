package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.service.EventAnalyticsService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.Analytics.ANALYTICS_URL)
public class EventAnalyticsController extends BaseController {
    private final EventAnalyticsService eventAnalyticsService;

    @GetMapping(ApiConstants.Analytics.SUMMARY)
    public ResponseEntity<GlobalApiRes<?>> getSummary(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventAnalyticsService.getSummary(eventId, urn),
                        Message.SUCCESS, "Analytics summary fetched"));
    }

    @GetMapping(ApiConstants.Analytics.SALES_TREND)
    public ResponseEntity<GlobalApiRes<?>> getSalesTrend(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventAnalyticsService.getSalesTrend(eventId, urn),
                        Message.SUCCESS, "Sales trend fetched"));
    }

    @GetMapping(ApiConstants.Analytics.CHECKIN_STATS)
    public ResponseEntity<GlobalApiRes<?>> getCheckinStats(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventAnalyticsService.getCheckinStats(eventId, urn),
                        Message.SUCCESS, "Check-in stats fetched"));
    }
}
