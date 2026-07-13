package com.uniora.ems.scheduler;

import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.TicketType;
import com.uniora.ems.enums.EventStatus;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.TicketTypeRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventStatusScheduler {

    private final EventRepository eventRepository;
    private final TicketTypeRepository ticketTypeRepository;

    @Scheduled(fixedRate = 15 * 60 * 1000)
    @Transactional
    public void autoStartEvents() {
        LocalDateTime now = LocalDateTime.now();
        List<Event> started = eventRepository.findAll().stream()
                .filter(e -> e.getStatus() == EventStatus.PUBLISHED)
                .filter(e -> !LocalDateTime.of(e.getStartDate(), e.getStartTime()).isAfter(now))
                .toList();
        started.forEach(e -> {
            e.setStatus(EventStatus.ONGOING);
            eventRepository.save(e);
        });
        if (!started.isEmpty()) {
            log.info("Auto-started {} event(s) to ONGOING", started.size());
        }
    }

    @Scheduled(fixedRate = 60 * 60 * 1000)
    @Transactional
    public void autoCompleteEvents() {
        LocalDateTime now = LocalDateTime.now();
        List<Event> completed = eventRepository.findAll().stream()
                .filter(e -> e.getStatus() == EventStatus.ONGOING)
                .filter(e -> !LocalDateTime.of(e.getEndDate(), e.getEndTime()).isAfter(now))
                .toList();
        completed.forEach(e -> {
            e.setStatus(EventStatus.COMPLETED);
            e.setCompletedAt(now);
            eventRepository.save(e);
        });
        if (!completed.isEmpty()) {
            log.info("Auto-completed {} event(s)", completed.size());
        }
    }

    @Scheduled(fixedRate = 5 * 60 * 1000)
    @Transactional
    public void checkSoldOutEvents() {
        List<Event> soldOut = eventRepository.findAll().stream()
                .filter(e -> e.getStatus() == EventStatus.PUBLISHED)
                .filter(this::isSoldOut)
                .toList();
        soldOut.forEach(e -> {
            e.setStatus(EventStatus.SOLD_OUT);
            eventRepository.save(e);
        });
        if (!soldOut.isEmpty()) {
            log.info("Marked {} event(s) as SOLD_OUT", soldOut.size());
        }
    }

    private boolean isSoldOut(Event event) {
        List<TicketType> activeTypes = ticketTypeRepository.findByEventId(event.getId()).stream()
                .filter(TicketType::isActive)
                .toList();
        if (activeTypes.isEmpty()) {
            return false;
        }
        return activeTypes.stream().allMatch(t -> t.getTotalQuantity() - t.getSoldQuantity() - t.getReservedQuantity() <= 0);
    }
}
