package com.uniora.ems.mapper;

import com.uniora.ems.dto.res.AdminDashboardRes;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface DashboardMapper {

    @Select("""
        select count(*)                                                    as totalEvents,
               count(*) filter (where status in ('PUBLISHED','ONGOING','SOLD_OUT')) as activeEvents,
               count(*) filter (where status = 'COMPLETED')                as completedEvents
        from events
        where is_active = true
          and (#{organizerId}::bigint is null or organizer_id = #{organizerId})
    """)
    EventCountRow getEventCounts(@Param("organizerId") Long organizerId);

    @Select("""
        select count(*)                                                                                as totalBookings,
               count(*) filter (where b.status = 'CONFIRMED')                                         as confirmedBookings,
               coalesce(sum(b.total_amount) filter (where b.status = 'CONFIRMED'), 0)                 as grossRevenue,
               coalesce(sum(b.platform_fee_amount) filter (where b.status = 'CONFIRMED'), 0)          as platformFees,
               coalesce(sum(b.organizer_net_amount) filter (where b.status = 'CONFIRMED'), 0)         as netRevenue,
               coalesce(sum(b.organizer_net_amount) filter (where b.status = 'CONFIRMED' and b.payout_id is null), 0) as pendingPayout
        from bookings b
        join events e on e.id = b.event_id
        where (#{organizerId}::bigint is null or e.organizer_id = #{organizerId})
    """)
    BookingCountRow getBookingCounts(@Param("organizerId") Long organizerId);

    @Select("""
        select e.status as status,
               count(*) as count
        from events e
        where e.is_active = true
          and (#{organizerId}::bigint is null or e.organizer_id = #{organizerId})
        group by e.status
        order by count(*) desc
    """)
    List<AdminDashboardRes.StatusBreakdown> getEventsByStatus(@Param("organizerId") Long organizerId);

    @Select("""
        select to_char(date_trunc('month', b.created_date), 'YYYY-MM') as month,
               count(b.id)                              as bookingCount,
               coalesce(sum(b.total_amount), 0)          as grossRevenue,
               coalesce(sum(b.platform_fee_amount), 0)   as platformFees
        from bookings b
        join events e on e.id = b.event_id
        where b.status = 'CONFIRMED'
          and b.created_date >= now() - interval '6 months'
          and (#{organizerId}::bigint is null or e.organizer_id = #{organizerId})
        group by date_trunc('month', b.created_date)
        order by date_trunc('month', b.created_date)
    """)
    List<AdminDashboardRes.MonthlyTrend> getMonthlyTrend(@Param("organizerId") Long organizerId);

    @Select("""
        select e.id                                    as eventId,
               e.title                                 as eventTitle,
               count(b.id)                             as confirmedBookings,
               coalesce(sum(b.total_amount), 0)        as grossRevenue
        from events e
        left join bookings b on b.event_id = e.id and b.status = 'CONFIRMED'
        where e.is_active = true
          and (#{organizerId}::bigint is null or e.organizer_id = #{organizerId})
        group by e.id, e.title
        order by grossRevenue desc
        limit 5
    """)
    List<AdminDashboardRes.TopEvent> getTopEvents(@Param("organizerId") Long organizerId);

    @Getter
    @Setter
    @NoArgsConstructor
    class EventCountRow {
        private long totalEvents;
        private long activeEvents;
        private long completedEvents;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    class BookingCountRow {
        private long totalBookings;
        private long confirmedBookings;
        private BigDecimal grossRevenue;
        private BigDecimal platformFees;
        private BigDecimal netRevenue;
        private BigDecimal pendingPayout;
    }
}
