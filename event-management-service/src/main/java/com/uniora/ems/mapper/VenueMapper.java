package com.uniora.ems.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uniora.ems.dto.res.VenueRes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Optional;

@Mapper
public interface VenueMapper {

    @Select("""
        select v.id as id,
               v.name as name,
               v.description as description,
               v.address_line_1 as addressLine1,
               v.address_line_2 as addressLine2,
               v.city as city,
               v.state as state,
               v.country as country,
               v.postal_code as postalCode,
               v.latitude as latitude,
               v.longitude as longitude,
               v.total_capacity as totalCapacity,
               v.venue_type_id as venueTypeId,
               vt.name as venueTypeName,
               v.contact_phone as contactPhone,
               v.contact_email as contactEmail,
               v.website_url as websiteUrl,
               v.cover_image_id as coverImageId,
               v.map_image_id as mapImageId,
               v.organizer_id as organizerId,
               v.is_active as isActive,
               v.created_date as createdDate
        from venues v
        left join master_venue_types vt on vt.id = v.venue_type_id
        where v.id = #{id}
    """)
    Optional<VenueRes> findById(Long id);

    @Select("""
        select v.id as id,
               v.name as name,
               v.description as description,
               v.address_line_1 as addressLine1,
               v.address_line_2 as addressLine2,
               v.city as city,
               v.state as state,
               v.country as country,
               v.postal_code as postalCode,
               v.latitude as latitude,
               v.longitude as longitude,
               v.total_capacity as totalCapacity,
               v.venue_type_id as venueTypeId,
               vt.name as venueTypeName,
               v.contact_phone as contactPhone,
               v.contact_email as contactEmail,
               v.website_url as websiteUrl,
               v.cover_image_id as coverImageId,
               v.map_image_id as mapImageId,
               v.organizer_id as organizerId,
               v.is_active as isActive,
               v.created_date as createdDate
        from venues v
        left join master_venue_types vt on vt.id = v.venue_type_id
        where v.organizer_id = #{organizerId}
          and (#{searchValue} = '' or v.name ilike concat('%', #{searchValue}, '%')
                   or v.city ilike concat('%', #{searchValue}, '%'))
        order by v.name
    """)
    Page<VenueRes> getMyVenues(@Param("organizerId") Long organizerId, @Param("searchValue") String searchValue, Page<VenueRes> page);

    @Select("""
        select v.id as id,
               v.name as name,
               v.description as description,
               v.address_line_1 as addressLine1,
               v.address_line_2 as addressLine2,
               v.city as city,
               v.state as state,
               v.country as country,
               v.postal_code as postalCode,
               v.latitude as latitude,
               v.longitude as longitude,
               v.total_capacity as totalCapacity,
               v.venue_type_id as venueTypeId,
               vt.name as venueTypeName,
               v.contact_phone as contactPhone,
               v.contact_email as contactEmail,
               v.website_url as websiteUrl,
               v.cover_image_id as coverImageId,
               v.map_image_id as mapImageId,
               v.organizer_id as organizerId,
               v.is_active as isActive,
               v.created_date as createdDate
        from venues v
        left join master_venue_types vt on vt.id = v.venue_type_id
        where v.organizer_id = #{organizerId}
          and v.is_active = true
          and (#{searchValue} = '' or v.name ilike concat('%', #{searchValue}, '%')
                   or v.city ilike concat('%', #{searchValue}, '%'))
        order by v.name
    """)
    Page<VenueRes> searchActiveVenues(@Param("organizerId") Long organizerId, @Param("searchValue") String searchValue, Page<VenueRes> page);
}
