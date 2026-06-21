package com.uniora.ems.mapper;

import com.uniora.ems.dto.res.TicketTypeRes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TicketTypeMapper {

    @Select("""
        select tt.id as id,
               tt.event_id as eventId,
               tt.name as name,
               tt.description as description,
               tt.ticket_category_id as ticketCategoryId,
               tc.name as ticketCategoryName,
               tt.price as price,
               tt.currency_id as currencyId,
               c.code as currencyCode,
               tt.total_quantity as totalQuantity,
               tt.sold_quantity as soldQuantity,
               tt.reserved_quantity as reservedQuantity,
               (tt.total_quantity - tt.sold_quantity - tt.reserved_quantity) as availableQuantity,
               tt.seat_type_id as seatTypeId,
               st.name as seatTypeName,
               tt.section_name as sectionName,
               tt.sale_start_date as saleStartDate,
               tt.sale_end_date as saleEndDate,
               tt.min_per_order as minPerOrder,
               tt.max_per_order as maxPerOrder,
               tt.display_order as displayOrder,
               tt.is_active as isActive
        from ticket_types tt
        left join master_ticket_categories tc on tc.id = tt.ticket_category_id
        left join master_seat_types st on st.id = tt.seat_type_id
        left join master_currencies c on c.id = tt.currency_id
        where tt.event_id = #{eventId}
        order by tt.display_order, tt.id
    """)
    List<TicketTypeRes> findByEventId(Long eventId);
}
