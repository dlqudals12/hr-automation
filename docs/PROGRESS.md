# 진행 상태

## 2026-12-11 사용자·고객사 PK의 TSID 적용

- `USER.ID`와 `CUSTOMER.ID`의 PK 필드에 Hibernate용 `@Tsid`를 적용했다. 공통 `BaseEntity`는 감사 정보만 관리하고, 다른 Entity는 `GeneratedIdEntity`에서 기존 `IdGenerator`를 사용한다. `LOGIN_ID`, FK 컬럼 타입, 기존 행의 ID는 변경하지 않았다.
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
