# Ticketing Platform

지정석과 스탠딩을 함께 파는 대형 콘서트 예매 시스템입니다. 예매 오픈 순간의 동시성, 결제 실패, 트래픽 집중을 재현하고 해결한 뒤 수치로 비교합니다.

React · Spring Boot · JPA · MySQL · Redis · OCI

<details>
<summary>Frontend / Backend 구조</summary>

![Frontend / Backend 구조](docs/assets/structure.svg)

> 실제 코드 기준의 요청 흐름도이며, 구조가 바뀌면 [generate-structure.mjs](docs/assets/source/generate-structure.mjs)로 갱신한다.

</details>

## 다루는 문제

- 조회 최적화: N+1, 페이징, 인덱스와 `EXPLAIN`
- 동시성: 지정석 행 락, 스탠딩 수량 경합, InnoDB 데드락, Redis 분산 락
- 선점과 결제: 선점 만료, 결제 실패 보상, 멱등성
- 오픈 트래픽: k6 부하 테스트, Redis 대기열
- 그 외: Outbox 기반 후처리, Spring Security 심화, OCI 배포

## Project Status

진행 상황은 [GitHub Milestones](https://github.com/titanfall7274/event-ticketing-system/milestones)에서 확인합니다.

## 문서

- [컨벤션](CONVENTION.md): 기술 스택, 커밋, 테스트, REST API
- [실행 방법](run.md)
- [기술 선택 기록](docs/decision-log.md)
