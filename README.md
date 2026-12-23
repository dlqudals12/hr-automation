# HR 자동화 플랫폼

Java 21·Spring Boot 3.5.7 Gradle 다중 모듈과 React/Vite 기반 프로젝트입니다. 관리 API, 문의 기본 관리·저장된 작업 차수 조회 API와 프런트 전용 `/prototype`을 포함합니다. AI 실행·파일 업무 백엔드와 실제 외부 연동은 아직 구현하지 않았습니다.

## 현재 구현

- 백엔드: `hr-automation` 단일 실행 모듈, `hr-core` 공통 Entity, `hr-auth`의 인증·팀·그룹·사용자, `hr-customer`의 고객사·담당자·프로젝트·설정 항목·프로젝트 설정, `hr-inquiry`의 문의·카테고리·작업 차수 기본 API입니다. Controller → Service → Repository로 처리하며 문의·카테고리 목록은 QueryDSL에서 내용과 총 건수를 각각 조회합니다.
- 문의 API: `/api/v1/inquiries`의 대시보드·목록·등록·상세·수정·접수/반려·최종 답변·이력, `/api/v1/inquiry-categories`의 목록·선택·등록·수정·사용 여부, `/api/v1/processors`의 차수·분석 보고서·작업 실행 정보·처리 결과 조회와 조건 저장입니다. 직접 등록할 때 외부 문의 ID를 선택 입력할 수 있습니다. 등록 커밋 뒤 `hr-ai`가 프로젝트 카테고리 판정과 문의 최초 분석을 요청하고, 성공 시 보고서·예상 작업을 저장합니다. 실제 Codex 호출과 DB 기동은 검증하지 않았습니다. 재분석·문제 해결 실행·AI 대화 API는 미구현입니다.
- 단일 Spring Boot 앱에서 업무 모듈의 Repository는 `hr-core/data/repository`에 모았습니다. `hr-ai`와 업무 모듈에 중복된 `Inquiry`, `InquiryCategory`, `UserSetting` Repository는 기존 조회 기능을 합쳐 하나씩 유지했습니다. 기존 QueryDSL 목록·건수 조회도 유지했습니다. DB를 연결한 실제 기동은 확인하지 않았습니다.
- API 응답: 조회·로그인은 `{status, code, message, data}`, 등록·수정·사용 여부 변경은 `{status, code, message, data: null}`을 반환합니다. 오류는 `{status, code, message}` 형식이며 `BusinessException`의 의미별 하위 예외로 처리합니다. 중복은 `DUPLICATED`, 조회 대상 없음은 `DATA_NOT_FOUND` 코드입니다. `USER`·`ADMIN` 접근 권한은 Controller의 `@Secured`로 제한합니다. 요청·응답 DTO의 Swagger 설명은 `@Schema`에 작성했습니다.
- 실제 API 프런트: 로그인·사용자 관리와 문의 대시보드·목록·등록·상세, AI 계정 관리 화면을 연결했습니다. Axios는 API 호출, TanStack Query는 서버 데이터, Zustand는 문의 화면 상태에 사용합니다. AI 계정 화면은 실제 백엔드 API를 호출하며, AI 대화·분석·실행은 미구현입니다. `/prototype`의 Mock 데이터는 실제 API와 분리됩니다.
- Mock 프로토타입: `/prototype`에서 로그인·백엔드 없이 대시보드, 문의 목록·상세, AI 작업 세션, 지침·프롬프트·카테고리·처리 조건 화면을 탐색할 수 있습니다. 문의 상태는 접수 대기·처리 중·반려·답변 완료로 분리하며, 접수 대기 문의에서 접수 또는 사유를 입력한 반려를 시연할 수 있습니다. 최초 AI 분석이 시작된 뒤에는 문의를 수정할 수 없습니다. 분석 결과 탭은 작업 차수와 적용 분석 버전을 연결해 보여줍니다. 작업 실행 탭은 차수별 조건과 예상 작업을 보여주며, 실패·완료 후 답변 전에는 추가 질문을 입력해 Mock 재분석 보고서를 만들고 분석 결과 탭으로 이동합니다. 문의 #1002는 실패 후, #1003은 작업 완료 후 다음 차수를 만드는 예시입니다. 작업 완료 뒤에도 문의는 처리 중 상태를 유지합니다. 처리 결과 탭은 전체 작업 차수를 펼쳐 보여줍니다. 입력값은 브라우저 `localStorage`에만 저장됩니다. 실제 AI·Git·DB·ITSM·터미널은 호출하지 않습니다. 문의 API 연결 후보는 [화면별 API 연결안](docs/INQUIRY_API_PLAN.md)에 정리했습니다.
- DB 초기 스키마: 기존 사용자·고객사·프로젝트·설정 테이블과 문의 관련 10개 테이블을 포함합니다. PK는 모두 `ID`, FK는 참조 테이블명 기준의 `_ID` 컬럼을 사용합니다. 문의 기본 기능만 구현했으며 AI·파일 업무 기능은 미구현입니다. `FILE` 테이블이 없어 문의·커뮤니티 첨부파일의 `FILE_ID` 외래 키는 파일 스키마 확정 후 추가해야 합니다. 애플리케이션은 시작할 때 `sql/schema.sql`과 `sql/data.sql`을 순서대로 실행하며 기존 테이블의 컬럼 변경은 자동 마이그레이션하지 않습니다.
- ID 생성: `USER.ID`와 `CUSTOMER.ID`는 Hibernate용 `@Tsid`로 생성하고, 나머지 테이블의 PK는 MariaDB `AUTO_INCREMENT`를 사용합니다. 기존 DB는 애플리케이션 시작 전에 [PK 마이그레이션](docs/migrations/identity-primary-keys.sql)을 적용합니다. 기존 PK와 FK 값은 유지되고, 다음 자동 증가 값은 기존 최댓값 이후부터 발급됩니다. 향후 시퀀스를 적용할 때는 `@StartAtId(1000)`처럼 시작값을 지정하고 DB 시퀀스의 시작값도 맞춥니다.
- 공통 실행 인프라: Compose, Nginx, Swagger, health check. 개발용 Boot 실행에서는 MariaDB만 Docker로 시작하며 프런트 컨테이너는 실행하지 않습니다. `hr-rag`는 health 전용 선택 프로필이며 기본 실행에서는 제외됩니다.
- 문의 등록 이벤트: 문의 저장 트랜잭션이 커밋되면 `hr-ai`의 `InquiryRegisteredListener`가 전용 `aiInquiryRegisteredListenerExecutor`에서 비동기로 처리합니다. 제출 시점의 인증 정보를 작업 스레드에 전달하고 종료 시 제거합니다. 세션·실행·결과 저장은 외부 Codex 호출과 분리된 트랜잭션에서 처리하며, 스레드 풀 크기는 `hr.ai.async.inquiry-registered-listener` 설정으로 관리합니다.

## 로컬 빌드

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.12.1'
./gradlew.bat :hr-automation:bootJar -x test
cd frontend
npm ci
npm run build
```

2026-12-14에 백엔드 `:hr-automation:bootJar --offline`, 프런트 `npm run build`, `docker compose --env-file .env.example config --quiet`가 통과했습니다. Gradle Wrapper를 9.3.0에서 9.7.1로 올린 뒤, 기존 사용자 홈 설정 그대로 전체 `./gradlew.bat build`도 테스트를 포함해 통과했습니다. IntelliJ에서는 Gradle 프로젝트를 다시 로드한 후 `build`를 실행하면 됩니다. DB 연결과 실제 서비스 기동은 수행하지 않았습니다.

공통 Lombok·테스트와 업무 모듈의 Web·Security·QueryDSL·Swagger 어노테이션 의존성은 루트 `build.gradle`에서 관리합니다. QueryDSL은 보안 수정이 반영된 OpenFeign 5.6.1, springdoc은 2.10.1이며 Swagger UI 실행 의존성은 `hr-automation`에만 둡니다. 2026-12-15에 `:hr-automation:bootJar`와 Gradle 의존성 그래프를 확인했습니다. 기동·테스트는 이번 변경에서 수행하지 않았습니다.

Swagger에서 조회 조건이 `arg1`처럼 보이던 문제를 해결하기 위해 Controller의 요청 파라미터 이름을 명시하고 Java `-parameters` 컴파일 옵션을 추가했습니다. 목록 검색은 쿼리 파라미터, 수정·사용 여부 변경은 ID가 포함된 요청 본문을 사용합니다. 프로젝트 설정 목록은 `GET /api/v1/project-settings?projectId=...`, 상세는 `GET /api/v1/project-settings/detail?projectId=...&id=...`입니다. 프런트 API 호출도 새 경로로 맞췄습니다. 프런트 빌드는 통과했고, 백엔드 재빌드는 자동 승인 시스템의 사용량 제한으로 이번 변경 후 완료하지 못했습니다.

QueryDSL Q 타입은 현재 `hr-core/generated`에 생성됩니다. `./gradlew.bat :hr-core:compileJava`로 다시 생성할 수 있습니다. IntelliJ에서 보이지 않으면 Gradle 프로젝트를 다시 로드하고 이 경로를 확인하세요.

MariaDB의 `JSON` 컬럼은 실제 메타데이터에서 `LONGTEXT`로 보고됩니다. `INQUIRY_PROCESSOR.CONDITIONS`의 Entity 컬럼 정의를 이에 맞추고 Hibernate JSON 변환은 유지했습니다. 백엔드 빌드는 통과했으며 DB 기동 시 스키마 검증은 다시 확인해야 합니다.

`INQUIRY_PROCESSOR.CONDITIONS`의 COMMENT에는 `["source","verify"]` 저장 예시를 명시했습니다. 작업 차수의 `USE_YN` 컬럼은 제거했으며, 기존 DB에는 별도 마이그레이션이 필요합니다.

작업 차수의 분석 보고서는 AI 세션 메시지에 저장하고, Processor에는 분석 상태만 둡니다. 수행 결과는 `MEDIUMTEXT`, 추가 작업 지시는 `TEXT`로 정의했습니다. 기존 DB의 분석 컬럼은 새 스키마 파일만으로 제거되지 않아 별도 마이그레이션이 필요합니다.

개별 작업 이력 테이블에는 이력 당시의 작업 차수·내용·선택 여부·상태·정렬 순서·시작 및 종료 시각·사용 여부를 기록할 컬럼을 정의했습니다. 이력 Entity와 자동 저장 동작은 아직 구현하지 않았습니다.

문의 이력은 등록·수정·상태 변경·답변 완료 시점의 `INQUIRY` 업무 컬럼을 스냅샷으로 저장합니다. `DESCRIPTION`에는 해당 사건의 설명이나 사유만 기록하고, 이력의 `CREATED_BY`·`CREATED_AT`은 이력 기록 정보를 뜻합니다. 기존 DB에는 추가 컬럼 마이그레이션이 필요합니다.

기존 DB에서 `INQUIRY_HISTORY.COMPLETED_AT` 누락으로 Hibernate 스키마 검증이 실패하면 [완료 일시 컬럼 마이그레이션](docs/migrations/2026-12-15-inquiry-history-completed-at.sql)을 한 번 적용합니다. 신규 DB용 `schema.sql`에는 이 컬럼이 이미 있으므로 파일을 다시 실행해도 기존 테이블은 변경되지 않습니다. 로컬 Compose의 MariaDB가 실행 중이면 프로젝트 루트에서 아래 명령을 사용합니다.

```powershell
Get-Content docs/migrations/2026-12-15-inquiry-history-completed-at.sql -Raw | docker compose -f compose.boot.yml exec -T mariadb sh -c 'MYSQL_PWD="$MARIADB_PASSWORD" exec mariadb -u"$MARIADB_USER" "$MARIADB_DATABASE"'
```

문의 이력 매핑은 MapStruct 1.6.3 인터페이스로 생성합니다. 문의·카테고리 Entity는 Builder로 생성하며, 백엔드 메서드 Javadoc은 공개·private 모두 짧은 작업명 형식으로 맞췄습니다. `:hr-automation:bootJar --offline` 빌드가 통과했습니다.

Entity의 숫자·불리언 기본형 필드는 래퍼 타입으로 변경했습니다. `:hr-automation:bootJar --offline` 빌드는 통과했으며, DB 기동과 테스트 실행은 아직 확인하지 않았습니다.

프런트만 확인하려면 `cd frontend`, `npm ci`, `npm run dev`를 실행한 뒤 표시된 주소의 `/prototype`으로 접속합니다(기본 `http://localhost:5173/prototype`). 문의 1001은 분석 전, 1002는 추가 정보 필요, 1003은 완료와 처리 이력 예시입니다. 문의 상세의 작업 실행에서 처리 조건·추가 지시·예상 작업을 선택하고 AI 작업 세션에서 Mock 최초 분석·추가 대화·재분석·해결 실행을 확인할 수 있습니다.

## 백엔드 개발 실행

Docker Desktop을 켜고 프로젝트 루트의 `.env`에 DB 비밀번호와 JWT 비밀키를 설정한 뒤 아래 명령을 실행합니다. 이 작업 공간에는 Git에서 제외된 로컬 `.env`가 준비돼 있습니다.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.12.1'
.\gradlew.bat :hr-automation:bootRun
```

`bootRun`이 [개발용 Compose](compose.boot.yml)의 MariaDB만 시작하고 연결 준비를 기다립니다. 백엔드와 프런트는 컨테이너로 실행하지 않습니다. Boot 프로세스를 종료하면 해당 실행이 시작한 MariaDB 컨테이너를 중지하며 데이터 볼륨은 유지합니다. IntelliJ에서 Spring Boot 메인 클래스를 직접 실행할 때는 Gradle 동기화 후 실행 구성의 작업 디렉터리를 프로젝트 루트로 지정합니다.

`/api/**` 요청은 `HttpAccessLogInterceptor`에서 요청 메서드·경로와 응답 상태·처리 시간을 기록합니다. 인증 헤더, 쿼리 문자열, 요청·응답 본문은 로그에 남기지 않습니다.

## 로컬 AI 계정 연동 확인

Codex 분석에는 읽기 전용 샌드박스를 사용합니다. Windows에서 실행할 때는 네이티브 샌드박스 옵션 `windows.sandbox="elevated"`를 함께 전달합니다.

로컬 백엔드에서만 Codex CLI 기반 Device Code 인증을 제공합니다. `codex` 명령이 PATH에 있어야 합니다. `.env`에 `AGENT_TOKEN_KEY_BASE64`를 32바이트 난수의 Base64 값으로 설정해야 인증 완료 시 토큰을 암호화해 저장할 수 있습니다. `CODEX_ACCOUNT_STORAGE_DIR`는 계정별 `CODEX_HOME`의 상위 경로이며 기본값은 `./hr-ai/src/main/resources/codex-data`입니다. 사용자와 계정별 하위 폴더는 등록할 때 생성합니다. 이 경로는 Git에서 제외합니다. 로컬에서 다른 폴더를 사용하려면 이 환경변수만 변경합니다.

문의 분석 콘솔 호출의 작업 디렉터리는 `CODEX_ANALYSIS_WORK_DIR`, 제한 시간은 `CODEX_ANALYSIS_TIMEOUT_SECONDS`로 설정합니다. 세션 파일은 `CODEX_ACCOUNT_STORAGE_DIR/analysis/inquiry/{inquiryId}`와 `CODEX_ACCOUNT_STORAGE_DIR/analysis/category/{projectId}` 아래에 나눠 저장됩니다. 최초 분석 실행기와 결과 저장을 연결했으며 실제 Codex 계정으로 실행한 검증은 수행하지 않았습니다.

```powershell
# 새 키가 필요할 때만 생성해 .env에 기록합니다. 기존 DB의 암호화 토큰이 있으면 같은 키를 유지합니다.
[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
cd frontend
npm run dev
```

백엔드를 실행하고 로그인한 뒤 `/ai/accounts`에서 계정을 등록하고 **계정 연동**을 누릅니다. 인증 팝업의 **인증하기**는 코드를 클립보드에 복사하고 Codex 인증 페이지를 새 탭으로 엽니다. 코드 버튼을 눌러 다시 복사할 수도 있습니다. 브라우저에서 코드를 입력한 뒤 팝업의 **인증 완료 확인**을 누릅니다. 이때 서버가 계정별 `auth.json`과 CLI 인증 상태를 검사하고 성공 시 목록 상태를 갱신합니다. 자동 확인 배치는 실행하지 않습니다. 토큰과 인증 홈 경로는 API에 반환하지 않습니다. 기존 DB에는 `AGENT_ACCOUNT`의 토큰 컬럼 4개가 추가되어야 합니다. 실행용 `schema.sql`에 신규 생성과 기존 테이블용 `ADD COLUMN IF NOT EXISTS`가 모두 있습니다. Docker 백엔드 이미지에는 Codex CLI가 없으므로 이 인증 절차는 로컬 백엔드 실행을 기준으로 합니다. 실제 계정 인증은 이 작업에서 실행하지 않았습니다.

인증 완료 직후 해당 계정의 Codex App Server `account/rateLimits/read`를 한 번 호출합니다. 기본·추가 사용량 소진 비율과 다음 초기화 일시를 `AGENT_ACCOUNT`에 저장하고 계정 목록에 표시합니다. 사용량 조회에 실패하면 인증 완료 상태는 유지되고 사용량은 비어 있습니다. 실제 계정 응답 검증은 수행하지 않았습니다.

## Docker Compose 실행

Docker Desktop 실행 후 `.env.example`을 `.env`로 복사하고 DB 비밀번호와 `JWT_SECRET_BASE64`를 설정합니다. 기본 데이터 SQL은 새 DB에 `admin` 사용자를 생성하며, 이미 관리자 계정이 있으면 추가하지 않습니다. 별도 관리자 초기화 코드는 사용하지 않습니다. 프런트 개발 서버의 직접 API 호출 출처는 `CORS_ALLOWED_ORIGINS`로 설정합니다. Wi-Fi에서 Vite를 열 때는 `http://192.168.42.175:5173/`에 접속하고, IP가 달라지면 `.env`의 허용 Origin도 실제 주소로 변경한 뒤 백엔드를 다시 시작합니다. 암호화 대상 프로젝트 설정값을 저장하려면 `PROJECT_SETTING_KEY_BASE64`에 16·24·32바이트 AES 키의 Base64 값을 지정합니다. PowerShell에서는 `[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))`로 32바이트 키를 생성할 수 있습니다. 키가 없으면 해당 값의 저장 요청을 거절합니다. 비밀값을 Git에 추가하지 마세요.

```powershell
Copy-Item .env.example .env
# .env 편집

docker compose up --build -d
docker compose ps
docker compose logs -f backend
docker compose down
```

프런트 주소는 기본 `http://localhost:8088`, Swagger UI는 `http://localhost:8088/swagger-ui/index.html`입니다. 개발용 DB/API 포트가 필요한 경우 `docker compose -f compose.yml -f compose.dev.yml up --build -d`를 사용합니다. 재빌드는 `docker compose build --no-cache` 후 `docker compose up -d`, 로그는 `docker compose logs -f mariadb backend frontend`로 확인합니다. DB와 파일 볼륨은 `docker compose down` 후에도 남습니다. 새 DB 볼륨에서는 Compose가 `schema.sql`과 `data.sql`을 순서대로 실행하고, 이후 애플리케이션 기동마다 두 파일을 다시 확인합니다. 기본 데이터 SQL은 초기 관리자 팀과 `admin` 사용자를 준비합니다. 기존 DB 스키마의 변경은 별도 마이그레이션이 필요합니다.

## 실제 프런트 관리 화면

최초 분석 준비나 실행에 실패하면 차수는 실패 상태로 남고 문의 상세에서 실패 단계를 확인할 수 있습니다.

문의 상세에서 작업 차수별 분석 보고서와 AI 실행 상태를 확인합니다. 작업 실행 탭에서는 같은 차수의 분석 요약을 보면서 처리 조건, 추가 작업 지시, 예상 작업 선택을 함께 저장합니다.

그룹 관리의 팀 필터와 담당자 관리의 고객사 필터에서 `전체`를 선택하면 상위 대상 제한 없이 조회합니다. 필터 변경은 조회 버튼을 누른 뒤 목록에 적용됩니다.

문의 목록의 고객사·프로젝트·카테고리·담당자·상태·접수 기간·제목 검색 조건은 `/api/v1/inquiries`의 QueryDSL 목록 쿼리와 전체 건수 쿼리에 함께 적용됩니다. 프로젝트 선택지는 고객사 ID를 서버의 프로젝트 검색 API에 전달해 조회합니다. 담당자 선택지는 활성 사용자의 ID와 이름만 반환하는 `/api/v1/users/options`를 사용합니다. 접수 경로와 AI 작업 세션은 현재 문의 목록 API에 대응 필드·조회 API가 없어 목록의 비활성 입력과 버튼을 제거하고 준비 상태를 표시합니다. AI 카테고리·문의 분석 입력은 공통 필드를 `AnalysisRequest`에 두고 각각의 대상 필드를 별도 DTO로 전달합니다.

프로젝트 목록의 행을 누르면 상세 팝업에서 **기본 정보**와 **Git 저장소** 탭을 볼 수 있습니다. 관리자는 오른쪽 **설정** 탭에서 등록된 DB·서버 설정 코드를 사용해 프로젝트별 값을 관리할 수 있습니다. Git 탭은 실제 `/api/v1/git-repositories` API로 저장소 목록·상세·이력 조회, 등록·수정·사용 여부 변경, DEV 또는 PROD 브랜치 clone을 처리합니다. HR 운영의 프로젝트 조회 메뉴에서는 Git 정보만 읽을 수 있습니다. clone은 서버의 Git CLI로 수행하며 성공하면 프로젝트 공통 카테고리 분석용 빈 세션을 준비합니다. 실제 분석 대화는 시작하지 않습니다.

로컬 백엔드의 프로젝트 저장 경로는 `PROJECT_GIT_ROOT`로 설정하며 기본값은 `C:/hr-automation-git`입니다. `GIT_COMMAND`와 `GIT_CLONE_TIMEOUT_SECONDS`도 설정할 수 있습니다. Docker Compose에서는 해당 경로를 백엔드의 `/app/projects`에 마운트합니다. 인증정보를 저장소 URL에 넣을 수 없습니다. 이번 작업은 실제 원격 clone, DB 연결, 화면 클릭을 실행하지 않고 빌드만 확인했습니다. 기존 DB의 `GIT_HISTORY` 컬럼과 신규 `GIT_REPOSITORY` 테이블은 실행 전 스키마 적용 여부를 확인해야 합니다.

Git 저장소 등록 시 로컬 경로는 비어 있으며, clone 시작 시 저장소명을 소문자로 바꾼 폴더를 `PROJECT_GIT_ROOT` 아래에 생성합니다. 기존 DB에서는 `GIT_REPOSITORY.LOCAL_PATH`의 NULL 허용 여부를 별도로 변경해야 합니다.

HTTPS 비공개 저장소를 복제할 때는 프로젝트 상세의 Git 저장소 탭에서 **이번 복제에 사용할 Git 사용자 ID와 비밀번호 또는 액세스 토큰**을 입력할 수 있습니다. 두 값은 clone 요청에만 포함되며 저장소 설정·DB·Git 명령 인자·이력·로그에 저장하지 않습니다. 서버는 clone 실행 중에만 자식 프로세스 환경변수와 비밀값이 없는 임시 인증 스크립트를 사용하고 작업 후 스크립트를 삭제합니다. SSH 저장소에는 이 입력값을 사용할 수 없습니다.

실제 로그인 화면의 메뉴는 프로토타입과 같은 HR 운영·AI 관리·시스템 관리 묶음을 사용합니다. 사용자·팀·그룹·고객사·담당자·프로젝트·문의 카테고리·설정 항목·프로젝트 설정 화면은 기존 API로 목록 조회, 상세 조회, 등록, 수정, 사용 여부 변경을 처리합니다. 시스템 관리의 조직 관리·고객사 관리 여섯 메뉴는 행을 누르면 상세 조회 후 수정·사용 여부 변경 팝업이 열립니다. 사용자 등록에서는 12자 이상의 초기 비밀번호를 직접 지정하고 확인 값을 검사합니다. 고객사와 프로젝트의 HR 운영 조회 메뉴는 읽기 전용입니다. API가 없는 AI 작업·설정 메뉴에는 기능 준비 안내만 표시하며 Mock 데이터는 사용하지 않습니다. 브라우저 세션 정보가 남아 있어도 Refresh 쿠키를 확인한 뒤 대시보드를 열고, 인증이 만료됐으면 로그인 화면으로 이동합니다. 프런트 `npm run build`는 통과했으며 로그인 및 화면 클릭은 실제 서버에서 확인해야 합니다.

### 문의 AI 작업 세션

최초 분석 또는 재분석이 완료되면 문의 담당자가 실시간 알림을 받습니다. 해당 문의 상세에서는 확인창과 함께 분석 결과를 갱신합니다. 문의 상세 외 모든 화면에서는 우하단 알림의 **분석 결과 보기**로 완료된 작업 차수를 엽니다.

실제 문의 상세에서 **AI 작업 세션 열기**를 선택하면 같은 문의의 대화를 이어서 볼 수 있습니다. 최신 30건부터 표시하고 위로 이동하면 이전 메시지를 추가합니다. 메시지와 선택 첨부는 함께 저장하며, Codex가 답변을 저장하면 요청자 SSE로 알린 뒤 화면에서 답변 한 건을 조회합니다. 실제 실행에는 접근 가능한 인증 Agent 계정과 프로젝트의 로컬 Git 저장소가 필요합니다.

실행 준비 상태에서는 **작업 실행** 탭이나 **AI 작업 세션**에서 같은 차수를 재분석할 수 있습니다. 같은 차수의 최신 DB 보고서와 기존 세션 대화를 참고하며 추가 지시는 선택입니다. AI가 반환한 JSON의 변경된 내용으로 새 전체 보고서를 저장하고 이전 보고서는 이력에 남깁니다. 예상 작업 목록이 달라졌을 때만 해당 차수의 예상 작업을 교체합니다.

### 공통 파일과 문의 첨부

파일 원본은 실행 서버의 `FILE_STORAGE_DIR` 아래 저장합니다. 로컬 기본값은 `./local-files`이고 Compose에서는 `/app/files`에 파일 볼륨을 연결합니다. DB의 `FILE`에는 파일명, 용량, MIME 타입, 등록자와 상대 경로를 기록합니다.

- `POST /api/v1/files`는 multipart의 `file` 파트로 독립 파일을 등록하고 파일 ID를 반환합니다.
- `GET /api/v1/files/{fileId}`는 독립 파일의 등록자 또는 연결된 문의에 접근 가능한 사용자에게 원본을 내려줍니다.
- `POST /api/v1/inquiries`는 첨부가 없는 기존 JSON과, `inquiry` JSON 파트 및 반복 가능한 `files` 파일 파트를 받는 multipart 요청을 지원합니다. 문의 상세의 첨부 목록은 `GET /api/v1/inquiries/attachments?inquiryId=...`에서 조회합니다.
- 첨부를 포함한 요청은 최대 20MB입니다. 문의 저장이 롤백되면 같은 요청에서 생성한 파일 원본을 정리합니다. 신규 DB의 문의 첨부에는 `FILE_ID` 외래 키가 적용됩니다. 이미 생성된 첨부 테이블의 제약은 별도로 반영해야 합니다.

### AI Agent 설정

**AI 관리 → Agent 관리 → AI Agent 설정**에서 서버가 지원하는 Agent를 확인하고 본인의 기본 Agent를 저장합니다. 현재 Codex를 선택할 수 있으며 Claude Code는 연동 준비 상태로 표시됩니다. 선택값은 기존 `USER_SETTING.AGENT_TYPE`에 기록합니다.

### AI 지침 관리

실제 프런트에 로그인한 뒤 **AI 관리 → AI 컨텍스트 관리**에서 공통 지침과 공통 프로젝트 지침을 엽니다. 공통 지침은 단일 Markdown 편집 화면에서 저장합니다. 공통 프로젝트 지침은 고객사명 또는 프로젝트명으로 적용 대상을 검색해 여러 프로젝트에 연결할 수 있습니다. 로그인한 사용자는 조회할 수 있고, 저장·등록·수정·삭제는 관리자만 할 수 있습니다.

본문과 프로젝트 연결은 기존 `AGENT_INSTRUCTION`과 `AGENT_INSTRUCTION_PROJECT`에 저장합니다. 문의 최초 분석은 활성화된 회사 공통 지침과 해당 문의의 프로젝트 지침을 순서대로 적용합니다. 개인 지침 적용은 후속 작업입니다.

공통 프로젝트 지침 목록에서 행을 선택하면 상세 팝업이 열립니다. 관리자는 같은 팝업에서 지침 수정과 삭제를 처리할 수 있습니다.

## 실시간 이벤트

AI 계정의 사용 범위는 개인 또는 회사 공통으로 지정할 수 있습니다. 목록에는 회사 공통과 로그인 사용자의 개인 계정이 표시됩니다. 계정 수정과 인증은 등록한 사용자가 관리합니다.

공통 실시간 이벤트는 로그인 후 `GET /api/v1/events/stream` 한 연결로 수신합니다. 프런트는 HttpOnly Access 쿠키를 포함한 `fetch` 스트림으로 연결하고, 끊어지면 재접속합니다. Swagger에서는 Bearer 헤더도 사용할 수 있습니다. 서버는 `loginId`별로 최신 연결 하나만 유지합니다. 다른 업무 모듈은 `SsePublisher.publish(loginId, type, uri, contents)`를 주입해 이벤트를 발행할 수 있으며, 트랜잭션 안에서 발행한 이벤트는 커밋 후 전송됩니다. 이벤트 본문은 `type`, `uri`, `contents`만 포함합니다. `type`은 `SseEventType`의 `CONNECTED`(연결 완료), `DATA_CHANGED`(화면 데이터 변경), `NOTIFICATION`(사용자 알림), `AGENT_ACCOUNT_AUTH_CHANGED`(Agent 계정 인증 상태 변경)이고 `uri`는 화면 표시 참고값입니다. 프런트의 `DATA_CHANGED` 수신은 TanStack Query 캐시를 갱신하고 전체 이벤트는 `hr:sse` 브라우저 이벤트로 전달합니다. Agent 계정의 인증 상태가 커밋되면 SSE로 화면의 계정 목록을 갱신합니다.


## 다음 작업

AI DB 설계 테이블은 실행용·문서용 `schema.sql`에 추가했습니다. 지침은 DB Markdown 본문과 프로젝트 N:M 매핑으로 관리하며, 전체 공통 1건과 사용자별 개인 공통 1건을 생성 컬럼의 UNIQUE 제약으로 제한합니다. Processor의 중복 분석 컬럼은 신규 스키마와 Entity에서 제거했고 현재 분석 조회 API는 차수 상태만 반환합니다. 실제 분석 보고서 조회는 AI 메시지 Repository 연결 후 구현할 예정입니다. Codex 계정 등록·인증 화면은 구현했으며 실제 계정 인증은 로컬에서 수동 확인이 필요합니다. [Agent 계정 설계](docs/AGENT_ACCOUNT_DESIGN.md)에 경계와 남은 결정을 정리했습니다. Guardrail 매핑 기능은 보류 중입니다.


기존 MariaDB 볼륨은 새 스키마로 자동 변경되지 않으므로 데이터 보존 계획과 마이그레이션을 먼저 정해야 합니다. 이번 작업에서는 빌드만 확인했으며 DB 연결, API 동작, 화면 클릭은 확인하지 않았습니다. 시스템 관리의 별도 연동 관리 메뉴는 보류했고, 프로토타입의 Git·ITSM 설정 위치는 프로젝트 상세로 옮겼습니다. v0.3 개발설계명세는 후속 개발 방향의 참고 자료입니다. 자세한 범위는 [진행 기록](docs/PROGRESS.md)을 참고하세요.
