package com.example.ticketing.event.controller;

import com.example.ticketing.event.dto.EventCreateRequest;
import com.example.ticketing.event.dto.EventCreateResponse;
import com.example.ticketing.event.service.EventService;
import com.example.ticketing.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 공연 관련 HTTP 엔드포인트.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    /**
     * 공연을 등록하고 성공하면 201 Created와 생성된 공연 id를 돌려준다.
     *
     * <p>{@code @Valid} 실패 시 {@code MethodArgumentNotValidException}이 올라가고
     * {@code GlobalExceptionHandler}가 400 {@code INVALID_INPUT}으로 응답한다.</p>
     *
     * <pre>{@code
     * {
     * "code": "SUCCESS",
     * "message": null,
     * "data": { "eventId": 1 }
     *  }
     * }</pre>
     *
     * @param request 공연 등록 요청 본문
     * @return 생성된 공연 id를 담은 공통 응답
     */
    @PostMapping("/events")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<EventCreateResponse> create(@Valid @RequestBody EventCreateRequest request) {
        Long eventId = eventService.create(request);
        return ApiResponse.success(new EventCreateResponse(eventId));
    }
}
