package com.uniora.reporting_service.controller;

import com.uniora.reporting_service.constants.ApiConstants;
import com.uniora.reporting_service.service.ReportService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.REPORTS_URL)
public class ReportController extends BaseController {

    private final ReportService reportService;

    @GetMapping(ApiConstants.OVERVIEW)
    public ResponseEntity<GlobalApiRes<?>> getOverview(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(reportService.getOverview(urn), Message.SUCCESS, "Overview fetched"));
    }

    @GetMapping(ApiConstants.REVENUE_TREND)
    public ResponseEntity<GlobalApiRes<?>> getRevenueTrend(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(reportService.getRevenueTrend(urn), Message.SUCCESS, "Revenue trend fetched"));
    }

    @GetMapping(ApiConstants.TOP_EVENTS)
    public ResponseEntity<GlobalApiRes<?>> getTopEvents(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(reportService.getTopEvents(urn), Message.SUCCESS, "Top events fetched"));
    }

    @GetMapping(ApiConstants.CATEGORY_BREAKDOWN)
    public ResponseEntity<GlobalApiRes<?>> getCategoryBreakdown(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(reportService.getCategoryBreakdown(urn), Message.SUCCESS, "Category breakdown fetched"));
    }

    @GetMapping(ApiConstants.BOOKING_STATUS_BREAKDOWN)
    public ResponseEntity<GlobalApiRes<?>> getBookingStatusBreakdown(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(reportService.getBookingStatusBreakdown(urn), Message.SUCCESS, "Booking status breakdown fetched"));
    }
}
