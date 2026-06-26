package com.uniora.reporting_service.mapper;

import com.uniora.reporting_service.dto.res.BookingStatsRow;
import com.uniora.reporting_service.dto.res.BookingStatusBreakdownRes;
import com.uniora.reporting_service.dto.res.CategoryBreakdownRes;
import com.uniora.reporting_service.dto.res.EventStatsRow;
import com.uniora.reporting_service.dto.res.MonthlyRevenueRes;
import com.uniora.reporting_service.dto.res.PayoutStatsRow;
import com.uniora.reporting_service.dto.res.TopEventRes;
import org.apache.ibatis.annotations.Mapper;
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
}
