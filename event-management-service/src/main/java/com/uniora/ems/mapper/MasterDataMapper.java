package com.uniora.ems.mapper;

import com.uniora.ems.dto.res.CurrencyRes;
import com.uniora.ems.dto.res.MasterDataRes;
import com.uniora.ems.entity.Currency;
import com.uniora.ems.entity.EventCategory;
import com.uniora.ems.entity.EventType;
import com.uniora.ems.entity.SeatType;
import com.uniora.ems.entity.TicketCategory;
import com.uniora.ems.entity.VenueType;

public class MasterDataMapper {

    private MasterDataMapper() {}

    public static MasterDataRes toRes(EventType e) {
        return MasterDataRes.builder()
                .id(e.getId()).name(e.getName()).description(e.getDescription())
                .iconName(e.getIconName()).displayOrder(e.getDisplayOrder()).isActive(e.isActive())
                .build();
    }

    public static MasterDataRes toRes(EventCategory e) {
        return MasterDataRes.builder()
                .id(e.getId()).name(e.getName()).description(e.getDescription())
                .iconName(e.getIconName()).displayOrder(e.getDisplayOrder()).isActive(e.isActive())
                .build();
    }

    public static MasterDataRes toRes(VenueType e) {
        return MasterDataRes.builder()
                .id(e.getId()).name(e.getName()).description(e.getDescription())
                .displayOrder(e.getDisplayOrder()).isActive(e.isActive())
                .build();
    }

    public static MasterDataRes toRes(SeatType e) {
        return MasterDataRes.builder()
                .id(e.getId()).name(e.getName()).description(e.getDescription())
                .displayOrder(e.getDisplayOrder()).isActive(e.isActive())
                .build();
    }

    public static MasterDataRes toRes(TicketCategory e) {
        return MasterDataRes.builder()
                .id(e.getId()).name(e.getName()).description(e.getDescription())
                .colorCode(e.getColorCode()).displayOrder(e.getDisplayOrder()).isActive(e.isActive())
                .build();
    }

    public static CurrencyRes toRes(Currency e) {
        return CurrencyRes.builder()
                .id(e.getId()).code(e.getCode()).name(e.getName()).symbol(e.getSymbol())
                .isDefault(e.isDefault()).isActive(e.isActive())
                .build();
    }
}
