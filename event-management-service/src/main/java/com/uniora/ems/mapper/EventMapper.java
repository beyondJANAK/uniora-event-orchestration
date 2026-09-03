package com.uniora.ems.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uniora.ems.dto.res.EventListRes;
import com.uniora.ems.dto.res.EventRes;
import com.uniora.ems.dto.res.PublicEventListRes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Mapper
public interface EventMapper {

    @Select("""
        select e.id as id,
               e.title as title,
               e.slug as slug,
               e.short_description as shortDescription,
               e.description as description,
               e.event_type_id as eventTypeId,
               et.name as eventTypeName,
               e.category_id as categoryId,
               ec.name as categoryName,
               e.venue_id as venueId,
               v.name as venueName,
               e.organizer_id as organizerId,
               e.start_date as startDate,
               e.end_date as endDate,
               e.start_time as startTime,
               e.end_time as endTime,
               e.timezone as timezone,
               e.status as status,
               e.max_capacity as maxCapacity,
               e.total_booked as totalBooked,
               e.total_checked_in as totalCheckedIn,
               e.cover_image_id as coverImageId,
               e.is_featured as isFeatured,
               e.is_free as isFree,
               e.is_public as isPublic,
               e.registration_opens_at as registrationOpensAt,
               e.registration_closes_at as registrationClosesAt,
               e.cancellation_policy as cancellationPolicy,
               e.terms_and_conditions as termsAndConditions,
               e.contact_email as contactEmail,
               e.contact_phone as contactPhone,
               e.website_url as websiteUrl,
               e.currency_id as currencyId,
               c.code as currencyCode,
               e.cancellation_reason as cancellationReason,
               e.completed_at as completedAt,
               e.cancelled_at as cancelledAt,
               e.is_active as isActive,
               e.created_date as createdDate
        from events e
        left join master_event_types et on et.id = e.event_type_id
        left join master_event_categories ec on ec.id = e.category_id
        left join venues v on v.id = e.venue_id
        left join master_currencies c on c.id = e.currency_id
        where e.id = #{id}
    """)
    Optional<EventRes> findDetailById(Long id);

    @Select("""
        select e.id as id,
               e.title as title,
               e.slug as slug,
               e.short_description as shortDescription,
               et.name as eventTypeName,
               ec.name as categoryName,
               v.name as venueName,
               v.city as city,
               e.start_date as startDate,
               e.end_date as endDate,
               e.status as status,
               e.cover_image_id as coverImageId,
               e.is_featured as isFeatured,
               e.is_free as isFree,
               e.total_booked as totalBooked,
               e.max_capacity as maxCapacity,
               e.created_date as createdDate
        from events e
        left join master_event_types et on et.id = e.event_type_id
        left join master_event_categories ec on ec.id = e.category_id
        left join venues v on v.id = e.venue_id
        where e.organizer_id = #{organizerId}
          and e.is_active = true
          and (#{searchValue} = '' or e.title ilike concat('%', #{searchValue}, '%'))
          and (#{status}::text is null or e.status = #{status})
        order by e.created_date desc
    """)
    Page<EventListRes> getMyEvents(@Param("organizerId") Long organizerId, @Param("searchValue") String searchValue, @Param("status") String status, Page<EventListRes> page);

    @Select("""
        select e.id as id,
               e.title as title,
               e.slug as slug,
               e.short_description as shortDescription,
               et.name as eventTypeName,
               ec.name as categoryName,
               v.name as venueName,
               v.city as city,
               e.start_date as startDate,
               e.end_date as endDate,
               e.status as status,
               e.cover_image_id as coverImageId,
               e.is_featured as isFeatured,
               e.is_free as isFree,
               e.total_booked as totalBooked,
               e.max_capacity as maxCapacity,
               e.created_date as createdDate
        from events e
        left join master_event_types et on et.id = e.event_type_id
        left join master_event_categories ec on ec.id = e.category_id
        left join venues v on v.id = e.venue_id
        where e.is_active = true
          and (#{searchValue} = '' or e.title ilike concat('%', #{searchValue}, '%'))
          and (#{status}::text is null or e.status = #{status})
        order by e.created_date desc
    """)
    Page<EventListRes> adminListEvents(@Param("searchValue") String searchValue, @Param("status") String status, Page<EventListRes> page);

    @Select("""
        select e.id as id,
               e.title as title,
               e.slug as slug,
               e.short_description as shortDescription,
               et.name as eventTypeName,
               ec.name as categoryName,
               v.name as venueName,
               v.city as city,
               e.start_date as startDate,
               e.end_date as endDate,
               e.cover_image_id as coverImageId,
               e.is_featured as isFeatured,
               e.is_free as isFree,
               e.organizer_id as organizerId,
               (select min(tt.price) from ticket_types tt where tt.event_id = e.id and tt.is_active = true) as minPrice
        from events e
        left join master_event_types et on et.id = e.event_type_id
        left join master_event_categories ec on ec.id = e.category_id
        left join venues v on v.id = e.venue_id
        where e.is_active = true
          and e.is_public = true
          and e.status not in ('DRAFT', 'CANCELLED')
          and (#{searchValue} = '' or e.title ilike concat('%', #{searchValue}, '%') or e.description ilike concat('%', #{searchValue}, '%'))
          and (#{categoryId}::bigint is null or e.category_id = #{categoryId})
          and (#{eventTypeId}::bigint is null or e.event_type_id = #{eventTypeId})
          and (#{city} = '' or v.city ilike concat('%', #{city}, '%'))
          and (#{startDate}::date is null or e.start_date >= #{startDate})
          and (#{endDate}::date is null or e.start_date <= #{endDate})
          and (#{isFree}::boolean is null or e.is_free = #{isFree})
          and (#{isFeatured}::boolean is null or e.is_featured = #{isFeatured})
          and (#{organizerId}::bigint is null or e.organizer_id = #{organizerId})
          and (#{minPrice}::numeric is null or (select min(tt.price) from ticket_types tt where tt.event_id = e.id and tt.is_active = true) >= #{minPrice})
          and (#{maxPrice}::numeric is null or (select min(tt.price) from ticket_types tt where tt.event_id = e.id and tt.is_active = true) <= #{maxPrice})
        order by
          case when #{sortBy} = 'PRICE' then (select min(tt.price) from ticket_types tt where tt.event_id = e.id and tt.is_active = true) end asc,
          case when #{sortBy} = 'POPULARITY' then e.total_booked end desc,
          e.start_date asc
    """)
    Page<PublicEventListRes> search(@Param("searchValue") String searchValue,
                                     @Param("categoryId") Long categoryId,
                                     @Param("eventTypeId") Long eventTypeId,
                                     @Param("city") String city,
                                     @Param("startDate") LocalDate startDate,
                                     @Param("endDate") LocalDate endDate,
                                     @Param("isFree") Boolean isFree,
                                     @Param("isFeatured") Boolean isFeatured,
                                     @Param("minPrice") BigDecimal minPrice,
                                     @Param("maxPrice") BigDecimal maxPrice,
                                     @Param("sortBy") String sortBy,
                                     @Param("organizerId") Long organizerId,
                                     Page<PublicEventListRes> page);

    @Select("""
        WITH event_base AS (
            select e.id as id,
                   e.title as title,
                   e.slug as slug,
                   e.short_description as shortDescription,
                   et.name as eventTypeName,
                   ec.name as categoryName,
                   v.name as venueName,
                   v.city as city,
                   e.start_date as startDate,
                   e.end_date as endDate,
                   e.cover_image_id as coverImageId,
                   e.is_featured as isFeatured,
                   e.is_free as isFree,
                   e.organizer_id as organizerId,
                   e.total_booked as totalBooked,
                   (select min(tt.price) from ticket_types tt where tt.event_id = e.id and tt.is_active = true) as minPrice
            from event_search_view sv
            join events e on e.id = sv.id
            left join master_event_types et on et.id = e.event_type_id
            left join master_event_categories ec on ec.id = e.category_id
            left join venues v on v.id = e.venue_id
            where e.is_active = true
              and e.is_public = true
              and e.status not in ('DRAFT', 'CANCELLED')
              and (
                    sv.search_vector @@ websearch_to_tsquery('english', #{searchValue})
                    or similarity(unaccent(sv.title), unaccent(#{searchValue})) > 0.3
                    or similarity(unaccent(coalesce(sv.venue_name, '')), unaccent(#{searchValue})) > 0.4
                    or similarity(unaccent(coalesce(sv.city, '')), unaccent(#{searchValue})) > 0.4
                    or similarity(unaccent(coalesce(sv.category_name, '')), unaccent(#{searchValue})) > 0.5
                    or similarity(unaccent(coalesce(sv.event_type_name, '')), unaccent(#{searchValue})) > 0.5
                  )
              and (#{categoryId}::bigint is null or e.category_id = #{categoryId})
              and (#{eventTypeId}::bigint is null or e.event_type_id = #{eventTypeId})
              and (#{city} = '' or v.city ilike concat('%', #{city}, '%'))
              and (#{startDate}::date is null or e.start_date >= #{startDate})
              and (#{endDate}::date is null or e.start_date <= #{endDate})
              and (#{isFree}::boolean is null or e.is_free = #{isFree})
              and (#{isFeatured}::boolean is null or e.is_featured = #{isFeatured})
              and (#{organizerId}::bigint is null or e.organizer_id = #{organizerId})
              and (#{minPrice}::numeric is null or (select min(tt.price) from ticket_types tt where tt.event_id = e.id and tt.is_active = true) >= #{minPrice})
              and (#{maxPrice}::numeric is null or (select min(tt.price) from ticket_types tt where tt.event_id = e.id and tt.is_active = true) <= #{maxPrice})
        )
        select eb.*,
               ts_rank(sv.search_vector, websearch_to_tsquery('english', #{searchValue})) as rank,
               greatest(
                 similarity(unaccent(sv.title), unaccent(#{searchValue})),
                 similarity(unaccent(coalesce(sv.venue_name, '')), unaccent(#{searchValue})),
                 similarity(unaccent(coalesce(sv.city, '')), unaccent(#{searchValue})),
                 similarity(unaccent(coalesce(sv.category_name, '')), unaccent(#{searchValue})),
                 similarity(unaccent(coalesce(sv.event_type_name, '')), unaccent(#{searchValue}))
               ) as sim
        from event_search_view sv
        join event_base eb on eb.id = sv.id
        order by
          case when #{sortBy} = 'PRICE' then eb.minPrice end asc,
          case when #{sortBy} = 'POPULARITY' then eb.totalBooked end desc,
          rank desc, sim desc, eb.startDate asc, eb.id desc
    """)
    Page<PublicEventListRes> searchByKeyword(@Param("searchValue") String searchValue,
                                              @Param("categoryId") Long categoryId,
                                              @Param("eventTypeId") Long eventTypeId,
                                              @Param("city") String city,
                                              @Param("startDate") LocalDate startDate,
                                              @Param("endDate") LocalDate endDate,
                                              @Param("isFree") Boolean isFree,
                                              @Param("isFeatured") Boolean isFeatured,
                                              @Param("minPrice") BigDecimal minPrice,
                                              @Param("maxPrice") BigDecimal maxPrice,
                                              @Param("sortBy") String sortBy,
                                              @Param("organizerId") Long organizerId,
                                              Page<PublicEventListRes> page);

    @Select("""
        select e.id as id,
               e.title as title,
               e.slug as slug,
               e.short_description as shortDescription,
               et.name as eventTypeName,
               ec.name as categoryName,
               v.name as venueName,
               v.city as city,
               e.start_date as startDate,
               e.end_date as endDate,
               e.cover_image_id as coverImageId,
               e.is_featured as isFeatured,
               e.is_free as isFree,
               e.organizer_id as organizerId,
               (select min(tt.price) from ticket_types tt where tt.event_id = e.id and tt.is_active = true) as minPrice
        from events e
        left join master_event_types et on et.id = e.event_type_id
        left join master_event_categories ec on ec.id = e.category_id
        left join venues v on v.id = e.venue_id
        where e.is_active = true
          and e.is_public = true
          and e.is_featured = true
          and e.status not in ('DRAFT', 'CANCELLED')
        order by e.start_date asc
        limit 20
    """)
    List<PublicEventListRes> findFeatured();

    @Select("""
        select e.id as id,
               e.title as title,
               e.slug as slug,
               e.short_description as shortDescription,
               et.name as eventTypeName,
               ec.name as categoryName,
               v.name as venueName,
               v.city as city,
               e.start_date as startDate,
               e.end_date as endDate,
               e.cover_image_id as coverImageId,
               e.is_featured as isFeatured,
               e.is_free as isFree,
               e.organizer_id as organizerId,
               (select min(tt.price) from ticket_types tt where tt.event_id = e.id and tt.is_active = true) as minPrice
        from events e
        left join master_event_types et on et.id = e.event_type_id
        left join master_event_categories ec on ec.id = e.category_id
        left join venues v on v.id = e.venue_id
        where e.is_active = true
          and e.is_public = true
          and e.status not in ('DRAFT', 'CANCELLED')
          and e.start_date between current_date and current_date + interval '30 days'
        order by e.start_date asc
    """)
    List<PublicEventListRes> findUpcoming();
}
