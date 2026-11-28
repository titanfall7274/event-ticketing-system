package com.example.ticketing.event.controller;

import com.example.ticketing.event.dto.EventCreateRequest;
import com.example.ticketing.event.service.EventService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link EventController} 슬라이스 테스트.
 *
 * <p>웹 계층과 {@code GlobalExceptionHandler}만 로드하고 {@code EventService}는 목으로 넣는다.</p>
 * <p>요청 JSON이 제대로 바인딩·검증되고 정해진 형식으로 응답하는지 확인합니다.</p>
 */
@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private EventService eventService;

    /** {@code @Future}를 통과해야 하므로 미래 시각을 쓴다. */
    private final LocalDateTime START_AT = LocalDateTime.of(2026, 12, 1, 19, 0);

    @Test
    @DisplayName("정상 201, eventId를 반환한다")
    void createSuccess() throws Exception {
        // given
        given(eventService.create(any(EventCreateRequest.class))).willReturn(1L);
        String body = objectMapper.writeValueAsString(
                new EventCreateRequest("Odyssey", "IMAX", START_AT)
        );

        // when/then
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.eventId").value(1));
    }

    @Test
    @DisplayName("제목이 비고 공연 일시가 과거면 400 INVALID_INPUT, 서비스는 호출되지 않는다")
    void createInvalidInput() throws Exception {
        // given - 제목 공백, 일시는 이미 지난 날짜
        String body = objectMapper.writeValueAsString(
                new EventCreateRequest("", "IMAX", LocalDateTime.of(2020, 1, 1, 19, 0))
        );

        // when/then
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.data").doesNotExist());

        // 검증에서 걸렸으므로 서비스까지 내려가지 않는다
        verify(eventService, never()).create(any(EventCreateRequest.class));
    }
}
