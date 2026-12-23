# 진행 상태

## AI 메시지 실행 시간

- AI 답변의 작성자와 시간 아래에 실행 시작·종료 시각과 초 단위 소요 시간을 표시한다. 답변이 없는 실패는 요청 메시지에서 실행 시간을 확인할 수 있다.
- 시작·종료 시각과 초 단위 소요 시간을 `AGENT_SESSION_MESSAGE`에서 조회한다. `AGENT_EXECUTION`에도 초 단위 생성 컬럼을 둔다.

## JPA 공통 감사

- `BaseEntity`의 등록·수정 감사값을 Spring Data JPA Auditing으로 관리한다. 인증 정보가 없으면 수정자와 등록자에 `system`을 사용한다.
- 프로젝트 지침의 연결만 바뀌는 경우에도 공통 감사 처리를 적용하고, 회사 공통 지침의 네이티브 INSERT에는 등록·수정 감사값을 함께 저장한다.

## 문의 분석 완료 알림

- 실제 문의 상세 주소를 `/inquiries/detail/{inquiryId}`로 통일했다. 목록과 대시보드에서 진입하면 출발한 목록 범위를 이동 상태로 보관하고, 기존 상세 링크는 공통 주소로 이동한다.

- 최초 분석과 같은 차수 재분석의 저장이 커밋되면 현재 문의 담당자에게 분석 결과 링크를 SSE로 보낸다.
- 해당 문의 상세를 열고 있으면 공통 확인창을 표시하고 분석 결과와 작업 차수 상태만 갱신한다. 문의 상세 외 모든 화면에서는 우하단 토스트로 완료된 차수의 분석 결과 탭을 연다.
- 프런트 빌드와 백엔드 담당자 이벤트 테스트가 통과했다. 실제 분석 완료부터 브라우저 수신까지의 흐름은 미확인이다.

## 같은 차수 재분석

- 동일 차수의 최신 DB 보고서와 기존 Codex 세션을 기준으로 변경 항목 JSON을 받는다.
- 변경 내용을 합친 전체 보고서를 새 분석 메시지로 저장한다. 예상 작업 변경이 없으면 기존 작업 ID와 선택 상태를 유지한다.
- 재분석 프롬프트는 `agent/prompt/inquiry-reanalysis.md`에서 관리한다. 보고서 병합 및 최초 분석 이력 저장 테스트가 통과했다. 실제 Codex 호출은 확인하지 않았다.

## 실제 AI 작업 세션과 다음 차수

- 실제 문의 상세 팝업에서 고정 세션 조회, 최신·이전 메시지 커서 조회, 메시지와 첨부 등록, 요청자 SSE 후 답변 단건 추가를 연결했다. 같은 세션의 실행 중에는 추가 질문 전송을 제한한다. 대화 첨부는 `AGENT_SESSION_MESSAGE_FILE`로 질문에 연결하고 공통 파일 조회를 재사용한다.
- 최신 작업 완료·실패 이후 작업 실행 탭에서 다음 차수를 생성하며 추가 질문 없이도 같은 세션의 대화로 재분석할 수 있다. 새 차수를 선택해 분석 결과 탭으로 이동한다.
- 백엔드 컴파일, 메시지 조회 순서·추가 질문 없는 재분석·파일 테스트, 프런트 빌드가 통과했다. 격리된 MariaDB에서 대화 첨부 테이블과 외래 키를 확인했다. 실제 Codex 호출 및 브라우저의 전체 흐름은 미확인이다.

- 프로토타입 AI 작업 세션에서 사용자 메시지는 오른쪽, AI 답변은 왼쪽에 정렬했다.
- AI 작업 세션 팝업에 고정 Agent, Mock 실행 계정 사용량과 초기화 시각을 표시한다. 대화는 이전 메시지를 위에 추가하고 첨부를 질문 안에 표시한다. 실행 중 전송을 막고 최종 답변만 추가한다. 문제 해결 실행은 문의 상세에서 시작한다.
- 문의 작업 세션의 컨텍스트를 기본으로 열고 입력창 위 구분선을 대화 영역 전체 너비에 적용했다.

## 공통 파일과 문의 첨부

- 신규 원본의 저장 키는 UUID에서 하이픈을 뺀 32자리 문자열을 사용한다.

- `hr-file`에 독립 업로드·다운로드 API를 추가했다. 원본은 지정 서버 디렉터리에 스트리밍하고 공통 메타데이터는 `FILE`에 저장한다. 업무 트랜잭션의 롤백 시 이번 요청의 원본을 정리한다.
- 문의 등록은 기존 JSON과 첨부를 포함한 multipart를 지원한다. 실제 프런트 등록 화면에서 파일 선택·제거, 문의 상세에서 첨부 목록·다운로드를 제공한다. AI 대화 첨부와 Codex에 원본 경로를 전달하는 부분은 후속 작업이다.
- 백엔드 컴파일, 파일 저장·롤백·접근 권한 테스트, 프런트 빌드가 통과했다. 격리된 MariaDB에서 공통 파일 스키마 초기화와 문의 첨부 외래 키를 확인했다. 로그인 후 실제 브라우저 업로드·다운로드는 미확인이다.

- AI Agent 설정 화면을 지원 Agent 조회와 로그인 사용자 기본 Agent 저장 API에 연결했다. 실행 구현이 등록된 Agent만 선택할 수 있고 선택값은 `USER_SETTING.AGENT_TYPE`에 저장한다. 백엔드 컴파일과 프런트 빌드 통과. 로그인 후 저장 동작은 미확인이다.

- Codex 분석 명령은 Windows에서만 `windows.sandbox="elevated"`를 전달한다. 실행 파일 확장자 처리도 같은 OS 판별을 사용한다. `:hr-ai:compileJava` 통과.

## 회사 지침 관리

- 공통 지침 단일 Markdown 편집·미리보기·저장 및 공통 프로젝트 지침 목록·상세·등록·수정·삭제를 실제 API에 연결했다. 프로젝트 선택은 고객사명·프로젝트명 서버 검색을 사용하며 여러 프로젝트를 선택할 수 있다. 변경 API는 관리자 권한이다.
- 기존 스키마의 단일 건 제약과 프로젝트 매핑을 사용한다. 문의 최초 분석은 활성 회사 공통 지침과 현재 문의 프로젝트 지침을 순서대로 프롬프트에 포함한다. 개인 지침과 지침 변경 이력 기록은 후속 작업이다.
- 백엔드 컴파일과 프런트 빌드가 통과했다. 격리된 MariaDB에서 스키마 초기화, 회사 공통 단일 건 갱신, 프로젝트 N:M 연결을 확인했다. 로그인 후 화면과 API 연동은 미확인이다.
- 최초 분석 지침 연결 변경은 백엔드 컴파일을 통과했다. 실제 Codex 분석은 실행하지 않았다.
- 공통 프로젝트 지침 목록의 행 클릭과 등록 버튼을 상세·등록 팝업으로 연결했다. 프런트 빌드 통과.

- AI 계정 목록의 표에 가로 스크롤을 적용하고 관리 버튼을 한 줄에 배치했다.

- AI 계정에 회사 공통·개인 사용 범위를 추가했다. 등록·수정 화면에서 사용 범위를 선택할 수 있고 조회 및 분석에는 회사 공통과 요청자의 개인 계정이 포함된다. 계정 인증 및 수정은 등록자가 관리한다.

- 프로젝트 설정 탭에서 환경별 DB·서버 입력칸을 한꺼번에 표시한다. `data.sql`의 기본 설정 코드 ID는 1000~1011로 지정하고 기존 코드와 ID를 보존한다.

- 요청 파라미터명과 Java 인자명이 같을 때 `@RequestParam`의 이름 지정을 생략했다. 이름이 다른 기존 API는 기존 요청 이름을 명시한다.

- 프로젝트 관리 팝업에 DB 및 서버 설정 탭을 추가했다. 프로젝트 설정 API를 재사용하며, DB 6개와 서버 4개 설정 코드는 `data.sql`에서 누락된 항목만 등록한다.

- 개별 작업 상태에 처리 조건 제외(`EXCLUDED_BY_CONDITION`)를 추가하고 문의 상세의 상태 표시 및 스키마 주석을 맞췄다.

- 분석 결과 탭의 차수 선택을 상단 드롭다운으로 통합했다. 선택한 차수의 분석 일시와 보고서 본문을 바로 표시한다.

- Codex 세션 재개 시 저장된 ID와 일치하는 rollout 파일이 있으면 해당 경로를 전달하며, 재개 응답의 세션 ID도 확인한다.

- 문의 상세의 분석 보고서에 Markdown 표·코드 렌더링을 적용했다. 프런트 빌드에 번들 의존성의 라이선스 고지를 포함한다.

- 문의 상세 상단의 AI 실행 상태 표시를 제거했다.

- 사용자·고객사를 제외한 PK를 MariaDB 자동 증가와 JPA IDENTITY로 전환했다. 기존 DB용 ALTER를 `migrations/identity-primary-keys.sql`에 두었다. 시작값 지정용 `@StartAtId` 시퀀스 어노테이션은 생성만 했다.

- 문의 작업 AI 세션에 문의 카테고리를 연결했다. 예전 업무별 Codex 홈에만 세션 파일이 있는 경우 해당 홈을 재사용한다.

- 문의 작업 차수가 `INQUIRY_PROCESSOR.AGENT_SESSION_ID`로 세션을 참조한다. 기존 DB는 `migrations/inquiry-processor-agent-session.sql`로 연결을 옮긴 뒤 기존 세션의 문의 ID를 제거한다.

- 수동 문의 등록의 카테고리 입력과 등록 API의 카테고리 필드를 제거했다. 카테고리는 등록 후 최초 분석에서 분류한다.

- 사용자 등록의 초기 비밀번호 최소 12자 제한을 제거하고, 기존 확인 입력을 초기 비밀번호 바로 아래에 배치했다.

- 분석 중 받은 Codex 한도 변경 알림으로 실제 실행 계정의 사용률과 초기화 시각을 갱신한다. 알림이 없으면 기존 계정 사용량을 유지한다.

- 카테고리·문의 분석의 답변 메시지에도 입력, 캐시 입력, 출력 토큰 수를 저장한다. 기존 메시지의 사용량은 NULL로 남는다.

- 문의 분석은 업무 예외 메시지를 실패 사유로 저장한다. 분석 응답 검증에는 `AnalysisException`을 사용하고 예상하지 못한 오류에는 공통 사유를 기록한다.

- 수동 문의 등록 시 프로젝트 접근을 확인한 로그인 사용자를 담당자로 지정한다. 등록 화면은 담당자를 읽기 전용으로 표시한다.

- 최초 분석 차수는 준비 단계 전에 별도 저장하고, 실패하면 `INQUIRY_PROCESSOR.ANALYSIS_FAILURE_REASON`을 갱신한다. AI 실행 기록의 요청 접수(`REQUESTED`)와 실제 호출 시작(`RUNNING`)을 구분한다.

- 문의 상세의 기존 분석 조회 API에 선택 차수의 저장 보고서, 요약, 작업 유형, AI 실행 상태를 연결했다. 작업 실행의 조건 저장 API는 선택한 작업 ID도 처리한다. 기존 보고서는 저장된 원문을 그대로 표시하고 새 보고서는 8개 항목을 사용한다.

## 2026-12-16 문의 최초 AI 분석 연결

- `InitialAnalysisExecutorImpl.analyzeInquiry`의 `//!!!` 흐름을 프로젝트 공통 카테고리 세션 조회·생성, 카테고리 판정, 문의 작업 세션 조회·생성, 최초 분석, 보고서·예상 작업 저장으로 연결했다.
- `AGENT_SESSION`, `AGENT_EXECUTION`, `AGENT_SESSION_MESSAGE` Entity 및 Repository를 추가했다. 외부 Codex 호출 앞뒤의 저장은 별도 트랜잭션으로 수행하고, 오류 시 실행과 문의 차수를 실패로 남긴다. 최초 분석의 예상 작업은 모두 선택 상태로 생성한다.
- 이미 분석 중이거나 완료된 문의의 중복 등록 이벤트는 최초 분석을 다시 시작하지 않는다. 기존 DB의 `AGENT_SESSION`에도 `AGENT_TYPE`이 추가되도록 실행 스키마에 조건부 컬럼 추가 구문을 두었다.
- 카테고리 분석 프롬프트·JSON Schema 및 Codex 호출을 추가했다. 인증 토큰은 DB 암호문을 호출 직전에 복호화하며 로그·응답으로 보내지 않는다.
- 현재 `AGENT_SESSION`에는 카테고리 FK가 없어 분류용 세션은 프로젝트·Agent 유형, 문의 작업 세션은 문의·Agent 유형으로 찾는다. 카테고리 자체가 공유하는 작업 세션이 필요하면 세션 소유 키를 스키마에서 별도로 정해야 한다.
- `:hr-automation:bootJar --offline --no-daemon --console=plain` 빌드 통과. 실제 Codex 호출 및 DB 연결 검증은 수행하지 않았다.

## 2026-12-16 공유 Repository 통합

- Spring 기동 시 `hr-ai`와 `hr-inquiry`의 `InquiryRepository` 빈 이름이 충돌했다. 모든 업무 모듈의 Repository를 `hr-core/data/repository`로 이동하고, `InquiryRepository`, `InquiryCategoryRepository`, `UserSettingRepository` 중복은 각각 단일 인터페이스로 통합했다.
- 기존 Inquiry·Category QueryDSL 검색과 UserSetting 조회 메서드를 보존했다. core가 업무 모듈에 의존하지 않도록 QueryDSL 투영 DTO 두 개도 core로 옮겼다. AI 최초 분석 실행기의 Repository 참조를 통합 경로로 변경했다.
- `:hr-automation:bootJar --offline --no-daemon --console=plain` 빌드 통과. Repository 인터페이스 이름 중복과 core의 업무 모듈 import는 정적 검사에서 발견되지 않았다.
- 실제 Spring 기동과 DB 연결 검증은 아직 수행하지 않았다.

## 2026-12-15 MariaDB JSON 컬럼 검증

- `INQUIRY_PROCESSOR.CONDITIONS`는 MariaDB에서 `JSON` 별칭이 실제 `LONGTEXT`로 보고되어 Hibernate 스키마 검증이 실패했다. Entity의 컬럼 정의를 `LONGTEXT`로 맞추고 `@JdbcTypeCode(SqlTypes.JSON)`은 유지해 `List<String>` JSON 변환을 보존했다. SQL의 `JSON` 선언과 유효성 검사는 유지했다.
- `InquiryProcessor.useYn`이 `Boolean`으로 변경된 현재 코드에 맞춰 `ProcessorService`의 접근자를 `getUseYn()`으로 수정했다. `:hr-automation:bootJar --offline` 통과. 실제 DB 기동 검증은 수행하지 않았다.

## 2026-12-14 Boot 개발 실행용 Docker Compose

- `hr-automation`에 개발 전용 Spring Boot Docker Compose 의존성을 추가했다. `bootRun`은 프로젝트 루트에서 실행하고 `compose.boot.yml`의 MariaDB 한 서비스만 시작한다. 프런트·백엔드 컨테이너는 Boot 실행에 포함하지 않는다.
- 기존 `compose.yml`의 MariaDB 설정을 재사용하고 개발용 DB 포트만 공개했다. 로컬 `.env`에 임의 생성한 DB/JWT 비밀값을 보관하며 Git에서 제외된다. 애플리케이션은 이 파일을 선택적으로 읽는다.
- `:hr-automation:bootJar` 빌드와 개발 실행 클래스패스의 Compose 의존성, `docker compose -f compose.boot.yml config`에서 MariaDB 한 서비스만 표시되는 것을 확인했다. 실제 컨테이너 기동과 앱 연결은 수행하지 않았다.

## 2026-12-14 실제 API 프런트 및 기동 SQL

- `/prototype`과 분리한 실제 문의 대시보드·목록·등록·상세 화면을 Axios, TanStack Query, Zustand로 연결했다. AI 관리 항목은 비활성 메뉴만 두었다.
- 실행용 `sql/data.sql`에 관리자 존재 여부를 확인하는 초기 팀 데이터를 추가하고, 애플리케이션과 Compose에서 `schema.sql` 다음에 적용하도록 설정했다. 관리자 계정은 환경변수로 초기화를 켠 경우 기존 `ADMIN` 권한이 없을 때만 BCrypt 해시로 생성한다.
- 프런트 개발 서버용 WebConfig CORS를 추가했다. 프런트 빌드, 백엔드 bootJar, Compose 설정 검사가 통과했다. DB 연결·화면 동작 테스트와 실제 컨테이너 기동은 수행하지 않았다.
- Gradle 9.3.0의 Windows 작업자 클래스패스 파일 인코딩 문제로 전체 `build`의 `GradleWorkerMain` 로드가 실패했다. Wrapper를 수정 버전인 9.7.1로 올리고 기존 한글 사용자 홈 설정 그대로 전체 `./gradlew.bat build`를 실행해 테스트 포함 성공했다. IntelliJ 사용자 설정 변경은 필요하지 않다.
- QueryDSL Q 타입의 실제 생성 위치를 확인했다. `:hr-core:compileJava --rerun-tasks --offline` 통과 뒤 `hr-core/build/generated/sources/annotationProcessor/java/main` 아래에 `QInquiry`, `QUser`, `QProject` 등 16개 Q Java 파일이 있다. 원본 소스 디렉터리에는 생성하지 않는다.

## 2026-12-14 분석 버전 연결과 다음 작업 차수

- 합의된 문의·Processor 상태 분리, 최초 분석 자동 요청, 다음 차수 재분석, 고정 처리 조건 기본값, API URL 규칙, QueryDSL `Page<XxxResponse>` 투영과 `long` 건수 조회 규칙을 `AGENTS.md`에 기록했다. `Projections.bean`은 필드명이 같으면 `.as(...)`를 생략한다. 이번 작업은 지침 문서 수정이며 백엔드 API는 생성하지 않았다.
- AI 관리의 Global 처리 조건 기본값 편집 메뉴와 저장 기능을 제거했다. 처리 조건 기본값은 고정된 전체 선택 값으로 사용하며, 브라우저에 남은 과거 Global 변경값은 로드 시 무시한다. Processor별 선택값 저장 설계는 유지한다.
- 문의 상태를 `RECEIVED`, `IN_PROGRESS`, `REJECTED`, `COMPLETED`로 제한하고 작업 차수 상태를 별도로 정리했다. 문서용·실행용 `schema.sql`의 문의·Processor·개별 작업 상태 컬럼 COMMENT에 코드와 한글 뜻을 적었다. 프로토타입에서는 접수·반려·답변 완료를 명시적 동작으로 처리하고, AI 분석·작업 결과가 문의 상태를 자동으로 바꾸지 않게 했다. 기존 브라우저 Mock의 구 상태값은 읽을 때 변환한다.
- 문의 상세 API 연결안에서 제공받은 문의 SQL 전체와 Processor·작업·이력의 소유 모듈을 `hr-inquiry`로 명시했다. AI 세션·실행 기록만 `hr-ai` 후속 설계 대상으로 구분했다. API 자체는 아직 구현하지 않았다.
- 문의 작업이 실패 또는 완료되면 답변 완료 전까지 `다음 차수 생성` 팝업에서 추가 질문을 필수로 받아 Mock 재분석 보고서를 새 버전으로 만들고 분석 결과 탭으로 이동한다. 새 작업은 그 보고서를 참조하며, 이전 실행·결과는 유지한다. 답변 완료 상태에서는 새 작업을 막는다.
- 작업 실행 탭은 차수별로 보여주고, 처리 결과 탭은 전체 차수를 최신순으로 펼쳐 본다. 분석 결과 탭에도 각 차수가 사용한 분석 버전을 표시하며 작업 실행 탭에서 해당 보고서로 이동할 수 있다.
- 문의 #1002는 답변 전 작업 실패, #1003은 답변 전 작업 완료 Mock이다. 두 문의 모두 추가 질문을 입력해 다음 차수를 만들 수 있다. 작업 완료는 문의 완료나 해결 상태로 자동 변경하지 않고 처리 중 상태를 유지한다. 이전 #1003 Mock 저장값은 예시 데이터에 해당할 때만 자동 보정한다.
- 문의 API 연결안에 새 Processor 생성, 필수 추가 질문, 차수별 조회·분석 버전 관계를 기록했다. 백엔드 API는 구현하지 않았다. 프런트 `npm run build` 통과. 브라우저 동작 검증은 사용자가 수행한다.

## 2026-12-14 카테고리 수정 팝업 및 문의 요약 복구

- AI 관리 > 카테고리 관리의 `window.prompt` 수정을 Mock 전용 팝업으로 바꿨다. 코드·이름·상위 카테고리·설명·표시 순서·사용 여부를 편집하며 코드 중복과 순환 상위 관계를 막는다. 저장값은 프로토타입 로컬 저장소에만 반영한다.
- 문의 상세의 작업 실행 탭에서 숨겨졌던 상단 고객사/프로젝트·담당자·상태·접수 정보 요약 영역을 다시 표시한다.
- 프런트 `npm run build` 통과. 실제 API·DB 변경 및 브라우저 조작 테스트는 수행하지 않았다.

## 2026-12-14 AI 작업 세션 팝업 및 문의 API 연결안

- 프로토타입의 문의 목록·상세, AI 작업 세션 목록·실행 현황에서 AI 세션을 브라우저 새 창 대신 화면 안 팝업으로 열도록 변경했다. 팝업의 대화방 전환·닫기·문의 이동과 기존 Mock 분석·실행 흐름을 유지했다.
- 화면별 문의 API 후보와 기존 고객사·프로젝트·사용자 API 재사용, AI·파일 후속 범위를 `docs/INQUIRY_API_PLAN.md`에 정리했다. 대시보드는 단일 집계 API `GET /api/v1/inquiries/dashboard`로 조회하도록 수정했다. `hr-inquiry` API는 아직 구현하지 않았다.
- 문의 목록의 총건수는 별도 상태 건수 API가 아니라 페이징 응답의 `totalElements`로 제공하도록 바로잡았다. 문의·이력·카테고리 관리 목록은 하나의 QueryDSL `search` 메서드에서 데이터·건수 두 쿼리를 실행하고 `PageImpl`로 반환하도록 명시했다.
- 문의 상세의 6개 탭과 AI 작업 세션 팝업에 필요한 API 경로 가안을 화면별로 추가했다. AI 분석·실행·메시지·SSE는 경로 목록만 제안했으며 구현과 계약 확정은 `hr-ai` 설계로 미뤘다.
- 작업 실행 탭의 중복 처리 결과 요약 카드를 제거했다. 이 탭은 진행률·작업별 상태·수행 시간·실패 원인과 결과 탭 이동만 표시하고, 상세 결과는 처리 결과 탭에 둔다.
- 프런트 `npm run build` 통과. 브라우저 동작 테스트는 수행하지 않았다.

## 2026-12-14 문의 프로토타입 작업 실행 화면 개선

- 문의 상세의 기존 6개 탭과 디자인을 유지하면서 작업 실행의 단계별 상태를 보완했다. 분석 전 화면은 유지하고, 분석 완료 이후에는 제공된 화면 레퍼런스를 참고해 작업 설정·작업 표와 분석/실행 요약을 2열 카드로 배치했다. 실행 중에는 처리 조건·추가 지시·작업 선택을 잠근다.
- 선택 작업의 Mock 진행 상태·수행 시간·진행률, 실패 원인과 재실행 시 이전 기록을 표시한다. 실패 흐름은 실행 확인 창에서 선택해 시연할 수 있으며 실제 AI·터미널·DB 작업은 실행하지 않는다.
- 재분석해도 이전 실행 기록을 보존한다. 프런트 `npm run build` 통과. 브라우저 조작 테스트와 실제 API 연결은 수행하지 않았다.

## 2026-12-14 문의 v5 스키마 반영

- `hr-inquiry-v5.sql`의 문의 관련 10개 테이블을 실행용 `schema.sql`과 `docs/schema.sql`에 동일하게 추가했다. AI 대화·분석 이력 테이블은 추후 `hr-ai` 설계에서 정의하며, 작업 선택 기본값 `SELECTED_YN DEFAULT FALSE`는 유지했다.
- 아직 `FILE` 테이블이 없으므로 두 첨부파일 테이블의 `FILE_ID` 외래 키는 추가하지 않았다. 파일 스키마가 정해지면 외래 키를 추가해야 한다.
- 스키마 파일 일치와 `git diff --check`를 확인했다. DB 실행과 기존 볼륨 마이그레이션은 수행하지 않았다.

## 2026-12-11 사용자·고객사 PK의 TSID 적용

- `USER.ID`와 `CUSTOMER.ID`의 PK 필드에 Hibernate용 `@Tsid`를 적용했다. 공통 `BaseEntity`는 감사 정보만 관리하고, 다른 Entity는 각 클래스의 `id` 필드에서 기존 `IdGenerator`를 사용한다. `LOGIN_ID`, FK 컬럼 타입, 기존 행의 ID는 변경하지 않았다.
- 실행용 `schema.sql`과 설계용 `docs/schema.sql`의 두 PK COMMENT, 응답 DTO의 `@Schema` 설명을 갱신했다.
- Java 21 `:hr-automation:bootJar -x test` 통과. 사용자 요청에 따라 테스트 실행·서비스 기동·DB 마이그레이션은 하지 않았다.

## 2026-12-11 백엔드 주석 기준 통일

- `hr-auth`의 `UserService`, `UserSettingService`, `AuthService`, `UserDirectory`, 팀·그룹 Service와 `hr-customer` 관리 Service의 조회·검증·상태 변경·저장 단계에 짧은 업무 이유 주석을 보완했다.
- 사용자 기능만 주석이 빠지지 않도록 모든 백엔드 모듈에 같은 기준을 적용한다는 규칙을 `AGENTS.md`에 명시했다. 실행 동작은 변경하지 않았다.
- Java 21 `:hr-automation:bootJar -x test --offline` 통과. 사용자 요청에 따라 테스트 실행과 서비스 기동은 하지 않았다.

## 2026-12-11 API 응답·예외·권한 및 DTO 문서화

- Request/Response DTO 36개의 클래스·필드에 `@Schema` 설명을 추가했다. 비밀번호 필드는 Swagger에서 쓰기 전용으로 표시한다.
- PaymentModule의 공통 응답 구조(`status`, `code`, `message`, `data`)와 업무 예외 패턴을 참고하여 조회·로그인 응답과 오류 응답을 통일했다. 등록·수정·사용 여부 변경 Service는 반환값이 필요 없어 `void`로 변경했다. 프런트 실제 API 호출부는 공통 응답의 `data`를 해제하며 변경 후 목록이나 설정을 다시 조회한다.
- 역할은 `USER`, `ADMIN`만 사용하며 `@Secured`를 Controller API 메서드에 배치했다. Service의 역할 어노테이션은 제거했다. 동적 QueryDSL 검색 조건은 각 RepositoryImpl의 private 메서드로 분리하고 `jpaQueryFactory` 및 Q 타입 필드 명칭을 통일했다.
- Java 21 백엔드 `:hr-automation:bootJar :hr-auth:compileTestJava -x test --offline`, 프런트 `npm run build` 통과. 테스트 실행·서비스 기동·DB/API 확인은 사용자 요청에 따라 수행하지 않았다.

## 2026-12-11 관리 기능 Service·API 구현

- 제공된 TEAM·TEAM_GROUP·USER·CUSTOMER·CUSTOMER_MANAGER·PROJECT 설계와 SETTING_CODE·PROJECT_SETTING 설계를 실행용 `schema.sql` 및 `docs/schema.sql`에 반영했다. 기존 개인 설정 기능을 위해 USER_SETTING을 유지했다. 기존 DB 볼륨 및 운영 DB는 변경하지 않았다.
- `hr-core`의 Entity를 `entity.user`, `entity.customer`, `entity.project`로 나누고 테이블·컬럼 명칭과 한글 COMMENT를 맞췄다. `hr-auth`와 `hr-customer`에 각 기능의 Controller·Service·DTO·Repository·QueryDSL 검색을 구성했다. 프로젝트 담당자 검증은 `hr-core` 계약을 통해 모듈 간에 연결했다.
- 관리 API는 `/api/v1`을 사용한다. 고객사 담당자는 등록 시 `externalPid`를 받는다. 프로젝트의 Git·ITSM 연결 정보는 프로젝트 설정 항목·설정값으로 관리할 수 있게 했으며 실제 외부 호출은 구현하지 않았다. 암호화 대상 설정값은 환경변수 키를 사용해 암호화하여 저장하고 응답에서 가린다.
- 시스템 관리의 연동 관리 프로토타입 메뉴는 보류하고, 프로젝트 상세에 Git·ITSM 설정을 배치했다. 프런트 실제 사용자 관리 폼은 변경된 사용자 API에 맞췄다.
- 백엔드 `:hr-automation:bootJar :hr-auth:compileTestJava -x test --offline`과 프런트 `npm run build` 통과. 테스트 실행·DB 연결·API 기동·화면 클릭은 사용자 요청에 따라 수행하지 않았다. 기존 DB에는 별도 마이그레이션이 필요하다.

## 2026-12-11 사용자·인증 모듈 명칭 변경

- `hr-member`를 `hr-auth`로 변경하고 Java 루트 패키지를 `com.hr.auth`로 변경했다. `MemberDirectory`는 `UserDirectory`, 공통 Entity 패키지 `entity.member`는 `entity.user`로 변경했다.
- Gradle 모듈 참조와 Dockerfile 경로를 변경하고, 기존 로그인·사용자·개인 설정 API와 프런트 API 기본 경로를 `/api/v1`로 통일했다. 보안 경로도 새 URL에 맞췄다.
- 당시 백엔드 `:hr-automation:bootJar -x test --offline`과 프런트 `npm run build`를 확인했다. 이후 관리 기능 Service·API 구현 상태는 위의 최신 항목을 따른다.

## 2026-12-11 프런트 프로토타입 복원 및 v0.3 방향 반영

- 삭제 범위를 실제 API에 연결한 비사용자 업무 프런트로 바로잡고, `/prototype`의 Mock API·화면·사이드바를 Git 기록에서 복원했다. Git 인덱스 쓰기 권한이 없어 저장된 파일 내용을 읽어 작업 트리에 직접 복원했다.
- 문의 상세 6개 탭, 최초·재분석 공통 보고서, 1001~1003 예시, 최신 예상 작업 선택과 처리 조건, 처리 결과·이력, AI 작업 세션의 Mock 분석·재분석·해결·직접 지시 흐름을 구성했다.
- AI 관리의 지침 4종, 작업 유형별 프롬프트, 카테고리, Global 처리 조건과 실행 대기열 예시를 추가했다. 브라우저 저장값을 복원 시 새 항목으로 보완한다.
- 프런트 `npm run build` 통과. 사용자 요청에 따라 테스트·실제 실행은 수행하지 않는다. 외부 연동 및 백엔드 업무 기능은 구현하지 않았다.

## 2026-12-11 백엔드 사용자 기능 외 구현 제거

- 사용자 지시에 따라 `user`를 제외한 프런트·백엔드 업무 구현 파일을 제거했다. 모듈 및 패키지 디렉터리는 로컬에 남겨 두고 `.gitkeep`은 삭제했다.
- `SecurityConfig`, JWT 인증, 사용자 request/response DTO, 공통 Entity·유틸·예외, 사용자 설정을 보존했다. 사용자 소속 팀 참조에 필요한 Team Entity/Repository와 `team` 테이블을 보존하고 팀 CRUD는 제거했다.
- 실제 API에 연결된 프런트 업무 화면은 로그인·사용자 관리를 제외하고 제거했다. 프런트 전용 `/prototype`은 유지한다.
- 신규 DB용 `schema.sql`에는 `team`, `user`, `user_setting`만 남겼다. 기존 DB 볼륨이나 실제 DB는 변경하지 않았다.
- 프런트 `npm run build`, 백엔드 `:hr-automation:bootJar -x test --offline` 통과. 사용자 요청에 따라 테스트 및 기동은 수행하지 않았다.
- 다음 작업: 확정된 테이블 설계에 맞춰 DB부터 기능별로 재설계한다.

이전 설계 참고 문서와 작업 기록은 `docs/`에 보관한다. 이전 기록의 구현 완료 설명은 현재 소스 상태를 나타내지 않는다.

## 2026-12-14 문의 기본 API 및 Swagger 응답 문서화

- 2026-12-15: Swagger 조회 조건이 `arg1` 등으로 보이던 문제를 위해 Java `-parameters` 옵션과 Controller의 명시적 `@RequestParam(name = ...)`을 적용했다. Auth·Customer의 목록 경로에서 상위 리소스 ID는 쿼리로, 등록·수정·사용 변경 ID는 요청 DTO로 옮겼다. Processor의 분석·실행·결과 조회도 `processorId` 쿼리 파라미터로 바꾸고 실제 프런트 API 호출을 수정했다. 프런트 `npm run build` 통과. 백엔드 첫 빌드에서 남은 고객사 사용 변경의 구 `id` 참조를 수정했으나 재빌드는 자동 승인 시스템 사용량 제한으로 거절되어 완료하지 못했다.

- 2026-12-15: 기존 MariaDB에서 `INQUIRY_HISTORY.COMPLETED_AT` 누락으로 Hibernate 검증이 실패하는 사례를 확인했다. Entity와 두 신규 생성용 `schema.sql`에는 이미 컬럼이 있어, 기존 테이블용 `ADD COLUMN IF NOT EXISTS` 마이그레이션을 별도 파일로 작성했다. 로컬 Compose 컨테이너는 현재 실행 중이지 않아 SQL 적용과 재기동 검증은 수행하지 않았다.

- 2026-12-15: 사용자 요청에 따라 `InitialAnalysisExecutor` 인터페이스를 `hr-ai`에서 `hr-core/global/contract`로 옮기고 AI 이벤트 리스너의 import를 변경했다. 구현 Bean은 여전히 없어 최초 분석은 실행되지 않는다.
- 2026-12-15: 최초 분석 이벤트 리스너를 `@Async("aiInquiryRegisteredListenerExecutor")`로 전환하고 실행 모듈에 해당 리스너 클래스 전용 스레드 풀을 등록했다. `InitialAnalysisDispatchService`가 새 트랜잭션에서 실행 계약을 호출하며 실패는 이 트랜잭션에서 롤백되고 등록 성공은 유지된다. AI 실행 구현 Bean이 없어 실제 분석은 아직 시작되지 않는다.
- 2026-12-15: 실행기 설정 클래스는 기능별 `InquiryExecutorConfig`와 `InquiryExecutorProperties`로 정리했다. Bean은 `aiInquiryRegisteredListenerExecutor`로 지정해 리스너 단위 충돌을 피한다. `:hr-automation:bootJar --offline --no-daemon` 통과.

- 2026-12-15: 공통 Lombok·테스트와 Web·Security·QueryDSL·Swagger 어노테이션 의존성을 루트 `build.gradle`로 모았다. QueryDSL은 CVE-2024-49203 수정이 반영된 OpenFeign 5.6.1(`jpa`·`apt` 모두 Jakarta classifier)로 변경하고, springdoc은 2.10.1로 올렸다. Swagger UI 실행 의존성은 `hr-automation`에만 둔다. 기존 `hr-core/generated` Q 타입 출력 경로는 유지했다. `:hr-automation:bootJar --no-daemon` 통과, 의존성 그래프에서 구 QueryDSL 좌표가 없고 `swagger-ui:5.35.1`이 사용됨을 확인했다. 기동·테스트·DB 연결은 수행하지 않았다.

- 2026-12-15: `InquiryHistoryMapper`에서 매개변수와 대상 필드명이 같은 `inquiryProcessorId`, `historyType`, `description`의 중복 `@Mapping`을 제거했다. 생성된 MapStruct 코드에서 세 값이 그대로 매핑됨을 확인했고 `:hr-inquiry:compileJava :hr-automation:bootJar --offline`을 통과했다.
- 2026-12-15: 백엔드 공개·private 메서드 Javadoc을 여러 줄 형식의 짧은 작업명으로 정리하고 빠진 메서드에도 추가했다. 문의·카테고리 등 Entity 생성은 Builder를 사용한다. `InquiryHistory`의 컬럼별 복사는 MapStruct 1.6.3 인터페이스로 옮겼고, 생성 코드에서 문의의 13개 업무 컬럼과 ID가 이력에 매핑되며 이력 ID·감사값은 제외되는 것을 확인했다. `:hr-automation:bootJar --offline` 통과. DB 기동·테스트는 수행하지 않았다.
- 2026-12-15: `Optional.orElseThrow`의 무인자 예외 생성 람다 34곳을 `DataNotFoundException::new` 또는 `UnauthorizedException::new`로 변경하고 `AGENTS.md`에 생성자 메서드 참조 규칙을 추가했다.
- 2026-12-15: 두 이력 테이블의 컬럼 COMMENT와 `InquiryHistory`의 `@Comment`에서 반복되는 `이력 발생 시` 문구를 제거했다. 컬럼 의미와 상태값 설명은 유지했다.
- 2026-12-15: 이력의 컬럼 대칭 원칙에 맞춰 `INQUIRY_HISTORY`에 `INQUIRY`의 업무 컬럼(프로젝트·담당자·카테고리·제목·내용·상태·답변·완료 시각·사용 여부 등)을 추가했다. `InquiryHistory`는 변경 후 `Inquiry`에서 이 값들을 복사하며 등록·수정·상태 변경·답변 완료 시 기존과 같은 트랜잭션에 저장한다. `DESCRIPTION`은 사건 설명 또는 사유로만 사용한다. `CREATED_BY`·`CREATED_AT`은 이력 기록자·기록 시각이다. `:hr-automation:bootJar --offline` 통과. 기존 DB에는 별도 마이그레이션이 필요하다.
- 2026-12-15: 작업 이력은 기록 시점의 원본 업무 필드값을 그대로 보존하는 스냅샷으로 정리했다. `INQUIRY_PROCESSOR_TASK_HISTORY`에 빠져 있던 `INQUIRY_PROCESSOR_ID`, `USE_YN`을 두 스키마에 추가했다. 이력의 `CREATED_BY`·`CREATED_AT`은 원본 생성 감사값이 아니라 이력 기록자·기록 시각이다.
- 2026-12-15: `INQUIRY_PROCESSOR_TASK_HISTORY`에 이력 발생 시점의 `CONTENT`, `SELECTED_YN`, `SORT_ORDER`, `STARTED_AT`, `COMPLETED_AT` 스냅샷 컬럼을 실행용·문서용 스키마에 추가하고 `DESCRIPTION`을 변경 사유·실패 설명으로 명확히 했다. 이력 Entity 및 저장 동작은 아직 미구현이며 기존 DB에는 별도 마이그레이션이 필요하다.
- 2026-12-15: 앞서 정한 용량 기준에 따라 `INQUIRY_PROCESSOR.REPORT_CONTENT`·`RESULT_CONTENT`를 `MEDIUMTEXT`, `CONTENT`를 `TEXT`로 두 `schema.sql`과 Entity에 반영했다. `SUMMARY`·`CAUSE`는 `TEXT`, `CONDITIONS`는 MariaDB `JSON` 선언 및 Hibernate JSON 매핑을 유지했다. `:hr-automation:bootJar --offline` 통과. 기존 DB는 별도 마이그레이션이 필요하다.
- 2026-12-15: `INQUIRY_PROCESSOR.CONDITIONS`의 Entity·두 `schema.sql` COMMENT에 JSON 코드 배열 예시를 추가했다. 작업 차수는 사용 여부로 숨기지 않으므로 해당 테이블의 `USE_YN`과 Repository 조회 조건을 제거했다. `:hr-automation:bootJar --offline` 통과. 기존 DB에는 별도 컬럼 제거 마이그레이션이 필요하다.
- 2026-12-15: Entity의 `boolean`·`int` 필드와 관련 생성자·변경 메서드 인자를 `Boolean`·`Integer`로 변경하고 호출부의 Lombok Getter 이름을 맞췄다. `:hr-automation:bootJar --offline` 통과. 테스트와 DB 기동은 수행하지 않았다.

- `hr-core`에 문의·카테고리·이력·작업 차수·작업 항목 Entity와 상태·조회 범위·처리 조건 Enum을 추가했다. `hr-inquiry`에는 문의·카테고리·Processor의 Repository, Service, Controller, DTO를 추가했다.
- 문의·카테고리 목록은 QueryDSL의 한 `search` 메서드에서 DTO 투영 목록 쿼리와 총 건수 쿼리를 수행한다. 문의 상태 변경과 이력 저장, 답변 완료와 이력 저장은 각각 같은 트랜잭션이다. `ALL` 목록 조회는 관리자 제한이 없고 조회 범위는 `InquiryScope` Enum이다.
- 요청·응답 DTO에 `@Schema`를 작성하고, 데이터 반환 API의 `@ApiResponse`에 `@Content`와 응답 DTO 클래스를 명시했다. 이 규칙을 기존 인증·고객·프로젝트 Controller 조회 API에도 적용했다. Windows 기본 인코딩과 무관하게 Java 소스를 UTF-8로 컴파일하도록 설정했다.
- Repository 전반을 확인해 업무 예외·검증이 없음을 확인했다. 사용자 팀·그룹·담당 배정의 공통 검증을 `UserAssignmentService`에, 고객사 담당자 소속 검증을 `CustomerManagerService`에 모았다. Project·Inquiry Service는 이 도메인 Service를 호출하며 QueryDSL은 조회 조건 구성만 담당한다.
- `:hr-automation:bootJar --offline`과 프런트 `npm run build` 통과. 사용자 요청에 따라 테스트, DB 연결, 실제 기동은 수행하지 않았다.
- 문의 등록은 `RECEIVED` 및 등록 이력을 저장하고 커밋 뒤 `InquiryRegisteredEvent`를 발행한다. `hr-ai` 리스너가 이를 받지만 실제 AI 실행기 Bean은 아직 없어 분석은 시작되지 않는다. 재분석, 문제 해결 실행, AI 대화, 작업 결과 생성, 첨부파일도 미구현이다. AI 모델·호출 계약 확정 후 연결해야 하며 기존 DB 볼륨에는 신규 스키마가 자동 적용되지 않는다.
- 실행 API의 모듈 책임을 정리했다. 최초 분석·재분석·문제 해결 실행 요청은 후속 `hr-ai` API가 소유하고, `hr-inquiry`는 문의·Processor 데이터 조회·저장을 소유한다. 두 모듈 사이의 실행 결과 반영 계약은 AI 모델 설계 시 정한다.
- 수동 문의 등록의 `externalCommunityId`를 기존 `INQUIRY.EXTERNAL_COMMUNITY_ID`에 저장하고 상세 응답과 프로토타입 등록·상세 화면에 반영했다.
- 문의 대시보드는 한 API에서 상태별 건수와 내·그룹 처리 중 문의, 최근 문의 미리보기를 반환한다. 새로 생성된 `DuplicatedException.java`가 동일한 `BusinessException` 클래스를 다시 선언해 빌드가 실패한 문제를 파일 이름에 맞는 충돌 예외 클래스로 고쳤다. 수정 후 전체 JAR 빌드 통과.
- 사용자 추가한 `ResponseCode.DUPLICATED`를 `DuplicatedException`에 적용했다. 인증·고객·문의 서비스의 일반 `BusinessException` 직접 생성을 의미별 하위 예외로 전환했다. `DATA_NOT_FOUND` 35곳은 `DataNotFoundException`으로 변경했다. 전체 JAR 빌드를 다시 통과했다.
- PK는 이미 모든 테이블 `ID`/Entity `id`로 통일돼 있음을 확인했다. FK는 `GROUP_ID`→`TEAM_GROUP_ID`, `CATEGORY_ID`→`INQUIRY_CATEGORY_ID`, 자기 참조 `PARENT_ID`→`PARENT_INQUIRY_CATEGORY_ID`로 Entity와 두 `schema.sql`을 함께 변경했다. API 요청·응답 필드명은 유지했다. 전체 JAR 빌드 통과, DB 마이그레이션은 수행하지 않았다.
- 2026-12-15: 공통 SSE 계약과 `SseEventType`(value·한글 description)을 `hr-core`에 정의하고 `hr-auth`에 JWT 기반 스트림 API와 `loginId`별 단일 연결 저장소를 구현했다. 업무 트랜잭션에서 발행한 이벤트는 커밋 후 전송한다. 프런트는 로그인 상태에서 인증 헤더를 포함한 연결을 유지하며 `DATA_CHANGED` 시 조회 캐시를 갱신한다. 실제 AI 이벤트 발행은 후속 연동 작업이다.
- 2026-12-15: `AgentAccountAuthChangedEvent`와 `AgentEventListener`를 `hr-ai/event/agent`에 구현했다. 계정 소유자의 로그인 ID로 커밋 후 SSE를 보내며 본문에는 문자열 계정 ID와 인증 상태만 포함한다. 후속 외부 OAuth 호출 클래스명은 `CodexOAuthApi`로 정했으나 현재 로컬 연동은 Codex CLI Device Code를 사용한다.
- 2026-12-15: 제공된 `ai-automation.sql`의 AI 계정·세션·실행·메시지·파일·지침·Guardrail 테이블을 실행용·문서용 `schema.sql`에 반영했다. 지침 본문은 DB에 저장하고 `OWNER_TYPE`·`SCOPE_TYPE`, 전역 지침 단일 건 제약, 프로젝트 N:M 매핑을 추가했다. `AGENT_EXECUTION.AGENT_ACCOUNT_ID`는 필수로 유지했다. Processor의 중복 분석 컬럼 4개를 신규 스키마와 Entity에서 제거하고 분석 조회 껍데기는 상태만 반환하도록 맞췄다. Guardrail 기능과 AI 실행 기능은 보류했다.
- 2026-12-15: `hr-ai`에 Agent 계정 Entity·Repository·Controller·Service와 `AgentProcessor`·`AgentProcessorRegistry`·`CodexAgentProcessor`를 구현했다. Codex CLI의 계정별 Device Code 인증, 설정 가능한 `CODEX_HOME` 상위 경로, 커밋 후 SSE를 연결했다. 토큰은 AES-GCM으로 암호화해 DB에 저장하며 `*_TOKEN_AT`은 발급·저장 일시다. 실행용·문서용 스키마에 토큰 컬럼을 추가했고 로컬 `.env`에 암호화 키를 준비했다. 프런트 `/ai/accounts`는 실제 API로 등록·수정·삭제·인증 시작·취소·상태 갱신을 처리한다. 실제 Codex 계정 인증과 DB 기동 검증은 수행하지 않았다.
- 2026-12-15: `CodexAgentProcessor`는 외부 API 클라이언트가 아닌 Agent 유형별 구현체이므로 `hr-ai/domain/agentaccount/processor`로 이동했다. `:hr-ai:compileJava --offline` 통과.
- 2026-12-15: Codex Device Code가 `4자-5자`인데 서버가 `4자-4자`로 잘라 반환하던 패턴을 수정했다. `WebConfig`에 API 요청·응답 메타데이터와 처리 시간을 남기는 인터셉터를 등록했다. 인증 완료는 배치 대신 사용자 버튼의 `PUT /api/v1/agent-accounts/auth/complete` 요청에서 확인한다. 인증 확인 배치와 프런트 자동 폴링은 제거했다. `:hr-automation:bootJar --offline -x test`와 프런트 `npm run build`가 통과했다.
- 2026-12-15: 계정 인증 완료 후 Codex App Server `account/rateLimits/read`로 기본·추가 사용량 소진 비율과 다음 초기화 일시를 조회해 기존 `AGENT_ACCOUNT` 컬럼에 저장한다. 프런트 계정 목록에도 표시한다. 사용량 조회가 실패해도 인증 완료는 유지한다. 백엔드 `bootJar`와 프런트 빌드는 통과했으며 실제 계정 사용량 응답은 호출하지 않았다.
- 2026-12-15: 필드가 많은 내부 전달 DTO와 상세 응답 DTO를 Builder로 변경했다. Agent 인증·사용량·대상 DTO, 계정·사용자·프로젝트·고객사 담당자·설정 코드·문의·Processor 응답, 대시보드 응답에 적용했다. QueryDSL `Projections.bean`용 기본 생성자와 Setter는 유지했다. 백엔드 `bootJar --offline -x test` 통과.
- 2026-12-16: 기존 PaymentModule 보안 구조를 참고해 `JwtService`를 `JwtProvider`로 교체하고 Access·Refresh HttpOnly 쿠키 발급, 갱신, 로그아웃을 구현했다. 보안 필터의 오류는 별도 응답 작성 클래스 없이 `HandlerExceptionResolver`를 통해 공통 `ApiExceptionHandler`로 전달한다. 프런트 Axios와 SSE는 쿠키를 전송하며 Access 만료 시 갱신을 요청한다. 별도 `LocalAdminInitializer`와 관련 환경변수는 제거했다. 새 DB의 관리자 계정은 `sql/data.sql`이 관리자 존재 여부를 확인해 준비한다. `:hr-auth:test --offline`, `:hr-automation:bootJar --offline`, 프런트 `npm run build` 통과. 실제 DB를 통한 로그인은 미검증이다.
- 2026-12-16: Access JWT의 `id`·`subject`·`userName`·`role`을 `UserDetail`로 복원해 `Authentication.details`에 저장한다. principal과 `Authentication.getName()`은 로그인 ID로 유지한다. 비밀번호와 해시는 JWT에 포함하지 않는다.
- 2026-12-16: `UserDetail`을 `hr-core`로 이동한 뒤 발생한 `Claims` 타입 오류를 수정했다. core의 생성자는 사용자 ID·로그인 ID·이름·권한만 받으며 JWT claim 변환은 `hr-auth`의 `JwtProvider`가 담당한다. `:hr-auth:test :hr-automation:bootJar --offline` 통과.
- 2026-12-16: 실제 API 프런트의 공통 셸, 문의 대시보드·목록·등록·상세 화면을 `/prototype`과 같은 레이아웃·스타일을 쓰는 별도 페이지로 변경했다. 사용자·AI 계정 화면의 제목과 표 스타일도 맞췄다. 실제 화면은 `inquiryApi`·`agentAccountApi`만 사용하며 `/prototype`의 Mock 데이터와 Context는 건드리지 않았다. 문의 목록의 고객사·프로젝트명은 실제 고객사·프로젝트 API로 표시한다. 분석 보고서 본문, AI 세션·실행, 접수 경로 등 현재 API가 없는 항목은 비활성화하거나 빈 상태로 표시한다. 프런트 `npm run build` 통과, 브라우저 동작은 미확인이다.
- 2026-12-16: Wi-Fi 개발 주소 `http://192.168.42.175:5173`과 포트 80 주소를 로컬 `.env` 및 `.env.example`의 `CORS_ALLOWED_ORIGINS`에 추가했다. Vite는 `:5173`에서 실행되며 IP가 바뀌면 Origin도 변경해야 한다. Compose 설정 검증은 통과했다. 백엔드가 8080 포트에서 실행 중이지 않아 실제 CORS 사전 요청은 확인하지 못했다.
- 2026-12-16: 실제 프런트 메뉴를 프로토타입의 HR 운영·AI 관리·시스템 관리 묶음에 맞췄다. 사용자·팀·그룹·고객사·담당자·프로젝트·문의 카테고리·설정 항목·프로젝트 설정의 조회·등록·수정·사용 변경을 기존 API에 연결하고, API가 없는 메뉴는 Mock 없이 안내 화면으로 연결했다. 사용자 등록 창은 공통 테마와 스크롤 영역을 쓰도록 변경하고 팀·그룹은 선택 목록으로 표시한다. 남아 있는 브라우저 사용자 정보만으로 인증된 것으로 간주하지 않도록 첫 화면에서 Refresh 쿠키를 검증한다. 프런트 `npm run build` 통과. 실제 로그인·API·화면 클릭은 확인하지 않았다.
- 2026-12-16: AI 계정 Device Code 안내를 목록 아래 영역에서 팝업으로 옮겼다. 인증하기는 코드 복사 후 인증 페이지를 새 탭으로 열고, 코드 버튼은 재복사를 제공한다. 사용자 등록은 직접 지정한 비밀번호와 확인 값의 일치 여부를 검사한다. 사용자 목록의 행 클릭은 상세 API 응답을 편집 팝업에 채우며 사용 여부도 팝업에서 변경한다. 프런트 `npm run build` 통과. 실제 Codex 인증과 로그인 후 화면 클릭은 사용자가 확인할 예정이다.
- 2026-12-16: 시스템 관리의 조직 관리(사용자·팀·그룹)와 고객사 관리(고객사·담당자·프로젝트) 목록에서 행 클릭 시 상세 조회 후 같은 편집 팝업을 열도록 통일했다. 팝업에서 수정과 사용 여부 변경을 처리하고 목록의 관리 버튼을 제거했다. HR 운영의 고객사·프로젝트 조회 메뉴는 읽기 전용이다. 프런트 `npm run build` 통과, 실제 API와 화면 클릭은 미확인이다.
- 2026-12-16: 사용자 피드백에 따라 업무 Entity의 중복 FK `Long` 필드를 제거하고 `@ManyToOne` 한 필드로 통일했다. Service는 조회한 Entity를 연결하고 QueryDSL·DTO·파생 Repository 메서드는 연관관계 경로를 사용한다. 이력 Entity의 ID 컬럼은 시점별 스냅샷으로 유지한다. `GeneratedIdEntity`를 제거하고 일반 업무 Entity에 `id`와 ID 생성 콜백을 직접 선언했다.
- 2026-12-16: AI 모듈의 `//!!!` 주석을 반영했다. 공통 정규식을 `PatternUtils`로 이동하고 Codex 인증·사용량·분석의 프로세스 입출력을 `CodexApi`로 모았다. 분석 프롬프트·JSON Schema를 읽어 사용자 토큰을 환경변수로 전달하는 모델 프로바이더 방식과 `AgentResponse<InquiryAnalysisResponse>` 반환을 추가했다. 문의 등록 비동기 스레드 풀은 제출 시점의 인증 정보를 전달하고 작업 후 제거한다. 최초 분석 실행기는 아직 이 호출 및 결과 저장과 연결되지 않았으며, 실제 Codex 계정 실행은 하지 않았다.
- 2026-12-16: Git 저장소 스키마·Entity·Repository와 `hr-customer`의 등록·수정·조회·사용 상태·clone API를 구현했다. Git 작업은 `GitCli`가 서버의 Git 명령으로 실행하고 시작·결과 저장은 `GitCloneStateService`의 별도 트랜잭션에서 처리한다. 성공 시 프로젝트 공통 카테고리 분석용 빈 `AGENT_SESSION`을 만든다. 이력 스냅샷은 MapStruct로 매핑한다. 프로젝트 상세 팝업의 Git 탭을 실제 API에 연결했으며 읽기 전용 프로젝트 메뉴에서는 변경 작업을 숨겼다. 기본 카테고리·설정 코드 데이터는 기존 행이 없을 때만 넣도록 했다. `PROJECT_GIT_ROOT` 기본값은 `C:/hr-automation-git`이며 Compose에서도 마운트한다. 백엔드 `:hr-automation:bootJar --offline --no-daemon` 및 프런트 `npm run build` 통과. 실제 DB 기동·원격 clone·화면 클릭은 수행하지 않았다.
- 2026-12-16: HTTPS Git clone 요청에만 사용자 ID·비밀번호(또는 토큰)를 입력하도록 추가했다. 프런트 입력값은 요청 후 지우고, 백엔드는 CLI 자식 프로세스 환경과 비밀값이 없는 임시 askpass 스크립트로만 전달한다. 저장소 설정·DB·이력에는 보관하지 않는다. 실제 clone 및 테스트는 사용자 요청에 따라 실행하지 않았다.
- 2026-12-17: 실제 문의 목록의 고객사·카테고리·담당자·접수 기간 검색을 QueryDSL 목록과 건수 쿼리에 추가했다. 프런트는 검색 조건을 서버에 보내며 프로젝트 선택지도 고객사 조건으로 서버에서 조회한다. 문의 목록 DTO에 고객사·카테고리·담당자 ID를 추가해 표시하고, 활성 사용자 선택용 API는 ID와 이름만 반환한다. 접수 경로 및 AI 작업 세션은 대응 API가 없어 비활성 목록 요소를 제거하고 준비 상태를 표시한다. 카테고리·문의 분석의 공통 입력은 `AnalysisRequest`, 고유 입력은 각각 `CategoryAnalysisRequest`·`InquiryAnalysisRequest`로 나눴다. 백엔드 `bootJar`와 프런트 빌드는 통과했으며 테스트·실제 DB·AI 호출은 수행하지 않았다.
- 2026-12-17: 그룹 관리와 담당자 관리의 상위 대상 필터에 `전체`를 추가했다. `전체`는 팀·고객사 ID를 보내지 않고 목록을 조회하며, 필터 선택만 바꿀 때 목록 API는 호출하지 않는다. 조회 버튼을 누르면 조건을 적용한다. 두 목록 API의 상위 ID를 선택값으로 변경했고 기존 QueryDSL의 null 조건 생략을 사용한다. 프로젝트 설정의 필수 프로젝트 선택은 유지한다.
- 2026-12-17: Git 저장소 등록 시 `LOCAL_PATH`를 비워 두고 clone 시작 시 저장소명을 소문자 폴더명으로 변환해 설정된 Git 루트 아래의 경로를 기록한다. clone은 이 경로를 그대로 사용한다. 실행용·문서용 스키마의 `GIT_REPOSITORY.LOCAL_PATH`를 nullable로 맞췄다. 기존 DB는 별도 마이그레이션이 필요하다.
