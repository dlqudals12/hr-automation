# HR 자동화 플랫폼 작업 지침

## 기본 원칙
- 답변, 분석, 변경 설명은 한국어로 작성한다. 확인된 사실과 추정을 구분한다.
- 기존 `C:\practice\paymentModule\AGENTS.md` 및 소스 구조를 읽기 전용으로 참조한다. 이 문서와 SPECIFICATION.md가 우선한다. 기존 프로젝트의 결제·Ustra 전용 규칙은 가져오지 않는다. 참조 경로가 없으면 현재 문서로 진행한다.
- 초기 개발 지시서의 승인 범위는 추가 확인 없이 구현, 빌드, 테스트까지 계속 진행한다. 분석만 요청한 경우 수정하지 않는다. 범위 밖 변경, 운영 접근, 배포는 별도 승인 필요.
- 기존 미커밋 변경을 보존한다. `//!!!` 피드백은 반영 후 제거한다. 생성 산출물 대신 원본을 수정한다.
- Java 21, Spring Boot 3.x 호환 안정 버전, Gradle multi module. 기존 프로젝트의 버전과 호환성을 확인하여 선택하고 기록한다.
- 메서드에 짧은 Javadoc, 필요한 처리 단계에 주석, 문맥별 빈 줄. 불필요한 상속, 추상화, Setter, DTO 필드를 피한다. Entity 상태 변경은 의미 있는 메서드로 수행한다. 생성자 주입과 final 의존성을 사용한다.
- 설정은 @ConfigurationProperties로 관리한다. 응답 DTO 변환은 해당 DTO에 둔다. 업무 DTO는 request/response로 구분한다.
- find 접두어는 Spring Data JPA, search는 QueryDSL에 한정한다. 서비스 조회는 단수/복수 명사, 등록 register, 수정 update, 등록·수정 write, 삭제 delete. 업무 메서드 get/set 지양. Enum 고정 속성은 Enum에 둔다.
- 패키지 구조는 기존 PaymentModule의 api/config/data/domain/event/global/schedule 관례를 따르되 필요한 것만 생성한다. 디자인 패턴은 필요할 때만 도입한다.
- 사용자·팀·고객사·프로젝트·담당 그룹처럼 서로 다른 업무 기능은 각 모듈 안에서 `domain/{기능}`과 `data/repository/{기능}`으로 분리한다. 공통 인증 도우미와 모듈 간 계약은 `hr-core/global`에 둔다.
- 문의 상태는 `inquiryStatus`로 명명하고, 명시적 변경은 Entity 메서드로 처리하며 상태 변경과 `inquiry_history` 저장을 한 트랜잭션에 묶는다. AI 실행 상태는 별도로 관리한다.
- 기본 Compose는 MariaDB·단일 Spring Boot·Nginx 프런트만 기동한다. 개발용 포트 공개는 `compose.dev.yml`에 두고, 미구현 외부 연동은 기본 기동 경로에서 제외한다.
- `/prototype`은 로그인·백엔드 없이 전체 업무 흐름을 확인하는 프런트 전용 프로토타입이다. Mock API는 실제 API와 분리하고, 입력한 예시 변경은 브라우저 로컬 저장소에만 보관한다. 실제 AI 계정·터미널·운영 시스템을 호출하지 않는다.
- 백엔드 업무 DTO는 해당 도메인의 `dto/request`, `dto/response` 패키지에 각각 클래스로 둔다. 컨트롤러 내부 DTO와 업무 DTO record는 사용하지 않는다.
- 동적 조회 조건은 QueryDSL로 구현한다. `XxxRepository`의 확장 인터페이스는 `XxxRepositoryCustom`, 구현체는 `XxxRepositoryImpl`로 이름 짓는다. `search` 접두어는 이 QueryDSL 구현에만 사용한다.
- 프런트엔드는 라우터, API 호출, 데이터 인터페이스, 화면 컴포넌트를 별도 디렉터리로 분리한다. 화면에서 직접 fetch하지 않는다.
- 주석은 업무 이유와 처리 조건이 드러나도록 구체적으로 작성한다. 모든 Repository 인터페이스와 구현체 상단에 `/** ... */` Javadoc으로 역할과 조회 범위를 설명한다.
- 백엔드 코드에서는 각 처리 줄의 목적이 보이도록 검증, 권한 판단, 상태 변경, 저장·조회 단계에 상세 주석을 단다. 단순 필드 선언이나 자명한 접근자에는 같은 설명을 반복하지 않는다.
- Controller는 Repository를 직접 주입하거나 호출하지 않는다. Controller는 요청/응답 처리만 맡고 조회, 권한, 검증, 상태 변경, 트랜잭션은 해당 도메인 Service를 거쳐 수행한다.
- 의존성은 `final` 필드로 선언하고, 단순 생성자 주입은 Lombok `@RequiredArgsConstructor`를 사용한다. 생성자에 별도 검증이나 조립 로직이 필요한 경우에만 명시적 생성자를 둔다.
- Java 코드의 형식은 읽기 전용 참조인 PaymentModule의 Controller/Service/DTO/Entity 관례를 따른다. Lombok `@Getter`, 필요한 응답 DTO의 `@Builder`, `getXxx()` 접근자, 한 줄에 한 처리문, 문맥별 빈 줄, 여러 줄 Javadoc과 처리 단계 주석을 사용한다. 다만 이 프로젝트의 보안·스키마 요구사항은 우선한다.
- Controller에는 Swagger/OpenAPI의 `@Tag`, 각 API 메서드에는 `@Operation`과 주요 `@ApiResponse`를 작성한다. Swagger UI에서 JWT Bearer 인증을 입력할 수 있게 설정한다.

## 모듈 및 DB
- hr-automation만 실행 모듈, hr-core는 모든 Entity 및 공통 Enum/객체/예외, 나머지는 업무 모듈이다. 각 업무 모듈의 Repository는 해당 모듈에 둔다. core는 업무 모듈에 의존하지 않는다. 순환 의존 금지.
- hr-schema.sql 기준: 테이블 snake_case, 컬럼 camelCase, BIGINT id (AUTO_INCREMENT 없음), DATETIME(6), createdBy/updatedBy는 로그인 ID, 모든 컬럼/테이블 한글 COMMENT, DB FK 없음. 서비스에서 참조 무결성 검증. 명시적 @Column 또는 naming strategy로 실제 컬럼명 일치.
- PK 생성은 기존 프로젝트 구현을 먼저 확인해 재사용 가능한 방식 선택. 없다면 충돌 안전한 애플리케이션 생성 방식을 채택하고 문서화한다. 브라우저에 BIGINT 식별자는 문자열로 전달한다.
- 비밀번호는 BCrypt 등 검증된 해시 사용. 비밀값은 환경변수/보안 저장소로 관리하고 응답·로그·Git에 노출하지 않는다. DB schema 자동 파괴/갱신 금지.

## 검증 및 완료
- 정상/실패/권한/중복 케이스 테스트, 실제 실행 여부 구분. 외부 연동은 기본 mock 또는 로컬 테스트만. 빌드 실패는 원인을 확인해 수정한다.
- 운영 DB/SSH/ITSM/Jenkins, 실제 고객 데이터, 실제 AI 계정 접근 금지. 외부 서비스 호출, 커밋/push/배포는 명시적 승인 없이 금지.
- README에 실행 방법, 환경변수, 구현 상태, 검증 결과, 남은 작업을 갱신한다. 수정 파일과 실제 행 번호를 보고한다. 확인 못한 항목을 명시한다.
- 필요한 파일과 관련 구간만 탐색하고 반복 출력하지 않는다. 작업 중 진행 상태를 docs/PROGRESS.md에 기록하여 다음 세션에서 재개할 수 있게 한다.
