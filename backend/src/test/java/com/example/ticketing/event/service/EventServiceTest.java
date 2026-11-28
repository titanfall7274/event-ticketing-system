package com.example.ticketing.event.service;

import com.example.ticketing.event.domain.Event;
import com.example.ticketing.event.dto.EventCreateRequest;
import com.example.ticketing.event.repository.EventRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {
    @Mock private EventRepository eventRepository;
    @InjectMocks private EventService eventService;

    private final LocalDateTime startAt = LocalDateTime.of(2026, 12, 1, 19, 0);
    private final EventCreateRequest request =
            new EventCreateRequest("Odessey", "IMAX", startAt);

    /**
     * <ol>
     *   <li>반환값이 저장된 id인가</li>
     *   <li>request 값이 {@code Event}로 제대로 옮겨졌는가
     * </ol>
     *
     * <p>{@code createdAt}은 {@code @CreationTimestamp}는 실제 INSERT시점에 채워지는데 DB가 없어 {@code null}이다.</p>
     */
    @Test
    @DisplayName("공연을 저장하고 id를 반환한다.")
    void createEvent() {
        // given - save가 불리면 id가 붙은 Event를 돌려주도록 조작한다.
        //          진짜 DB라면 이 id를 시퀀스가 채워 준다.
        given(eventRepository.save(any(Event.class))).willAnswer(invocation ->
        {
            Event saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 1L);
            return saved;
        });

        // when
        Long eventId = eventService.create(request);

        // then
        // 1. 반환값
        assertThat(eventId).isEqualTo(1L);

        // 2. save에 넘어간 Event를 붙잡아 확인
        ArgumentCaptor<Event> captor = ArgumentCaptor.forClass(Event.class);
        verify(eventRepository).save(captor.capture());

        Event saved = captor.getValue();
        assertThat(saved.getTitle()).isEqualTo("Odessey");
        assertThat(saved.getPlace()).isEqualTo("IMAX");
        assertThat(saved.getStartAt()).isEqualTo(startAt);
    }
}