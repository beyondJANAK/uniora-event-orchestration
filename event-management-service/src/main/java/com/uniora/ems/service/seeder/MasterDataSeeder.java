package com.uniora.ems.service.seeder;

import com.uniora.ems.entity.Currency;
import com.uniora.ems.entity.EventCategory;
import com.uniora.ems.entity.EventType;
import com.uniora.ems.entity.MasterDataEntity;
import com.uniora.ems.entity.SeatType;
import com.uniora.ems.entity.TicketCategory;
import com.uniora.ems.entity.VenueType;
import com.uniora.ems.repo.CurrencyRepository;
import com.uniora.ems.repo.EventCategoryRepository;
import com.uniora.ems.repo.EventTypeRepository;
import com.uniora.ems.repo.SeatTypeRepository;
import com.uniora.ems.repo.TicketCategoryRepository;
import com.uniora.ems.repo.VenueTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MasterDataSeeder {

    private final EventTypeRepository eventTypeRepository;
    private final EventCategoryRepository eventCategoryRepository;
    private final VenueTypeRepository venueTypeRepository;
    private final SeatTypeRepository seatTypeRepository;
    private final TicketCategoryRepository ticketCategoryRepository;
    private final CurrencyRepository currencyRepository;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seed() {
        try {
            seedEventTypes();
            seedEventCategories();
            seedVenueTypes();
            seedSeatTypes();
            seedTicketCategories();
            seedCurrencies();
            log.info("Master data seeder completed successfully");
        } catch (Exception e) {
            log.error("Master data seeder failed: {}", e.getMessage(), e);
        }
    }

    private void seedEventTypes() {
        if (eventTypeRepository.count() > 0) return;
        List<String> names = List.of("Conference", "Concert", "Workshop", "Meetup", "Webinar",
                "Trade Show", "Festival", "Seminar", "Exhibition", "Networking Event");
        int order = 0;
        for (String name : names) {
            EventType entity = new EventType();
            stamp(entity, name, order++);
            eventTypeRepository.save(entity);
        }
        log.info("Seeded {} event types", names.size());
    }

    private void seedEventCategories() {
        if (eventCategoryRepository.count() > 0) return;
        List<String> names = List.of("Music", "Technology", "Sports", "Food & Drink", "Health & Wellness",
                "Business", "Education", "Arts & Culture", "Charity", "Comedy", "Outdoor Adventure");
        int order = 0;
        for (String name : names) {
            EventCategory entity = new EventCategory();
            stamp(entity, name, order++);
            eventCategoryRepository.save(entity);
        }
        log.info("Seeded {} event categories", names.size());
    }

    private void seedVenueTypes() {
        if (venueTypeRepository.count() > 0) return;
        List<String> names = List.of("Indoor", "Outdoor", "Hybrid", "Virtual", "Rooftop",
                "Stadium", "Banquet Hall", "Conference Center", "Open Ground", "Auditorium");
        int order = 0;
        for (String name : names) {
            VenueType entity = new VenueType();
            stamp(entity, name, order++);
            venueTypeRepository.save(entity);
        }
        log.info("Seeded {} venue types", names.size());
    }

    private void seedSeatTypes() {
        if (seatTypeRepository.count() > 0) return;
        List<String> names = List.of("General Admission", "Reserved Seating", "VIP Lounge",
                "Standing", "Balcony", "Floor", "Box Seat");
        int order = 0;
        for (String name : names) {
            SeatType entity = new SeatType();
            stamp(entity, name, order++);
            seatTypeRepository.save(entity);
        }
        log.info("Seeded {} seat types", names.size());
    }

    private void seedTicketCategories() {
        if (ticketCategoryRepository.count() > 0) return;
        List<String> names = List.of("Early Bird", "Regular", "Premium", "VIP", "Student", "Group", "Complimentary", "Last Minute");
        int order = 0;
        for (String name : names) {
            TicketCategory entity = new TicketCategory();
            stamp(entity, name, order++);
            ticketCategoryRepository.save(entity);
        }
        log.info("Seeded {} ticket categories", names.size());
    }

    private void seedCurrencies() {
        if (currencyRepository.count() > 0) return;
        saveCurrency("NPR", "Nepalese Rupee", "Rs.", true);
        saveCurrency("USD", "US Dollar", "$", false);
        saveCurrency("INR", "Indian Rupee", "₹", false);
        saveCurrency("EUR", "Euro", "€", false);
        log.info("Seeded 4 currencies");
    }

    private void saveCurrency(String code, String name, String symbol, boolean isDefault) {
        Currency currency = Currency.builder()
                .code(code)
                .name(name)
                .symbol(symbol)
                .isDefault(isDefault)
                .build();
        currency.setActive(true);
        currency.setCreatedDate(LocalDateTime.now());
        currency.setCreatedBy(0L);
        currency.setModifiedDate(LocalDateTime.now());
        currency.setModifiedBy(0L);
        currencyRepository.save(currency);
    }

    private void stamp(MasterDataEntity entity, String name, int order) {
        entity.setName(name);
        entity.setDisplayOrder(order);
        entity.setActive(true);
        entity.setCreatedDate(LocalDateTime.now());
        entity.setCreatedBy(0L);
        entity.setModifiedDate(LocalDateTime.now());
        entity.setModifiedBy(0L);
    }
}
