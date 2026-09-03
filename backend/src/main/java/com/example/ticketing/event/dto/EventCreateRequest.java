package com.example.ticketing.event.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * 공연 등록 요청 본문.
 *
 * <p>검증은 컨트롤러의 {@code @Valid}가 수행한다.</p>
 * <p>실패하면 {@code GlobalExceptionHandler}가 400 {@code INVALID_INPUT}으로 바꾼다.</p>
 *
 * <p>{@code startAt}에 {@code @NotBlank}를 쓰면 안 된다. 문자열 전용 제약이라
 * {@code LocalDateTime}에는 적용할 검증기가 없어 500으로 떨어진다.</p>
 *
 * @param title   공연명. 공백 불가, 100자 이하
 * @param place   공연 장소. 공백 불가
 * @param startAt 공연 시작 일시. {@code null} 불가, 미래여야 한다
 */
public record EventCreateRequest(
        @NotBlank(message = "공연명은 필수입니다")
        @Size(max = 100, message = "공연명은 100자 이하여야 합니다")
        String title,

        @NotBlank(message = "장소는 필수입니다")
        String place,

        @NotNull(message = "공연 시작 일시는 필수입니다")
        @Future(message = "공연 시작 일시는 미래여야합니다")
        LocalDateTime startAt
) {
}
