# HR 자동화 플랫폼 — 1차 개발 지시서

## 실행 지시
이 문서와 AGENTS.md, hr-schema.sql을 먼저 읽고 현재 작업 디렉터리에 초기 프로젝트를 구현한다. `C:\practice\paymentModule`은 구조·코딩 스타일·Gradle·인증·React 구현의 읽기 전용 참조다. 기존 프로젝트를 수정하거나 결제 코드를 그대로 복사하지 않는다. 초기 개발 범위는 승인되어 있으므로 중간 확인 없이 순서대로 진행한다. 시간/사용량이 부족하면 완료된 단위까지 빌드하고 docs/PROGRESS.md에 다음 작업을 기록한다. 실제 외부 시스템 연동은 금지한다.

## 목적
HR 문의를 접수하고 AI로 원인 분석, 관련 소스/DB 객체 탐색, 처리 계획 및 해결을 지원하는 내부 업무 플랫폼. 초기에는 업무 관리 기반과 AI 대화 기반을 구현한다. 향후 자동 해결은 문의 상세에서 실행하며 별도 전역 메뉴로 만들지 않는다.

## 기술 및 디렉터리
Java 21 필수, Spring Boot 3.x, Gradle wrapper multi module, Spring Data JPA, MariaDB, Spring Security/JWT, React/Vite(JSX, 기존 PaymentModule 스타일), Python FastAPI(별도 실행). JPA/React는 초기 구현 기본값이다. 단일 Java JVM으로 실행하며 Kafka/gRPC/MSA는 도입하지 않는다.

```
hr-automation-platform/
├── frontend/
├── hr-automation/
├── hr-core/
├── hr-member/
├── hr-customer/
├── hr-inquiry/
├── hr-ai/
├── hr-file/
├── hr-rag/
├── gradle/wrapper/
├── docs/
├── AGENTS.md
├── README.md
├── build.gradle
├── settings.gradle
├── gradlew
├── gradlew.bat
└── compose.yml
```
각 Java 모듈은 src/main/java/com/hr/{module}, src/main/resources, src/test/java 및 build.gradle. 업무 모듈은 기존 PaymentModule처럼 domain/{기능}/controller, dto/request, dto/response, service 및 data/repository/{기능}, 필요시 api/config/event/global/schedule. hr-core는 data/model/entity/{member,customer,inquiry,ai,file}, data/enums, data/dto, global/{exception,constant,util,properties}. hr-automation은 실행 클래스, 통합 설정, resources/application.yaml 및 환경별 설정, sql/schema.sql. 전체 Bean/Entity/Repository scan을 명시적으로 검증한다. hr-automation은 업무 모듈과 core를 의존하며 각 업무 모듈은 core를 의존한다. 모듈 간 서비스 호출은 필요한 공개 인터페이스로 제한하고 타 모듈 Repository 직접 접근 금지. 순환 의존 금지. 상세 디자인 패턴은 강제하지 않는다.

## 우선순위 1 — 기반 및 기본 업무 (완전 구현)
1. Gradle 빌드, Java 21 toolchain, 로컬 MariaDB compose, 환경변수 예시, Swagger/OpenAPI, 공통 응답/예외, JPA 감사 필드. hr-schema.sql을 초기 스키마로 사용하고 명시적으로 필요한 변경만 migration 및 문서에 기록. schema.sql은 신규 DB용, 기존 DB에 무단 적용 금지. 로컬 테스트용 관리자 초기화는 명시적인 환경변수와 local 프로필로 제한한다.
2. hr-member: user/team/user_setting. 회원 등록/조회/수정/비활성화, 로그인/JWT, USER/ADMIN 권한, 팀 관리 및 배정, 개인 테마/AI 기본 설정. 일반 사용자의 권한 상승 차단, 비밀번호 응답 제외. 관리자 전용 회원·팀 변경.
3. hr-customer: customer/customer_group/group_member/group_customer/customer_manager/project/project_environment. 고객사 CRUD 및 ITSM externalId(실제 동기화 제외), 팀별 고객사 담당 그룹, 회원·고객사 배정, 고객사 주담당자 한 명, 그룹 회원 상호 백업, 프로젝트 및 DEV/PROD 환경 등록. 중복 배정 및 팀 불일치 검증, 주담당자 동시 등록은 트랜잭션 잠금 등으로 방지. 삭제보다 비활성화 우선. 실제 Git/DB/SSH/Jenkins 연결 금지.
4. hr-file: 공통 파일 등록/다운로드/조회, 메타데이터 DB, 저장소 분리 가능한 경계. 초기 로컬 디렉터리(설정 가능), 향후 별도 파일 서버. 저장 키는 랜덤 식별자, 원본 이름은 표시용, 경로 순회 방지, 파일 크기 제한, 다운로드 권한 검증, 실패 시 파일/DB 정리. 모든 첨부/MD 파일에 공통 사용.
5. hr-inquiry: 문의 수동 등록/조회/상세/수정, 첨부파일, 출처 ITSM/EMAIL/PHONE/ETC. ITSM은 로컬 샘플 데이터만. 상태 RECEIVED/ANALYZING/ANALYZED/RESOLVING/VERIFYING/RESOLVED/COMPLETED/ON_HOLD. 초기에는 자동 상태 변경 없이 권한 있는 사용자만 명시적 변경. 고객사·프로젝트 관계 검증. 전체 문의(허용된 고객사), 내 문의(주담당 고객사), 그룹 문의(소속 그룹 전체 고객사, 본인 포함). 서버가 로그인 사용자 기준 scope=ALL/MY/GROUP을 계산한다. ADMIN 전체, USER는 담당/그룹 범위 기본값. 사용자 입력 ID만으로 권한 부여 금지. 검색, 페이지네이션, 고객사/상태/출처 필터.

## 우선순위 2 — UI (기본 업무와 함께 구현)
기존 React/Vite 구조 참고. 기본 블루·화이트(#2563D9, #F4F7FC), 다크 모드 옵션, 개인 설정 저장. 상단 HR 운영 / AI 관리 / 시스템 관리, 좌측 메뉴 전환. HR 운영: 대시보드, 전체 문의, 내 문의(기본 랜딩), 그룹 문의, AI 대화방, 고객사, 프로젝트. AI 관리: Agent 설정, AGENTS.md, 가드레일(미구현 메뉴는 준비 중 표시). 시스템 관리: 회원, 팀, 담당 그룹, 파일. 실제 API 연동된 목록/등록/수정/상세, 로딩·오류·빈 결과, 페이지네이션, 권한별 버튼. 문의 상세 탭: 문의 정보, 분석 결과, 처리 조건, 작업 계획, 처리 결과, 처리 이력. 이번에는 문의 정보만 실제 구현하고 나머지는 준비 중. AI 대화방 열기 버튼은 별도 브라우저 팝업, 문제 해결 실행은 비활성화 및 이유 표시. 가짜 성공/가짜 AI 결과 금지.

## 우선순위 3 — AI 기본 기능 (시간 남으면)
- hr-ai: conversation, conversation_message, agent_instruction, guardrail_rule, guardrail_mapping 기반 CRUD. 문의별 대화방 및 독립 대화방, 사용자/AI/SYSTEM/TOOL 메시지, 접근 권한은 문의/프로젝트 범위에서 검증. 대화 팝업에 메시지, Agent 선택(CODEX/CLAUDE_CODE), 입력창, 실행/중지 UI. 실제 엔진 대신 명확하게 표시된 테스트 엔진으로만 동작 검증. SSE 인증 및 연결 해제 처리. 방별 동시 실행 1건, 다른 방은 독립. 실행 중 전송 차단, 중지 완료 후 재활성화. 실제 CLI 실행은 로컬 무민감 샘플을 위한 opt-in 개발 기능으로만 후속 구현하며 기본 비활성화. native session/계정 영속화 상세는 보류.
- AGENTS.md 4종: COMPANY_GLOBAL, COMPANY_PROJECT, PERSONAL_GLOBAL, PERSONAL_PROJECT. 회사 규칙 관리자만, 개인 규칙 본인만 수정. 실제 파일은 hr-file, DB에는 fileId. 유형별 user/project 필수 여부와 중복 검증. 비밀정보 입력 금지 안내. 회사 정책은 개인 규칙으로 완화 불가.
- 가드레일: 동적 REGEX/KEYWORD/COLUMN/FILE_PATH/LENGTH 검증, MASK/REPLACE/REMOVE/BLOCK. IP/이메일/전화번호/사원번호 등 테스트 데이터 기반. 대화방 범위 동일 원본은 동일 토큰, 복원 가능한 값만 암호화 저장, 원본 검색용 keyed HMAC, 토큰 중복 방지, 복원 권한 검사. 비밀번호/API key는 제거/차단하고 복원 매핑 금지. 정규식 길이/입력 크기/실행 제한, 실패 시 차단. 원문을 로그에 기록하지 않는다. 실제 외부 AI 전송은 금지. 가드레일 단독으로 안전한 실행 격리를 보장하지 않음을 문서화한다.
- hr-rag: FastAPI 기본 구조, health endpoint, embedding/vector/search 패키지. 실제 벡터 DB 및 모델 선택 보류. 향후 벡터 검색은 ID+score 반환, Java가 RDB 원문 조회 및 권한 검증, 가드레일 후 전달.

## 후속 설계 (이번에 실제 구현하지 않음)
실제 Codex/Claude Code 계정·세션/격리, MCP Git/DB/SSH/로그 도구, ITSM API, Jenkins 배포, 자동 문의 분석/해결, 작업 계획(대상 SOURCE_CODE/DB_ROUTINE/DB_SCHEMA/DATA/LOG/CONFIG/TEST_DATA 및 행위 INSPECT/CREATE/MODIFY/DELETE/EXECUTE), DEV/PROD 비교, 테스트 데이터 생성, 승인/롤백, RAG 참조 대화방 자동 선택 및 수동 추가/제외, 벡터 DB 선정, 운영 파일 서버 프로토콜. 임의로 외부 API 계약이나 실제 운영 정보를 만들지 않는다.

## 완료 조건
각 우선순위 완료 시 Gradle 빌드/테스트, frontend 빌드, 가능한 로컬 DB 검증을 실행한다. 미실행은 명시한다. 권한 우회, 중복 배정, 프로젝트 불일치, 파일 경로 순회, 비밀번호 노출, BIGINT JSON 정밀도 테스트를 포함한다. README 실행법과 docs/PROGRESS.md(완료/미완료/결정/검증/다음 단계)를 최신 상태로 유지한다. 초기화 시간이 부족해도 작업 단위를 깨진 상태로 방치하지 않는다.
