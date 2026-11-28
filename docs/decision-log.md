# Decision Log

기술 선택 중에서 **코드만 봐서는 알 수 없는 것**을 기록한다. 무엇을 골랐는지가 아니라 무엇을 버렸고 왜 버렸는지를 남긴다.

## 2026-11-28. 콘서트 도메인 모델링 이후 계획 재구성

기존 계획은 "Redis를 쓴다", "Kafka를 쓴다"처럼 기술 이름으로 마일스톤을 나눴다. 무엇을 풀려고 쓰는지가 빠져 있어서 결과를 설명할 근거가 남지 않는다.

선택은 풀어야 할 문제를 기준으로 나누는 것이다. 각 마일스톤은 문제 재현, 해결, 측정 비교 순서로 진행한다. 독립 마일스톤이던 테스트 심화, CI 확장, 문서화는 각 이슈 안으로 흩었다.

주제는 지정석과 스탠딩을 함께 파는 대형 콘서트다. 뮤지컬(회차 수백 개), 스포츠(구역 단위), 전시(수량만 있음)도 후보였다. 콘서트를 고른 이유는 동시성 모델을 두 가지 다룰 수 있어서다. 지정석은 좌석 한 행을 두고 다투고, 스탠딩은 남은 수량 한 행에 요청이 몰린다.

Kafka, 보안 스캔 자동화, FastAPI 마이그레이션은 선택 마일스톤으로 옮겼다. 핵심 흐름이 끝난 뒤 필요성을 보고 정한다.

## 2026-11-28. 운영 배포는 릴리즈 태그에서만

폐기한 안은 `main`에 병합될 때마다 OCI에 배포하는 것이다. 이슈 단위 PR로 바꾸면서 `main`에는 마일스톤 도중의 미완성 흐름이 들어간다. 예를 들어 선점 API는 병합됐는데 만료 처리는 아직 없는 상태가 운영에 나간다.

선택은 마일스톤이 끝날 때 다는 `v*` 태그에서만 배포하는 것이다. `main` 병합 때는 이미지만 `sha-*` 태그로 쌓는다. k6 측정 결과를 적을 때도 어느 버전에서 잰 값인지 태그로 고정할 수 있다.

## 2026-11-28. PR을 마일스톤 단위에서 이슈 단위로 변경

폐기한 안은 마일스톤 하나를 PR 하나로 올리고 커밋을 이슈 단위로 나누는 기존 방식이다.

squash merge만 허용하면서 이 방식이 맞지 않게 됐다. PR 하나가 `main`에서 커밋 하나로 합쳐지므로 이슈 단위 커밋이 사라진다. 마일스톤 PR은 리뷰하기에도 너무 크다.

선택은 이슈 하나에 PR 하나다. 크기 제한은 [CONVENTION.md](../CONVENTION.md#크기-제한)에 있다.

## 2026-11-28. 포트는 경계가 필요한 곳에만 둔다

폐기한 안은 전체를 헥사고날 구조로 바꾸는 것이다. `Event` CRUD 같은 곳에 포트를 씌우면 인터페이스만 늘고 바꿔 끼울 구현이 없다.

선택은 기능별 패키지와 계층 구조를 유지하고, 다음 조건 중 하나를 만족할 때만 포트를 두는 것이다.

- 구현을 바꿔 끼우며 같은 테스트로 비교해야 한다 (`SeatLock`)
- DB 트랜잭션이 끝난 뒤 외부 호출을 해야 한다 (`PaymentGateway`)
- 저장소나 발행 수단이 나중에 바뀔 예정이다 (`WaitingQueue`, `EventPublisher`)

## 2026-11-28. Database를 PostgreSQL에서 MySQL로 되돌림

2026-08-28 결정의 전제는 배포 대상이 Supabase라는 것이었다. 배포 대상을 OCI Ubuntu VM으로 바꾸면서 그 전제가 사라졌다.

MySQL을 고른 이유:

- 학습 목표가 MySQL 심화다. Oracle을 먼저 공부했으므로 기본 격리 수준(REPEATABLE READ와 READ COMMITTED), 갭 락 유무, 시퀀스 유무, 클러스터드 인덱스를 비교하며 볼 수 있다.
- `IDENTITY` 전략에서 JPA batch insert가 꺼지는 문제를 좌석 일괄 생성에서 직접 겪는다.
- 로컬, CI, 운영이 모두 같은 `mysql` Docker 이미지를 쓴다. 2026-08-28 결정의 "동시성 테스트는 운영과 같은 DB에서" 원칙은 그대로 지킨다.

OCI HeatWave(관리형 MySQL)는 설정 제약이 있어 `performance_schema`와 슬로우 쿼리 분석에 불리하다. 선택 마일스톤의 비교 과제로 남긴다.

전환은 테이블이 `member`, `event` 두 개뿐인 지금, 콘서트 도메인 모델링의 첫 이슈로 한다.

## 2026-08-28. Database를 MySQL에서 PostgreSQL로 변경 (2026-11-28에 되돌림)

폐기한 안 두 개다.

1. MySQL + Docker Compose (로드맵 원안)
2. 개발 중에는 H2, 막바지에만 PostgreSQL

선택은 로컬, CI, 운영 모두 PostgreSQL이다. 로컬은 Docker Compose로 `postgres:18-alpine`을 띄우고, 배포는 Supabase를 쓴다.

이유:

- 최종 배포 대상을 Supabase로 정했고 Supabase는 PostgreSQL이다. 로컬을 MySQL로 두면 방언 차이를 배포 직전에 몰아서 겪는다.
- H2안을 버린 이유가 더 크다. 이 프로젝트의 핵심 목표는 좌석 예매 동시성이다(동시성 마일스톤). 그런데 H2는 `SELECT ... FOR UPDATE`의 락 동작, 트랜잭션 격리 수준, 데드락 감지가 PostgreSQL과 다르다. H2에서 통과한 동시성 테스트는 PostgreSQL에서의 근거가 되지 못한다.
- Docker Compose는 Redis와 Kafka에서 어차피 필요하다. H2로 미뤄서 얻는 이득이 "초반에 Docker를 안 쓴다" 하나뿐이었다.

영향:

- Testcontainers 대상이 PostgreSQL로 바뀐다 (Issue #32).
- `spring-boot-starter-data-jpa`가 들어간 시점부터 DataSource 없이는 애플리케이션이 부팅되지 않는다. 따라서 Backend CI에도 PostgreSQL service container가 필요하다.

## 2026-08-28. Backend를 Java 21로 재생성

Java 17에서 21로 올리는 것 자체는 `build.gradle` 한 줄이지만, JPA와 Validation, Lombok 의존성을 동시에 추가해야 해서 start.spring.io에서 새로 받아 교체했다. Spring Boot는 4.1.0에서 4.1.1로 같이 올라갔다.

주의할 점이 하나 있다. Spring Boot 4부터 web starter 이름이 `spring-boot-starter-web`이 아니라 `spring-boot-starter-webmvc`다. 테스트 쪽 import 경로도 `org.springframework.boot.webmvc.test.autoconfigure`로 바뀌었다. 인터넷의 Boot 3 예제를 그대로 붙이면 컴파일되지 않는다.

## 2026-08-28. Frontend에서 TypeScript 제거

2026-11-28 재검토에서도 유지했다. 화면이 늘어 API 응답 타입 실수가 반복되면 선택 마일스톤에서 전환한다.

Issue #6의 원안은 Vite + React + TypeScript였으나 순수 JavaScript로 바꿨다.

이유는 학습 범위를 React 자체에 집중하기 위해서다. 백엔드 쪽에 새로 익힐 것이 많은 상태에서 타입 시스템까지 동시에 다루지 않기로 했다.

영향:

- `npm run build`가 `tsc -b` 없이 `vite build` 단독으로 동작한다.
- ESLint에서 TypeScript 파서를 걷어냈다. JSX 파싱을 그 파서가 대신 해주고 있었으므로, `parserOptions.ecmaFeatures.jsx`를 직접 켜야 한다.

## 2026-09-02. Spring Security를 두 단계로 나눠 도입

Issue #14(회원가입)에서 비밀번호 해시가 필요했다. `BCryptPasswordEncoder`는 `spring-boot-starter-security`에 들어 있는데, 이 스타터를 넣는 순간 자동 설정된 필터 체인이 모든 요청에 인증을 걸어 기존 `/api/health` 테스트가 깨진다.

폐기한 안은 #14에서 스타터와 `SecurityFilterChain`을 한꺼번에 작성하는 것이다. 회원가입 이슈에 인증 설계가 딸려 들어와 범위가 커진다.

선택은 #14에서 `spring-security-crypto`만 넣는 것이다. 이 모듈에는 `spring-security-config`와 `spring-security-web`이 없어서 필터 체인 자동 설정이 아예 켜지지 않는다. `PasswordEncoder` 빈만 쓰고 넘어갔고, 필터 체인은 인증이 실제로 필요해진 #15에서 `spring-boot-starter-security`와 함께 작성했다.

`PasswordEncoderConfig`의 빈은 #15에서 그대로 재사용된다. 교체 비용은 없었다.

## 2026-09-02. JWT 라이브러리로 jjwt 선택

폐기한 안은 `spring-boot-starter-oauth2-resource-server`다. `JwtDecoder`/`JwtEncoder` 빈과 `oauth2ResourceServer()` DSL을 쓰면 커스텀 필터와 엔트리포인트를 거의 작성하지 않아도 된다.

선택은 jjwt 0.12.6이다. 코드는 더 많지만 토큰 생성, 서명, 파싱과 `OncePerRequestFilter`를 직접 쓰는 편이 이 저장소의 학습 목적에 맞다.

주의할 점이 하나 있다. `jjwt-jackson`은 Jackson 2를 끌어온다. 본체는 Boot 4라서 Jackson 3(`tools.jackson`)을 쓰므로 두 버전이 함께 있게 된다. jjwt 내부 직렬화에만 쓰여서 충돌하지 않는다.

## 2026-08-28. Issue #8보다 Issue #9를 먼저 진행

스택 변경으로 Backend를 재생성하면서 JPA가 들어왔고, DB 없이는 `./gradlew test`가 실패하는 상태가 됐다. 이 상태를 오래 두지 않으려고 Issue #9를 앞당겼다.

Issue #8(Frontend CI)은 DB와 무관해서 순서를 바꿔도 충돌하지 않는다.
