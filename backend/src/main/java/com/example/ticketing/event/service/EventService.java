package com.example.ticketing.event.service;

import com.example.ticketing.event.domain.Event;
import com.example.ticketing.event.dto.EventCreateRequest;
import com.example.ticketing.event.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;

    @Transactional
    public Long create(EventCreateRequest request) {
        // request의 값으로 Event를 만든다.
        Event event = new Event(request.title(), request.place(), request.startAt());

        // 저장 및 id 반환(재탐색)
        return eventRepository.save(event).getId();
    }
}
