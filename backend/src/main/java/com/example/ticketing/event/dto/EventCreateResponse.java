package com.example.ticketing.event.dto;

/**
 * 공연 등록 성공 응답 본문.
 *
 * <p>{@code ApiResponse}의 {@code data} 자리에 들어간다.</p>
 *
 * <pre>{@code
 * {"code": "SUCCESS", "message": null, "data": {"eventId": 1}}
 * }</pre>
 *
 * @param eventId 생성된 공연 id
 */
public record EventCreateResponse(Long eventId) {
}
