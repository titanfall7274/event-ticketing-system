package com.example.ticketing.event.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 공연 정보를 담는 엔티티.
 *
 * <p>시각을 뜻하는 필드가 둘이라 역할을 구분한다.</p>
 *
 * <ul>
 *   <li>{@code startAt} - 공연 시작 일시. 등록자가 정한 값이다.</li>
 *   <li>{@code createdAt} - 레코드 생성 시각. {@code @CreationTimestamp}가 INSERT 시점에 채운다.</li>
 * </ul>
 *
 * <p>좌석은 여기서 들고 있지 않는다. Issue #18에서 {@code Seat}가 이 엔티티를
 * {@code @ManyToOne}으로 참조하는 방향으로 붙는다.</p>
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(of = {"id", "title", "place", "createdAt"})
public class Event {

    @Id @GeneratedValue // sequnece
    @Column(name = "event_id")
    private Long id;

    @Column(nullable = false)
    private String title; // 공연명

    @Column(nullable = false)
    private String place; // 장소

    @Column(nullable = false)
    private LocalDateTime startAt; // 공연 시작 일시 - 등록자 지정

    @CreationTimestamp
    private LocalDateTime createdAt;
//    private int totlaSeats; // 총 좌석 수 (Milestone 7)

    public Event(String title, String place, LocalDateTime startAt) {
        this.title = title;
        this.place = place;
        this.startAt = startAt;
    }

    // 정적 팩토리(필요할 경우)

    // 비즈니스 로직(필요할 경우)
}
