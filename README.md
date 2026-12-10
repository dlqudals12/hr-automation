# HR 자동화 플랫폼

Java 21·Spring Boot 3.5.7 기반 Gradle 다중 모듈과 React/Vite 화면으로 구성한 내부 업무 플랫폼 초기 구현입니다. 실행 가능한 Spring Boot 애플리케이션은 `hr-automation` 하나입니다. `hr-core`는 Entity·공통 계약·인증 도우미를 제공하고, 업무 코드는 member/customer/inquiry/file 모듈에 둡니다.

소스 저장소: https://github.com/dlqudals12/hr-automation

## Docker Compose 전체 실행

Docker Desktop의 Linux 엔진을 시작한 뒤 프로젝트 루트에서 실행합니다. `.env.example`을 `.env`로 복사하고 `DB_PASSWORD`, `DB_ROOT_PASSWORD`, `JWT_SECRET_BASE64`를 각자 생성한 값으로 바꾸세요. `.env`는 Git에서 제외됩니다. JWT 비밀값은 최소 32바이트 난수를 Base64로 인코딩한 값이어야 합니다. 로컬 관리자 자동 생성은 기본 비활성화입니다. 필요한 경우에만 `compose.dev.yml`의 `local` 프로필과 `LOCAL_ADMIN_ENABLED=true`, 12자 이상의 관리자 비밀번호를 사용합니다.

```powershell
Copy-Item .env.example .env
# .env의 비밀값을 편집합니다.
docker compose up --build -d
docker compose ps
docker compose logs -f backend
docker compose down
```

웹 화면은 기본 `http://localhost:8088`, 프로토타입은 `http://localhost:8088/prototype`, Swagger UI는 `http://localhost:8088/swagger-ui/index.html`입니다. Nginx가 `/api/`를 백엔드로 프록시하며 SSE를 위한 HTTP/1.1·버퍼 해제·긴 읽기 제한 시간을 설정했습니다. 기본 Compose는 DB/API 포트를 호스트에 공개하지 않습니다. DB 및 파일 데이터는 각각 `hr-db`, `hr-files` Docker volume에 보존됩니다. `docker compose down -v`는 이 데이터를 삭제하므로 사용 시 주의하세요.

프런트만 실행해 전체 화면 프로토타입을 검토할 수도 있습니다. 백엔드나 DB는 필요하지 않습니다.

```powershell
cd C:\project\hr-automation\frontend
npm ci
npm run dev
```

표시된 Vite 주소 뒤에 `/prototype`을 붙입니다(기본 `http://localhost:5173/prototype`). 대시보드, 문의 목록·상세·등록, 별도 창 AI 대화방, 고객사·프로젝트, AI 관리와 시스템 관리 메뉴가 연결됩니다. 프로토타입 변경 내용은 이 브라우저의 `localStorage`에만 저장되며, 상단 사용자 메뉴에서 초기화할 수 있습니다. Mock 실행은 실제 CLI·AI·Git·DB·SSH·Jenkins와 연결되지 않습니다.

개발용 DB/API 포트를 호스트에서 써야 할 때만 두 파일을 함께 지정합니다.

```powershell
docker compose -f compose.yml -f compose.dev.yml up --build -d
docker compose -f compose.yml -f compose.dev.yml logs -f
docker compose -f compose.yml -f compose.dev.yml down
```

재빌드는 `docker compose build --no-cache` 후 `docker compose up -d`로 수행합니다. 서비스별 로그는 `docker compose logs -f mariadb backend frontend`로 확인합니다. `docker compose config`로 치환된 설정을 확인할 때 비밀값이 출력될 수 있으므로 결과를 공유하지 마세요. Compose의 health check는 MariaDB, 백엔드 `/health`, Nginx `/health` 순서로 기동을 확인합니다. DB 초기 스키마는 **새 volume의 첫 기동에만** `schema.sql`로 생성됩니다. 기존 DB에는 자동 스키마 변경을 하지 않습니다.

`hr-rag`와 Vector DB는 별도 Compose profile로 기본 기동에서 제외됩니다. 필요할 때 `docker compose --profile rag up -d hr-rag` 또는 `docker compose --profile vector up -d vector-db`로 각각 활성화합니다. 개발용 포트 공개가 필요하면 위 명령에 `-f compose.yml -f compose.dev.yml`을 추가합니다. 현재 RAG 서비스는 `/health`만 제공하며 임베딩·검색·외부 모델 호출은 구현하지 않았습니다. Vector DB는 저장 volume만 준비했고 Java 앱에 연결하지 않았습니다.

## 로컬 개발

Java 21과 Node.js를 준비하고 MariaDB를 실행한 뒤 `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET_BASE64`를 환경변수로 지정합니다. 기본 DB URL은 `jdbc:mariadb://localhost:3307/hr_automation`입니다. 프런트 개발 서버는 `/api`를 localhost:8080으로 프록시합니다.

```powershell
./gradlew :hr-automation:bootRun
cd frontend
npm ci
npm run dev
```

빌드 검증은 `./gradlew build`와 `cd frontend; npm run build; npm run test:prototype`입니다. 프로토타입 검사 스크립트는 39개 메뉴·상세 URL을 렌더링합니다. 이 작업 환경에서는 Java 21을 `C:\Program Files\Java\jdk-21.0.12.1`에서 사용했습니다. 기본 Gradle 사용자 경로의 한글 문자 문제를 피하기 위해 ASCII 경로의 `GRADLE_USER_HOME`을 사용했습니다. Mockito agent는 Gradle 테스트 JVM 시작 단계에 로드하도록 설정했습니다.

## 문의 상태와 DB 변경

`InquiryStatus`는 `RECEIVED`, `ANALYZING`, `ANALYZED`, `RESOLVING`, `VERIFYING`, `RESOLVED`, `COMPLETED`, `ON_HOLD`입니다. 최초 등록은 `RECEIVED`이며 최초 이력도 기록합니다. 상태는 별도 API `PATCH /api/inquiries/{id}/status`에서 변경합니다. 단순 문의는 중간 상태를 건너뛸 수 있습니다. 현재 상태는 `inquiry.inquiryStatus`, 마지막 변경 시각은 `statusChangedAt`, 변경 기록은 `inquiry_history`에 저장됩니다. 내용 수정 API는 상태를 바꾸지 않습니다. 목록의 상태별 건수는 페이지 크기와 관계없이 허용된 고객사 전체에서 계산합니다. AI 실행 상태 및 ITSM 상태 매핑은 이 상태와 연결하지 않았습니다.

기존 DB의 이전 `inquiry.status` 컬럼에는 [수동 마이그레이션](hr-automation/src/main/resources/sql/migration/V2__inquiry_status_history.sql)을 **백업과 스키마 확인 후 한 번만** 적용해야 합니다. 애플리케이션은 JPA `validate`를 사용하므로 기존 DB에 마이그레이션 없이 새 버전을 실행하면 시작되지 않습니다. 이전 레코드의 `statusChangedAt`은 기존 `updatedAt`으로 채우며, 과거 상태 변경 이력은 복원하지 않습니다.

## 구현 상태와 검증

- 구현: 회원·팀·개인 설정, 고객사·프로젝트·담당 그룹 기본 업무, 문의 등록·검색·상세·상태 변경 이력, 로컬 파일 저장·다운로드, JWT 인증, Swagger, 기본 React 화면과 프런트 단독 실행용 전체 업무 `/prototype`.
- 제한: 실제 백엔드의 AI 모듈과 RAG/Vector DB, ITSM·Git·DB·SSH·Jenkins 연동은 기본 실행 경로에서 제외했습니다. 백엔드 문의 첨부와 실제 AI 대화는 아직 완성되지 않았습니다. 프로토타입에서는 화면 검토용 예시를 브라우저에만 저장합니다.
- 확인: 백엔드 전체 `build`와 상태 변경 테스트 통과, 프런트 `npm run build` 성공, 운영·개발·선택 profile Compose `config --quiet` 통과. Docker Desktop 실행 명령이 로컬 설치 레지스트리 경로를 찾지 못해 이미지 빌드·컨테이너 기동·MariaDB 실제 연결은 확인하지 못했습니다. 로컬 Python 실행기도 사용할 수 없어 RAG 프로세스 실행은 확인하지 못했습니다.

작업 재개 항목은 [진행 기록](docs/PROGRESS.md)에 적었습니다.
