# HR 자동화 플랫폼 작업 인계

다른 계정 또는 대화방에서 이 프로젝트를 이어갈 때 이 문서와 `AGENTS.md`를 먼저 읽는다. 작업 디렉터리는 `C:\project\hr-automation`이며 Git 원격은 `https://github.com/dlqudals12/hr-automation.git`이다. 다른 컴퓨터에서는 이 저장소를 clone한 뒤 작업한다. `.env`, `frontend/node_modules`, 각 모듈의 `build`, `.gradle-home`, `local-files`는 비밀값 또는 생성 산출물일 수 있어 공유하지 않는다.

## 요청과 기준

- 초기 요구사항: 사용자가 제공한 [원본 명세](INITIAL_SPECIFICATION.md), [원본 스키마](ORIGINAL_HR_SCHEMA.sql)를 바탕으로 Java 21·Spring Boot 3.x·Gradle 다중 모듈과 React/Vite HR 업무 플랫폼을 구현한다.
- 코드 규칙: 루트 `AGENTS.md`. `C:\practice\paymentModule`은 읽기 전용 스타일·패키지 참고이며 결제 전용 기능은 가져오지 않는다.
- 최신 프런트 지시서: [PROTOTYPE_SPEC.md](PROTOTYPE_SPEC.md). 원문은 개인 설정 부분에서 중간에 끝난다. [PROTOTYPE_DESIGN.md](PROTOTYPE_DESIGN.md)와 [Jira 참고 이미지](prototype-jira-reference.png)도 함께 본다.
- 사용자 우선 요청: 프런트는 라우터/API/인터페이스/화면 분리, 백엔드는 도메인별 DTO request/response class, 모든 동적 쿼리 QueryDSL Custom/Impl, Controller→Service, Lombok 생성자 주입, 자세한 Javadoc·단계 주석, Swagger, PaymentModule 스타일·패키지 구조, 공통 `AuthUtil`은 hr-core.
- 운영 DB/SSH/ITSM/Jenkins, 실제 고객 데이터와 실제 AI 계정 접근 금지. 커밋·push·배포는 별도 명시적 승인 필요.

## 현재 구현

- 백엔드: `hr-automation` 실행 모듈, `hr-core` 공통 Entity·계약·AuthUtil, member/customer/inquiry/file 업무 모듈. Java 21, Spring Boot 3.5.7, Gradle 9.3. 문의 상태 `inquiryStatus` 8종, 변경 일시, `inquiry_history`, 동일 트랜잭션 이력 저장, QueryDSL 목록·상태별 건수, JWT·Swagger. 상세 상태는 명시적 변경이며 AI 실행 상태와 독립.
- DB: 신규 DB용 `hr-automation/src/main/resources/sql/schema.sql`; 기존 DB용 수동 `migration/V2__inquiry_status_history.sql`. JPA는 `validate`, 자동 schema 수정 없음.
- Docker: 루트/프런트 Dockerfile, `compose.yml` 기본 DB+API+Nginx, `compose.dev.yml` 개발 포트, 선택 profile `rag`·`vector`. 현재 Docker Desktop 기동이 실패하여 실제 이미지/DB 실행은 검증하지 못함.
- 실제 프런트: `frontend/src/router`, `api`, `interfaces`, `pages`, `layout`, `state`, `components` 분리. 기본 업무 API 화면은 존재하지만 초기 명세 전체가 완성된 것은 아님.
- 화면 프로토타입: `/prototype`에서 백엔드 없이 대시보드, 전체/내/그룹 문의, 문의 등록·상세·상태 변경·작업 선택, 고객사·프로젝트·그룹, AI 계정·지침·가드레일, 시스템 설정을 탐색한다. `frontend/src/api/prototype.js`가 Mock 저장/AI 응답을 실제 API와 분리한다. 브라우저 `localStorage`에 예시 변경을 보관하며 다른 계정의 브라우저로 자동 이전되지 않는다.
- AI 대화 프로토타입: `/prototype/chat/{문의번호}`가 별도 창으로 열리고 동일 번호로 다시 열면 예시 대화가 유지된다. 스트리밍 단계, 도구 기록, SQL·Diff 예시, RUNNING/STOPPING/COMPLETED/FAILED/WAITING_INPUT/CANCELLED 상태를 Mock으로 확인한다. 실제 CLI·AI 호출은 없다.

## 실행과 검증

프런트만 실행:

```powershell
cd C:\project\hr-automation\frontend
npm ci
npm run dev
```

Vite가 표시한 주소 뒤에 `/prototype`을 붙인다. 기본 주소는 `http://localhost:5173/prototype`이다. `npm run build`와 `npm run test:prototype`(39개 메뉴·상세 경로 서버 렌더링)은 통과했다. 사용자가 직접 화면을 확인하겠다고 했으므로 브라우저에서의 최종 시각·동작 검증은 사용자에게 남겨 두었다. 이 도구 환경에서는 로컬 Vite 서버로 브라우저가 접속하지 못했으므로 UI 실제 클릭 검증을 완료했다고 주장하지 않는다.

백엔드는 Java 21과 ASCII 경로의 `GRADLE_USER_HOME`을 사용해 전체 Gradle `build`가 통과했고, 문의 상태 정상·중복·권한 테스트도 통과했다. Docker Compose 설정은 `docker compose --env-file .env.example -f compose.yml -f compose.dev.yml config --quiet`로 확인했다. 실제 컨테이너 실행은 미검증이다.

## 다음 작업

1. 사용자의 화면 피드백을 받아 프로토타입의 정보 밀도·동선·누락 기능을 조정한다. 특히 문의 등록 첨부파일, 프로젝트 Git 초기화, AI 대화방 상태 전환, 그룹 배정 흐름을 클릭해서 확인한다.
2. Mock 프로토타입과 실제 API의 경계를 유지한 채 승인된 화면부터 실제 백엔드 API로 연결한다. 프로토타입의 가짜 인증 URL/코드, CLI 출력, SQL·Diff 예시는 실제 계정이나 시스템 작업으로 취급하지 않는다.
3. 초기 명세의 미완료 백엔드 범위(문의 첨부, AI 대화/가드레일, RAG 등)는 별도 우선순위로 구현한다. 운영 연동은 현재 금지 상태를 유지한다.
4. 기존 DB가 있다면 백업·스키마 확인 후 수동 migration을 적용하고 JPA 검증을 수행한다. Docker 엔진이 가능한 환경에서 이미지 빌드·health check를 검증한다.

## 새 대화방에 붙일 문장

> `C:\project\hr-automation`의 `AGENTS.md`, `docs/HANDOFF.md`, `docs/INITIAL_SPECIFICATION.md`, `docs/ORIGINAL_HR_SCHEMA.sql`, `docs/PROTOTYPE_SPEC.md`, `docs/PROTOTYPE_DESIGN.md`, `docs/PROGRESS.md`를 읽고 현재 구현을 이어서 작업해 주세요. 기존 PaymentModule은 읽기 전용 참고입니다. 사용자에게서 받은 최신 화면 피드백을 우선 반영하고, 실제 외부 AI·운영 시스템에는 연결하지 마세요. 수정 후 프런트 빌드와 필요한 백엔드 검증을 수행하고 문서를 갱신해 주세요.
