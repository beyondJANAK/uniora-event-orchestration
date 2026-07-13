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

@Getter
@Setter
@Builder
@Entity
@Table(name = "venues")
@AllArgsConstructor
@NoArgsConstructor
public class Venue extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "venue_seq_gen", sequenceName = "venue_seq", allocationSize = 1)
    @GeneratedValue(generator = "venue_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "address_line_1", nullable = false)
    private String addressLine1;

    @Column(name = "address_line_2")
    private String addressLine2;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(length = 100)
    private String state;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "total_capacity")
    private Integer totalCapacity;

    @Column(name = "venue_type_id")
    private Long venueTypeId;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(name = "contact_email")
    private String contactEmail;

    @Column(name = "website_url", length = 500)
    private String websiteUrl;

    @Column(name = "cover_image_id")
    private Long coverImageId;

    @Column(name = "map_image_id")
    private Long mapImageId;

    @Column(name = "organizer_id", nullable = false)
    private Long organizerId;
}
