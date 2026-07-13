package com.uniora.reporting_service.mapper;

import com.uniora.reporting_service.dto.res.BookingReportRow;
import com.uniora.reporting_service.dto.res.BookingStatsRow;
import com.uniora.reporting_service.dto.res.BookingStatusBreakdownRes;
import com.uniora.reporting_service.dto.res.CategoryBreakdownRes;
import com.uniora.reporting_service.dto.res.EventReportRow;
import com.uniora.reporting_service.dto.res.EventStatsRow;
import com.uniora.reporting_service.dto.res.MonthlyRevenueRes;
import com.uniora.reporting_service.dto.res.PayoutReportRow;
import com.uniora.reporting_service.dto.res.PayoutStatsRow;
import com.uniora.reporting_service.dto.res.RevenueReportRow;
import com.uniora.reporting_service.dto.res.TopEventRes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ReportMapper {

    @Select("""
        select count(*)                                               as totalEvents,
               count(*) filter (where status = 'PUBLISHED')          as publishedEvents,
               count(*) filter (where status = 'COMPLETED')          as completedEvents
        from events
        where is_active = true
    """)
    EventStatsRow getEventStats();

    @Select("""
        select count(*)                                                                                  as totalBookings,
               count(*) filter (where status = 'CONFIRMED')                                             as confirmedBookings,
               count(*) filter (where status = 'CANCELLED')                                             as cancelledBookings,
               count(*) filter (where status = 'REFUNDED')                                              as refundedBookings,
               coalesce(sum(total_amount)        filter (where status = 'CONFIRMED'), 0)                as totalGrossRevenue,
               coalesce(sum(platform_fee_amount) filter (where status = 'CONFIRMED'), 0)                as totalPlatformFees,
               coalesce(sum(organizer_net_amount) filter (where status = 'CONFIRMED' and payout_id is null), 0) as pendingOrganizerEarnings
        from bookings
    """)
    BookingStatsRow getBookingStats();

    @Select("""
        select count(*)                  as totalPayouts,
               coalesce(sum(amount), 0)  as totalOrganizerPayouts
        from payouts
    """)
    PayoutStatsRow getPayoutStats();

    @Select("""
        select to_char(date_trunc('month', created_date), 'YYYY-MM') as month,
               count(*)                             as bookingCount,
               coalesce(sum(total_amount), 0)        as grossRevenue,
               coalesce(sum(platform_fee_amount), 0) as platformFees,
               coalesce(sum(organizer_net_amount), 0) as organizerNet
        from bookings
        where status = 'CONFIRMED'
          and created_date >= now() - interval '12 months'
        group by date_trunc('month', created_date)
        order by date_trunc('month', created_date)
    """)
    List<MonthlyRevenueRes> getRevenueTrend();

    @Select("""
        select e.id                                     as eventId,
               e.title                                  as eventTitle,
               count(b.id)                              as confirmedBookings,
               coalesce(sum(b.total_amount), 0)         as grossRevenue,
               coalesce(sum(b.platform_fee_amount), 0)  as platformFees
        from events e
        left join bookings b on b.event_id = e.id and b.status = 'CONFIRMED'
        where e.is_active = true
        group by e.id, e.title
        order by grossRevenue desc
        limit 10
    """)
    List<TopEventRes> getTopEvents();

    @Select("""
        select coalesce(ec.name, 'Uncategorised') as categoryName,
               count(distinct e.id)               as eventCount,
               count(b.id)                        as bookingCount,
               coalesce(sum(b.total_amount), 0)   as revenue
        from events e
        left join master_event_categories ec on ec.id = e.category_id
        left join bookings b on b.event_id = e.id and b.status = 'CONFIRMED'
        where e.is_active = true
        group by coalesce(ec.name, 'Uncategorised')
        order by revenue desc
    """)
    List<CategoryBreakdownRes> getCategoryBreakdown();

    @Select("""
        select status   as status,
               count(*) as count
        from bookings
        group by status
        order by count(*) desc
    """)
    List<BookingStatusBreakdownRes> getBookingStatusBreakdown();

    @Select("""
        select e.id                                                    as eventId,
               e.title                                                 as title,
               e.status                                                as status,
               coalesce(ec.name, 'Uncategorised')                     as categoryName,
               coalesce(et.name, '—')                                  as eventTypeName,
               e.organizer_id                                          as organizerName,
               e.start_date                                            as startDate,
               e.end_date                                              as endDate,
               v.city                                                  as city,
               count(b.id) filter (where b.status = 'CONFIRMED')      as confirmedBookings,
               coalesce(sum(b.total_amount)        filter (where b.status = 'CONFIRMED'), 0) as grossRevenue,
               coalesce(sum(b.platform_fee_amount) filter (where b.status = 'CONFIRMED'), 0) as platformFees,
               coalesce(sum(b.organizer_net_amount) filter (where b.status = 'CONFIRMED'), 0) as organizerNet
        from events e
        left join master_event_categories ec on ec.id = e.category_id
        left join master_event_types et on et.id = e.event_type_id
        left join venues v on v.id = e.venue_id
        left join bookings b on b.event_id = e.id
        where e.is_active = true
          and (#{organizerId}::bigint is null or e.organizer_id = #{organizerId})
          and (#{searchValue} = '' or e.title ilike concat('%', #{searchValue}, '%'))
          and (#{status}::text is null or e.status = #{status})
        group by e.id, e.title, e.status, ec.name, et.name, e.organizer_id, e.start_date, e.end_date, v.city
        order by e.created_date desc
    """)
    List<EventReportRow> getEventsReport(@Param("organizerId") Long organizerId,
                                         @Param("searchValue") String searchValue,
                                         @Param("status") String status);

    @Select("""
        select b.id                      as bookingId,
               b.booking_number          as bookingNumber,
               e.title                   as eventTitle,
               b.contact_name            as customerName,
               b.contact_email           as customerEmail,
               b.status                  as status,
               b.total_amount            as totalAmount,
               b.platform_fee_amount     as platformFeeAmount,
               b.organizer_net_amount    as organizerNetAmount,
               b.created_date            as createdDate
        from bookings b
        join events e on e.id = b.event_id
        where (#{organizerId}::bigint is null or e.organizer_id = #{organizerId})
          and (#{searchValue} = '' or b.booking_number ilike concat('%', #{searchValue}, '%')
               or e.title ilike concat('%', #{searchValue}, '%')
               or b.contact_name ilike concat('%', #{searchValue}, '%'))
          and (#{status}::text is null or b.status = #{status})
        order by b.created_date desc
    """)
    List<BookingReportRow> getBookingsReport(@Param("organizerId") Long organizerId,
                                              @Param("searchValue") String searchValue,
                                              @Param("status") String status);

    @Select("""
        select to_char(date_trunc('month', b.created_date), 'YYYY-MM')    as month,
               count(b.id)                                                  as confirmedBookings,
               coalesce(sum(b.total_amount), 0)                             as grossRevenue,
               coalesce(sum(b.platform_fee_amount), 0)                      as platformFees,
               coalesce(sum(b.organizer_net_amount), 0)                     as organizerNet,
               null                                                         as organizerName
        from bookings b
        join events e on e.id = b.event_id
        where b.status = 'CONFIRMED'
          and (#{organizerId}::bigint is null or e.organizer_id = #{organizerId})
        group by date_trunc('month', b.created_date)
        order by date_trunc('month', b.created_date)
    """)
    List<RevenueReportRow> getRevenueReport(@Param("organizerId") Long organizerId);

    @Select("""
        select p.id                         as id,
               p.organizer_id               as organizerId,
               p.amount                     as amount,
               p.booking_count              as bookingCount,
               p.note                       as note,
               p.paid_at                    as paidAt
        from payouts p
        where (#{organizerId}::bigint is null or p.organizer_id = #{organizerId})
        order by p.paid_at desc
    """)
    List<PayoutReportRow> getPayoutsReport(@Param("organizerId") Long organizerId);
}
