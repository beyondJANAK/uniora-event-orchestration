package com.uniora.reporting_service.controller;

import com.uniora.reporting_service.constants.ApiConstants;
import com.uniora.reporting_service.dto.req.ReportFilterReq;
import com.uniora.reporting_service.dto.res.BookingReportRow;
import com.uniora.reporting_service.dto.res.EventReportRow;
import com.uniora.reporting_service.dto.res.PayoutReportRow;
import com.uniora.reporting_service.dto.res.RevenueReportRow;
import com.uniora.reporting_service.service.ReportService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import com.uniora.shared_library.utils.ExcelUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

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

    @PostMapping(ApiConstants.EVENTS_REPORT)
    public ResponseEntity<GlobalApiRes<?>> getEventsReport(@RequestBody(required = false) ReportFilterReq filter,
                                                            @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        if (filter == null) filter = new ReportFilterReq();
        return ResponseEntity.ok(successResponse(reportService.getEventsReport(filter, urn), Message.SUCCESS, "Events report fetched"));
    }

    @PostMapping(ApiConstants.BOOKINGS_REPORT)
    public ResponseEntity<GlobalApiRes<?>> getBookingsReport(@RequestBody(required = false) ReportFilterReq filter,
                                                              @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        if (filter == null) filter = new ReportFilterReq();
        return ResponseEntity.ok(successResponse(reportService.getBookingsReport(filter, urn), Message.SUCCESS, "Bookings report fetched"));
    }

    @GetMapping(ApiConstants.REVENUE_REPORT)
    public ResponseEntity<GlobalApiRes<?>> getRevenueReport(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(reportService.getRevenueReport(urn), Message.SUCCESS, "Revenue report fetched"));
    }

    @PostMapping(ApiConstants.EXPORT_EVENTS)
    public ResponseEntity<byte[]> exportEvents(@RequestBody(required = false) ReportFilterReq filter,
                                                @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) throws IOException {
        if (filter == null) filter = new ReportFilterReq();
        List<EventReportRow> rows = reportService.getEventsReport(filter, urn);
        return excelResponse(ExcelUtil.generateExcel(rows, "Events Report", EventReportRow.class), "events-report.xlsx");
    }

    @PostMapping(ApiConstants.EXPORT_BOOKINGS)
    public ResponseEntity<byte[]> exportBookings(@RequestBody(required = false) ReportFilterReq filter,
                                                  @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) throws IOException {
        if (filter == null) filter = new ReportFilterReq();
        List<BookingReportRow> rows = reportService.getBookingsReport(filter, urn);
        return excelResponse(ExcelUtil.generateExcel(rows, "Bookings Report", BookingReportRow.class), "bookings-report.xlsx");
    }

    @GetMapping(ApiConstants.EXPORT_REVENUE)
    public ResponseEntity<byte[]> exportRevenue(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) throws IOException {
        List<RevenueReportRow> rows = reportService.getRevenueReport(urn);
        return excelResponse(ExcelUtil.generateExcel(rows, "Revenue Report", RevenueReportRow.class), "revenue-report.xlsx");
    }

    @GetMapping(ApiConstants.PAYOUTS_REPORT)
    public ResponseEntity<GlobalApiRes<?>> getPayoutsReport(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(reportService.getPayoutsReport(urn), Message.SUCCESS, "Payouts report fetched"));
    }

    @GetMapping(ApiConstants.EXPORT_PAYOUTS)
    public ResponseEntity<byte[]> exportPayouts(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) throws IOException {
        List<PayoutReportRow> rows = reportService.getPayoutsReport(urn);
        return excelResponse(ExcelUtil.generateExcel(rows, "Payouts Report", PayoutReportRow.class), "payouts-report.xlsx");
    }

    private ResponseEntity<byte[]> excelResponse(byte[] bytes, String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDisposition(ContentDisposition.attachment().filename(filename).build());
        headers.setContentLength(bytes.length);
        return ResponseEntity.ok().headers(headers).body(bytes);
    }
}
