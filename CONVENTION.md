# Convention

이 저장소에서 코드, 커밋, 테스트, API를 작성하는 기준이다. 이유가 코드만 봐서는 드러나지 않는 선택은 [기술 선택 기록](docs/decision-log.md)에 남긴다.

## 기술 스택

| 구분 | 사용 |
| --- | --- |
| Frontend | React, Vite, JavaScript, Axios, React Router, ESLint, Prettier |
| Backend | Java 21, Spring Boot 4, Spring Data JPA, Spring Security, jjwt, Validation, Swagger(springdoc) |
| Test | JUnit 5, Mockito(BDDMockito), AssertJ, Testcontainers, Jacoco, k6 |
| DB / Infra | MySQL 8.4(로컬·CI·운영 모두 Docker), Redis, Docker Compose, Prometheus, Grafana |
| 배포 | Oracle Cloud(OCI) Ubuntu VM, GitHub Actions, GHCR(컨테이너 이미지 저장소) |
| 선택 | Kafka, FastAPI, npm audit, Trivy, OWASP Dependency-Check, CodeQL, Dependabot |

## 브랜치

- `main`에는 PR로만 반영한다.
- 이슈 하나에 브랜치 하나를 만든다. GitHub 이슈 없이 브랜치를 만들지 않는다.
- 이름은 `{type}/{issue-number}-{short-name}`이고, 소문자와 하이픈만 쓴다.
  - `type`은 아래 커밋 접두사와 같은 목록에서 고른다.
  - 예: `chore/31-mysql-migration`, `feat/33-schedule-api`
- 병합되면 브랜치는 자동으로 삭제된다.

## 커밋

- 제목은 `{type}: {한글 내용}` 한 줄이다. 마침표는 찍지 않는다.
  - `type`: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`, `ci`, `perf`
  - 예: `feat: 지정석 선점 API 구현`
- 커밋 하나에는 의도 하나만 담는다. 기능 추가와 리팩터링을 섞지 않는다.
- 왜 바꿨는지가 제목만으로 드러나지 않으면 본문에 적는다.
- `Co-Authored-By` 같은 협업 태그는 붙이지 않는다.

## Pull Request

- 이슈 하나에 PR 하나를 만들고, 본문에 `Closes #{issue-number}`를 적는다.
- 병합은 squash merge만 허용한다. **PR 제목이 `main`의 커밋 제목이 되므로** PR 제목도 커밋 규칙을 따른다.
- 본문에는 목적, 주요 변경, 확인 방법(실행한 명령과 결과)을 적는다.

### 크기 제한

| 변경 줄 수 | 기준 |
| --- | --- |
| 400줄 이하 | 권장 |
| 400~800줄 | 허용. 본문에 나누지 않은 이유를 적는다 |
| 800줄 초과 | 나눠서 다시 올린다 |

- 줄 수는 `git diff --shortstat main...HEAD`의 추가와 삭제를 합친 값이다. 테스트 코드는 포함하고, `package-lock.json`처럼 자동 생성되는 파일은 뺀다.
- 나누는 순서: 리팩터링 → Entity·Repository → Service → Controller. 앞 PR이 병합돼도 `main`이 깨지지 않아야 한다.

## 릴리즈

- 버전은 `v{MAJOR}.{MINOR}.{PATCH}` 형식이다.
- 마일스톤 하나가 끝나면 `main`에 태그를 달고 GitHub Release를 만든다. Release 제목에는 버전과 마일스톤 이름을 함께 적는다. 예: `v0.1.0 콘서트 도메인 모델링`

| 시점 | 버전 |
| --- | --- |
| 콘서트 도메인 모델링 완료 (첫 릴리즈) | `v0.1.0` |
| 그 뒤 마일스톤 하나 완료 | MINOR를 올린다. 예: 조회 최적화 완료 → `v0.2.0` |
| 릴리즈 뒤 버그 수정 | PATCH를 올린다. 예: `v0.2.1` |
| 테스트·CI·배포 완료 | `v1.0.0` |
| 선택 마일스톤 완료 | MINOR를 올린다. 예: `v1.1.0` |

- Release 노트에는 해당 마일스톤에서 닫힌 이슈와 측정 결과 요약(쿼리 수, 처리량 등)을 적는다.

## Docker 이미지와 배포

테스트·CI·배포 마일스톤에서 이미지 빌드와 CD를 만들기 전까지는 태그와 Release만 만든다.

| 이벤트 | 이미지 (GHCR) | OCI 배포 |
| --- | --- | --- |
| PR | 빌드만 확인하고 푸시하지 않는다 | 하지 않는다 |
| `main` 병합 | `sha-{커밋 7자리}` 태그로 푸시 | 하지 않는다 |
| `v*` 태그 푸시 | 버전(`v0.3.0` 등)과 `latest` 태그로 푸시 | **한다** |

- 운영 배포는 릴리즈 태그에서만 한다. 이유는 [기술 선택 기록](docs/decision-log.md)에 있다.
- 이미지는 `linux/amd64`, `linux/arm64` 둘 다 만든다. OCI Always Free VM이 ARM64다.
- 롤백은 이전 릴리즈 태그의 이미지로 Compose를 다시 띄우는 방식으로 한다. `latest`가 아니라 버전 태그를 지정한다.

## 테스트

### 구조

- `// given`, `// when`, `// then` 주석으로 단계를 나눈다. 준비할 것이 없으면 `// given`을 생략한다. 실행과 검증이 한 문장이면 `// when & then`으로 합친다.
- `@DisplayName`에 상황과 기대 결과를 한글 문장으로 적는다. 예: `"이미 가입된 이메일이면 409를 반환한다."`
- Mock 준비는 BDDMockito의 `given(...).willReturn(...)`을 쓴다. `when(...)`은 `// when` 주석과 헷갈리므로 쓰지 않는다.
- 테스트 하나에는 관찰할 동작 하나만 둔다.

### 계층별 범위

| 계층 | 애노테이션 | 확인할 것 |
| --- | --- | --- |
| Controller | `@WebMvcTest` + MockMvc | HTTP 상태 코드, 요청 검증 실패, 응답 JSON 형식 |
| Service | `@ExtendWith(MockitoExtension.class)` | 분기와 예외, 협력 객체 호출 |
| Repository | `@DataJpaTest` + 실제 MySQL | 쿼리 결과, 제약 조건, 쿼리 수 |
| 통합 | `@SpringBootTest` + MockMvc | 인증 필터를 포함한 전체 흐름 |
| 동시성 | `@SpringBootTest` + 실제 MySQL | 동시 요청에서 성공한 건수 |

- DB가 필요한 테스트는 H2를 쓰지 않는다. 락 동작과 격리 수준이 MySQL과 달라서 근거가 되지 않는다.
- 경계값이 있는 규칙은 경계의 양쪽을 모두 테스트한다. 예: 예매 오픈 1초 전과 오픈 시각.

## REST API

### 기본 규칙

- 모든 경로는 `/api`로 시작한다.
- 자원 이름은 복수형 명사로 쓴다. 예: `/api/events`, `/api/reservations`
- 하위 자원은 부모가 있어야 의미가 있을 때만 중첩한다. 예: `/api/schedules/{scheduleId}/seats`
- 중첩은 한 단계까지만 둔다. 좌석 하나를 다룰 때는 `/api/seats/{seatId}`처럼 바로 접근한다.
- 상태를 바꾸는 동작이 CRUD에 맞지 않으면 하위 자원으로 표현한다. 예: 결제 승인은 `POST /api/reservations/{id}/payments`
- 현재 로그인한 회원의 자원은 `me`로 표현한다. 예: `GET /api/members/me`, `GET /api/reservations/me`

### 응답 형식

모든 응답은 `ApiResponse`로 감싼다.

```json
{ "code": "SUCCESS", "message": null, "data": { "eventId": 1 } }
```

```json
{ "code": "DUPLICATE_EMAIL", "message": "이미 가입된 이메일입니다", "data": null }
```

- `code`는 `ErrorCode`의 이름이다. 프론트는 `message`가 아니라 `code`로 분기한다. `message`는 화면에 그대로 보여줄 수 있는 문장이다.
- 시각은 ISO-8601 문자열이다. 예: `"2026-12-24T19:00:00"`

### 상태 코드

| 상황 | 코드 |
| --- | --- |
| 조회 성공 | 200 |
| 생성 성공 | 201 |
| 요청 형식·값 오류 | 400 `INVALID_INPUT` |
| 인증 없음·토큰 오류 | 401 |
| 권한 없음 | 403 |
| 자원 없음 | 404 |
| 현재 상태와 충돌 (중복 가입, 이미 선점된 좌석, 매진) | 409 |
| 서버 오류 | 500 `INTERNAL_ERROR` |

### 프론트 관점과 백엔드 관점

API 하나를 설계할 때 두 입장을 나란히 적고 결정을 남긴다. 같은 결정을 다시 고민하지 않기 위해서다.

- **프론트 입장**: 화면 하나를 그리려면 몇 번 호출해야 하는지, 받은 값을 그대로 쓸 수 있는지, 실패를 무엇으로 구분하는지
- **백엔드 입장**: 도메인 경계가 지켜지는지, 쿼리 비용, 캐시, 동시성, 응답이 다른 화면에서도 재사용되는지

| 결정 | 프론트 입장 | 백엔드 입장 | 선택 |
| --- | --- | --- | --- |
| 응답을 `ApiResponse`로 감싼다 | 성공과 실패를 같은 방식으로 파싱한다 | 예외 처리기 한 곳에서 형식을 보장한다 | 감싼다 |
| 생성 API는 id만 돌려준다 | 생성 직후 상세 화면으로 가려면 한 번 더 조회해야 한다 | 생성과 조회의 응답 형식이 따로 놀지 않는다 | id만. 화면에서 불편해지면 다시 본다 |
| 로그인 실패 시 이메일 없음과 비밀번호 틀림을 구분하지 않는다 | 사용자에게 무엇이 틀렸는지 알려줄 수 없다 | 계정이 있는지 노출하지 않는다 | 구분하지 않는다 (`LOGIN_FAILED`) |

결정이 필요한 API가 생기면 이 표에 행을 추가한다. 다음 항목은 해당 이슈에서 정한다.

- 좌석 배치도: 회차의 좌석 전체를 한 번에 줄지, 구역별로 나눠 줄지
- 좌석 상태 갱신: 프론트가 주기적으로 다시 조회할지, 서버가 변경을 밀어줄지
- 선점 실패: 이미 선점된 좌석과 매진을 다른 `code`로 나눌지
- 목록 페이징: offset 방식과 커서 방식 중 무엇을 쓸지
