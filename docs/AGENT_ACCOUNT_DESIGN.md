# Agent 계정 연동 구현 경계

## 현재 확정된 경계

- `AGENT_ACCOUNT`는 사용자별 Agent 계정과 인증 상태를 관리한다. 같은 사용자는 여러 계정을 등록할 수 있다.
- `AGENT_SESSION`은 대화 자체다. 프로젝트·문의에 연결될 수 있지만 특정 Agent 계정에 종속되지 않는다. `EXTERNAL_SESSION_ID`에는 실제 Agent가 발급한 대화 식별자를 기록한다.
- `AGENT_EXECUTION`은 대화 중 한 번의 AI 실행이다. 실행 시 선택한 `AGENT_ACCOUNT_ID`는 필수이며, 실행 요청 사용자 `USER_ID`와 구분한다.
- 자동 최초 분석도 실행 레코드를 만들기 전에 사용할 계정을 확정한다. 계정을 확정하지 못한 경우 실행 레코드를 만들지 않고 접수 실패 또는 재시도 상태를 별도로 처리해야 한다.
- 로그인 결과의 access·refresh token은 암호화해 `AGENT_ACCOUNT`에 저장한다. 두 `*_TOKEN_AT`은 DB 기록 일시다. 토큰과 `ACCOUNT_PATH`는 API 응답·로그·SSE에 노출하지 않는다.
- 이번 개발은 `AgentProcessor`·`AgentProcessorRegistry`로 Agent 유형별 구현을 선택한다. Codex 구현체는 계정별 홈에서 `codex login --device-auth`를 시작하고 사용자의 인증 완료 확인 요청 시 `auth.json`과 CLI 상태를 확인한다.

## 소유권과 상태

| 항목 | 설계 |
| --- | --- |
| 계정 소유자 | `AGENT_ACCOUNT.USER_ID`가 실제 소유자다. `CREATED_BY`는 감사 기록이다. |
| 접근 범위 | 일반 사용자는 자신의 계정만 조회·수정한다. 관리자의 타인 계정 접근은 별도 관리 기능이 확정되기 전까지 허용하지 않는다. |
| 계정 경로 | 서버 설정의 보관 루트 아래 `users/{userId}/accounts/{UUID}`로 생성한다. 로컬 기본값은 `hr-ai/src/main/resources/codex-data`다. |
| 초기 상태 | 등록 시 `UNAUTHENTICATED`다. 인증 시도는 `AUTHENTICATING`, 검증 성공은 `AUTHENTICATED`, 실패는 `FAILED`, 만료 확인은 `EXPIRED`다. |
| 사용 여부 | `USE_YN`은 계정 목록·실행 대상 선택에 적용한다. 인증 해제와 계정 비활성화는 별도 행위다. |
| 상태 알림 | 상태 변경 트랜잭션이 커밋되면 `AgentAccountAuthChangedEvent`를 발행하고 소유자의 `loginId`로 `AGENT_ACCOUNT_AUTH_CHANGED` SSE를 보낸다. 본문에는 문자열 계정 ID와 인증 상태만 포함한다. |

## 화면 및 API 초안

| 화면 | API | 용도 |
| --- | --- | --- |
| AI 계정 관리 목록 | `GET /api/v1/agent-accounts` | 로그인 사용자의 계정 목록과 인증 상태 조회 |
| AI 계정 상세 | `GET /api/v1/agent-accounts/detail?agentAccountId=...` | 계정 표시명·유형·인증 상태·사용량 조회. 내부 인증 경로는 제외 |
| AI 계정 등록 | `POST /api/v1/agent-accounts` | Agent 유형·표시명 등록. 소유자는 JWT에서 결정 |
| AI 계정 수정 | `PUT /api/v1/agent-accounts` | 본문 ID와 표시명 등 사용자 편집 필드 수정 |
| AI 계정 사용 여부 | `PATCH /api/v1/agent-accounts/use` | 본문 ID와 사용 여부 변경 |
| AI 계정 인증 상태 | `GET /api/v1/agent-accounts/auth/status?agentAccountId=...` | 연결 화면의 상태 재조회. SSE는 갱신 신호로만 사용 |
| AI 계정 연동 | `POST /api/v1/agent-accounts/auth` | Device Code 주소와 코드 반환 |
| AI 계정 인증 완료 확인 | `PUT /api/v1/agent-accounts/auth/complete` | 인증 파일과 CLI 상태 확인 후 결과 저장, 이어서 사용량 조회 |
| AI 계정 연동 취소 | `PUT /api/v1/agent-accounts/auth/cancel` | 진행 중인 인증 종료 |
| AI 계정 삭제 | `DELETE /api/v1/agent-accounts/{agentAccountId}` | 본인 계정과 인증 홈 삭제 |

Device Code 시작·취소·상태 확인 API와 실제 프런트 화면 `/ai/accounts`를 연결했다. Java OAuth·사용량 갱신·대화 실행은 후속 작업이다. Controller는 `@Secured`로 역할을 제한하고 Service가 계정 소유권과 상태 전이를 검증한다.

## 구현 상태와 미결정 항목

구현 위치는 Entity·인증 상태 Enum을 `hr-core/data/model/entity/agent`, 계정 Controller·Service·DTO와 `AgentProcessor` 구현을 `hr-ai/domain/agentaccount`, Repository를 `hr-ai/data/repository/agentaccount`로 둔다. `AgentEventListener`는 `hr-ai/event/agent`를 사용한다.

1. `AGENT_ACCOUNT` Entity·Repository·관리 Service·API와 실제 프런트 계정 화면을 구현했다. 계정 등록은 외부 인증 호출과 분리했다.
2. 계정별 홈 생성·경로 검증과 Codex Device Code 시작·수동 인증 완료 확인·SSE 상태 갱신을 구현했다. 실제 사용자 계정 인증 및 파일 권한은 수동 확인이 필요하다.
3. `AGENT_TOKEN_KEY_BASE64`가 설정된 경우 인증 토큰을 AES-GCM으로 암호화해 DB에 저장한다. 키가 없는 상태에서 인증을 완료할 수 없다. 인증 완료 후 Codex App Server에서 기본·추가 사용률과 다음 초기화 시각을 조회해 기존 계정 컬럼에 저장한다. 조회 실패는 인증 결과와 분리한다.
4. 여러 계정 중 **자동 최초 분석에 사용할 계정 선택 규칙**은 아직 정하지 않았다. 현재 `USER_SETTING.AGENT_TYPE`만으로는 같은 유형의 복수 계정 중 하나를 고를 수 없다.
5. 한 내부 세션에서 Agent 계정이 바뀔 때 기존 `EXTERNAL_SESSION_ID`를 재사용할지 여부는 AI 대화 기능을 설계할 때 결정한다.

## 이번 반영 범위

두 `schema.sql`에 AI 테이블을 추가했다. 지침 본문은 DB `CONTENT`에 저장하고 회사·개인 및 전체·프로젝트 범위를 분리했다. 프로젝트 적용은 N:M 매핑 테이블로 관리한다. `GUARDRAIL_MAPPING`은 설계 테이블만 포함했고 기능 구현은 보류한다. 기존 DB에는 `CREATE TABLE IF NOT EXISTS`만으로 컬럼 삭제나 제약 변경이 반영되지 않으므로 별도 마이그레이션이 필요하다.
