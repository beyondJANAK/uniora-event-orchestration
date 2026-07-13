package com.uniora.ems.entity;

import com.uniora.shared_library.base.entity.AuditActiveEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@Entity
@Table(name = "ticket_types")
@AllArgsConstructor
@NoArgsConstructor
public class TicketType extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "ticket_type_seq_gen", sequenceName = "ticket_type_seq", allocationSize = 1)
    @GeneratedValue(generator = "ticket_type_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "ticket_category_id", nullable = false)
    private Long ticketCategoryId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "currency_id")
    private Long currencyId;

    @Column(name = "total_quantity", nullable = false)
    private int totalQuantity;

    @Column(name = "sold_quantity")
    private int soldQuantity;

    @Column(name = "reserved_quantity")
    private int reservedQuantity;

    @Column(name = "seat_type_id")
    private Long seatTypeId;

    @Column(name = "section_name", length = 100)
    private String sectionName;

    @Column(name = "sale_start_date")
    private LocalDateTime saleStartDate;

    @Column(name = "sale_end_date")
    private LocalDateTime saleEndDate;

    @Column(name = "min_per_order")
    private int minPerOrder;

    @Column(name = "max_per_order")
    private int maxPerOrder;

    @Column(name = "display_order")
    private int displayOrder;
}
