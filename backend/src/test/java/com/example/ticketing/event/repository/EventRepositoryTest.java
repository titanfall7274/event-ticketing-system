package com.example.ticketing.event.repository;

import com.example.ticketing.event.domain.Event;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EventRepositoryTest {

    @Autowired private EventRepository eventRepository;
    @Autowired private EntityManager em;

    @Test
    @DisplayName(value = "공연을_저장하고_id로_조회한다")
    void eventSaveAndFindById() {
        // given
        LocalDateTime startAt = LocalDateTime.of(2026, 9, 2, 6, 34);
        Event event = new Event("Odessey", "IMAX", startAt);
        Event save = eventRepository.save(event);
        em.flush();
        em.clear();

        // when
        Optional<Event> result = eventRepository.findById(save.getId());
        Event findEvent = result.get();

        // then
        assertThat(findEvent.getId()).isNotNull();

        assertThat(findEvent.getTitle()).isEqualTo(save.getTitle());
        assertThat(findEvent.getPlace()).isEqualTo(save.getPlace());
        assertThat(findEvent.getStartAt()).isEqualTo(save.getStartAt());

        assertThat(findEvent.getCreatedAt()).isNotNull();
    }
}