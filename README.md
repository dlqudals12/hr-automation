# HR 자동화 플랫폼

Java 21·Spring Boot 3.5.7 Gradle 다중 모듈과 React/Vite 기반 프로젝트입니다. 팀·그룹·사용자·고객사·담당자·프로젝트·설정 항목·프로젝트 설정의 관리 API와 프런트 전용 `/prototype`을 포함합니다. 문의·파일·AI 업무 백엔드와 실제 외부 연동은 아직 구현하지 않았습니다.

## 현재 구현

- 백엔드: `hr-automation` 단일 실행 모듈, `hr-core` 공통 Entity, `hr-auth`의 인증·팀·그룹·사용자, `hr-customer`의 고객사·담당자·프로젝트·설정 항목·프로젝트 설정입니다. 각 관리 기능은 Controller → Service → Repository로 처리하며 동적 목록 검색은 QueryDSL을 사용합니다.
- API 응답: 조회·로그인은 `{status, code, message, data}`, 등록·수정·사용 여부 변경은 `{status, code, message, data: null}`을 반환합니다. 오류는 `{status, code, message}` 형식입니다. `USER`·`ADMIN` 접근 권한은 Controller의 `@Secured`로 제한합니다. 요청·응답 DTO의 Swagger 설명은 `@Schema`에 작성했습니다.
- 실제 API 프런트: 로그인, 사용자 목록·등록·수정·사용 여부 변경, 개인 설정의 테마 기능입니다. API 기본 경로는 `/api/v1`이며 다른 관리 API의 실제 화면은 아직 연결하지 않았습니다.
- Mock 프로토타입: `/prototype`에서 로그인·백엔드 없이 대시보드, 문의 목록·상세, AI 작업 세션, 지침·프롬프트·카테고리·처리 조건 화면을 탐색할 수 있습니다. 입력값은 브라우저 `localStorage`에만 저장됩니다. 실제 AI·Git·DB·ITSM·터미널은 호출하지 않습니다.
- DB 초기 스키마: `TEAM`, `TEAM_GROUP`, `USER`, `CUSTOMER`, `CUSTOMER_MANAGER`, `PROJECT`, `SETTING_CODE`, `PROJECT_SETTING`, `USER_SETTING`입니다. 설계된 FK와 UNIQUE 제약을 포함하며 기존 DB 볼륨에는 자동 적용되지 않습니다.
- ID 생성: `USER.ID`와 `CUSTOMER.ID`는 Hibernate용 `@Tsid`로 생성하고 `BIGINT`로 저장하며 API에서는 십진 문자열로 전달합니다. `LOGIN_ID`는 기존 로그인 문자열이고, 다른 Entity는 `GeneratedIdEntity`의 기존 `IdGenerator`를 사용합니다. 기존 행의 ID는 변경하지 않습니다.
- 공통 실행 인프라: Compose, Nginx, Swagger, health check. `hr-rag`는 health 전용 선택 프로필이며 기본 실행에서는 제외됩니다.

## 로컬 빌드

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.12.1'
./gradlew.bat :hr-automation:bootJar -x test
cd frontend
npm ci
npm run build
```

2026-12-11에 프런트 `npm run build`, 백엔드 `:hr-automation:bootJar :hr-auth:compileTestJava -x test --offline`이 통과했습니다. 요청에 따라 테스트와 실제 서비스 기동은 수행하지 않았습니다. 백엔드는 설치된 Java 21과 기존 Gradle 사용자 캐시를 사용해 빌드했습니다.

프런트만 확인하려면 `cd frontend`, `npm ci`, `npm run dev`를 실행한 뒤 표시된 주소의 `/prototype`으로 접속합니다(기본 `http://localhost:5173/prototype`). 문의 1001은 분석 전, 1002는 추가 정보 필요, 1003은 완료와 처리 이력 예시입니다. 문의 상세의 작업 실행에서 처리 조건·추가 지시·예상 작업을 선택하고 AI 작업 세션에서 Mock 최초 분석·추가 대화·재분석·해결 실행을 확인할 수 있습니다.

## Docker Compose 실행

Docker Desktop 실행 후 `.env.example`을 `.env`로 복사하고 DB 비밀번호와 `JWT_SECRET_BASE64`를 설정합니다. 암호화 대상 프로젝트 설정값을 저장하려면 `PROJECT_SETTING_KEY_BASE64`에 16·24·32바이트 AES 키의 Base64 값을 지정합니다. PowerShell에서는 `[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))`로 32바이트 키를 생성할 수 있습니다. 키가 없으면 해당 값의 저장 요청을 거절합니다. 비밀값을 Git에 추가하지 마세요.

```powershell
Copy-Item .env.example .env
# .env 편집

docker compose up --build -d
docker compose ps
docker compose logs -f backend
docker compose down
```

프런트 주소는 기본 `http://localhost:8088`, Swagger UI는 `http://localhost:8088/swagger-ui/index.html`입니다. 개발용 DB/API 포트가 필요한 경우 `docker compose -f compose.yml -f compose.dev.yml up --build -d`를 사용합니다. 재빌드는 `docker compose build --no-cache` 후 `docker compose up -d`, 로그는 `docker compose logs -f mariadb backend frontend`로 확인합니다. DB와 파일 볼륨은 `docker compose down` 후에도 남습니다. 신규 DB 볼륨에서만 `schema.sql`이 초기 적용되므로 기존 DB 스키마는 별도 검토가 필요합니다.

## 다음 작업

기존 MariaDB 볼륨은 새 스키마로 자동 변경되지 않으므로 데이터 보존 계획과 마이그레이션을 먼저 정해야 합니다. 이번 작업에서는 빌드만 확인했으며 DB 연결, API 동작, 화면 클릭은 확인하지 않았습니다. 시스템 관리의 별도 연동 관리 메뉴는 보류했고, 프로토타입의 Git·ITSM 설정 위치는 프로젝트 상세로 옮겼습니다. v0.3 개발설계명세는 후속 개발 방향의 참고 자료입니다. 자세한 범위는 [진행 기록](docs/PROGRESS.md)을 참고하세요.
