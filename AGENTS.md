# HR 자동화 플랫폼 작업 지침

## 기본 원칙
- 답변, 분석, 변경 설명은 한국어로 작성한다. 확인된 사실과 추정을 구분한다.
- 기존 `C:\practice\paymentModule\AGENTS.md` 및 소스 구조를 읽기 전용으로 참조한다. 이 문서와 SPECIFICATION.md가 우선한다. 기존 프로젝트의 결제·Ustra 전용 규칙은 가져오지 않는다. 참조 경로가 없으면 현재 문서로 진행한다.
- 초기 개발 지시서의 승인 범위는 추가 확인 없이 구현, 빌드, 테스트까지 계속 진행한다. 분석만 요청한 경우 수정하지 않는다. 범위 밖 변경, 운영 접근, 배포는 별도 승인 필요.
- 기존 미커밋 변경을 보존한다. 생성 산출물 대신 원본을 수정한다. `//!!!`로 시작하는 주석은 사용자가 코드에 남긴 피드백이다. 해당 내용을 실제 코드와 요구사항에 비추어 판단하고 필요한 수정을 수행한다. 반영을 마친 `//!!!` 주석은 제거하며, 그대로 적용할 수 없으면 이유를 사용자에게 설명한다.
- Java 21, Spring Boot 3.x 호환 안정 버전, Gradle multi module. 기존 프로젝트의 버전과 호환성을 확인하여 선택하고 기록한다.
- 여러 모듈이 공통으로 사용하는 외부 의존성과 버전은 루트 `build.gradle`에서 관리한다. 특정 모듈에서만 쓰는 의존성은 해당 모듈에 두고, Swagger UI 같은 실행용 의존성은 실행 모듈에만 둔다.
- 불필요한 상속, 추상화, Setter, DTO 필드를 피한다. Entity 상태 변경은 의미 있는 메서드로 수행한다. 생성자 주입과 final 의존성을 사용한다.
- 업무 Entity를 새로 저장할 때는 생성자 `new` 호출 대신 Lombok `@Builder`와 `Xxx.builder()`를 사용한다. 원본 Entity의 컬럼을 이력 Entity로 복사할 때는 MapStruct 매핑 인터페이스를 사용하고, 이력 고유 ID와 감사값은 매핑에서 제외한다.
- 필드가 많은 내부 전달 DTO와 상세 응답 DTO는 위치가 헷갈리는 긴 생성자 호출 대신 Lombok Builder로 생성한다. 요청 DTO의 Jackson 바인딩과 QueryDSL `Projections.bean`에 필요한 기본 생성자·Setter는 유지한다.
- 설정은 `@ConfigurationProperties`로 관리한다. 응답 DTO 변환은 해당 DTO에 둔다.
- find 접두어는 Spring Data JPA, search는 QueryDSL에 한정한다. 서비스 조회는 단수/복수 명사, 등록 register, 수정 update, 등록·수정 write, 삭제 delete. 업무 메서드 get/set 지양. Enum 고정 속성은 Enum에 둔다.
- 패키지 구조는 기존 PaymentModule의 api/config/data/domain/event/global/schedule 관례를 따르되 필요한 것만 생성한다. 디자인 패턴은 필요할 때만 도입한다. `domain/{기능}`은 Controller·Service·업무 DTO, `data/repository/{기능}`은 Repository, `api/{외부시스템}`은 외부 호출과 전용 DTO·Enum, `config`는 프레임워크 설정, `event`는 이벤트·리스너, `schedule`은 예약 작업, `global`은 여러 기능의 공통 코드에 사용한다.
- 사용자·팀·고객사·프로젝트·담당 그룹처럼 서로 다른 업무 기능은 각 모듈 안에서 `domain/{기능}`과 `data/repository/{기능}`으로 분리한다. 공통 인증 도우미와 모듈 간 계약은 `hr-core/global`에 둔다.
- 문의 상태는 `inquiryStatus`로 명명한다. `INQUIRY.STATUS`는 `RECEIVED`(접수 대기), `IN_PROGRESS`(처리 중), `REJECTED`(반려), `COMPLETED`(답변 완료)만 사용한다. 접수·반려는 공통 상태 변경 동작으로 처리하고 반려 사유는 필수다. 상태 변경은 Entity 메서드로 수행하며 `INQUIRY_HISTORY` 저장과 한 트랜잭션에 묶는다. 최초 AI 분석을 시작한 뒤에는 문의 원문을 수정하지 못한다.
- `INQUIRY_PROCESSOR.STATUS`는 `ANALYZING`(분석 중), `READY`(실행 준비), `RUNNING`(실행 중), `COMPLETED`(작업 완료), `FAILED`(작업 실패)로 문의 상태와 분리한다. 개별 작업 상태도 `INQUIRY_PROCESSOR_TASK.STATUS`로 별도 관리한다. Processor 작업 완료·실패나 AI 실행 상태만으로 문의 상태를 자동 변경하지 않는다. 문의 `COMPLETED`는 답변 완료 시에만 적용한다.
- 문의 등록·가져오기 시 최초 분석을 자동 요청한다. 작업 실행 탭에서 추가 질문으로 재분석을 요청하면 다음 작업 차수를 생성한다. 문의 상세의 작업 차수 목록은 모든 탭에서 공통으로 사용하고, 분석 보고서·실행 정보·처리 결과·답변 초안은 선택한 Processor를 기준으로 각각 조회한다. 답변 초안은 처리 완료 후 생성하며 초안 생성 요청·저장 API는 두지 않는다.
- 처리 조건의 전체 공통 기본값은 고정된 전체 선택 값이다. 기본값 편집 화면과 기본값 저장 API는 만들지 않는다. 새 Processor는 이 기본값으로 시작하고, 이후 체크한 조건 코드만 Processor별로 저장·조회한다. 저장값이 없을 때만 기본값을 적용하며 이전 Processor의 선택값을 다음 차수에 자동 복사하지 않는다.
- 기본 Compose는 MariaDB·단일 Spring Boot·Nginx 프런트만 기동한다. 개발용 포트 공개는 `compose.dev.yml`에 두고, 미구현 외부 연동은 기본 기동 경로에서 제외한다.
- `/prototype`은 로그인·백엔드 없이 전체 업무 흐름을 확인하는 프런트 전용 화면이다. Mock API와 상태는 실제 API 호출 코드와 분리하고, 입력한 예시 변경은 브라우저 로컬 저장소에만 보관한다. 실제 AI 계정·터미널·운영 시스템을 호출하지 않는다.
- 실제 API 화면은 `/prototype`의 화면 구성과 공통 스타일을 기준으로 별도 페이지에 구현한다. 프로토타입 컴포넌트에 실제 API를 직접 연결하거나 Mock 데이터를 실제 화면에 가져오지 않는다. 백엔드가 제공하지 않는 필드와 동작은 임의 데이터로 채우지 않고 미지원 상태를 표시한다.
- 백엔드 업무 DTO는 해당 도메인의 `dto/request`, `dto/response` 패키지에 각각 클래스로 둔다. 요청·응답 어느 쪽도 아닌 내부 전달 DTO는 `dto`에 둔다. 컨트롤러 내부 DTO와 업무 DTO record는 사용하지 않는다.
- 동적 조회 조건은 QueryDSL로 구현한다. `XxxRepository`의 확장 인터페이스는 `XxxRepositoryCustom`, 구현체는 `XxxRepositoryImpl`로 이름 짓는다. `search` 접두어는 이 QueryDSL 구현에만 사용한다.
- QueryDSL 구현체의 `JPAQueryFactory` 필드는 `jpaQueryFactory`, Q 타입은 `private final QXxx xxx = QXxx.xxx;` 필드로 둔다. 동적 검색 조건은 의미 있는 이름의 private `BooleanExpression` 메서드로 분리하고, `jpaQueryFactory` 다음 줄부터 `.selectFrom`, `.where`, `.orderBy`, `.fetch`를 한 줄씩 작성한다.
- QueryDSL 목록 조회를 API 응답으로 사용할 때 Entity를 그대로 반환하지 않는다. 응답 DTO를 직접 투영할 경우 `Projections.bean`을 사용하고, Q 경로명과 DTO 필드명이 같으면 불필요한 `.as(...)`를 쓰지 않는다. `Projections.bean`에 실제 필요한 기본 생성자와 Setter만 응답 DTO에 둔다.
- 프런트엔드는 라우터, API 호출, 데이터 인터페이스, 화면 컴포넌트를 별도 디렉터리로 분리한다. 화면에서 직접 fetch하지 않는다.
- 주석은 짧고 간단하게 쓰되 각 처리 줄의 업무 이유와 처리 조건이 드러나게 작성한다. 모든 Repository 인터페이스와 구현체 상단에 `/** ... */` Javadoc으로 역할과 조회 범위를 설명한다.
- 백엔드 메서드 본문에서는 거의 모든 처리 줄 바로 위에 짧은 이유 주석을 단다. 검증, 권한 판단, 분기, 상태 변경, 저장·조회, 응답 조립·반환에도 각 줄을 작성한 이유를 적는다. 단순히 코드의 동작을 그대로 읽어 주는 설명은 피하고, 연속된 줄이 하나의 업무 이유를 공유할 때만 하나의 주석으로 묶는다. 필드 선언과 자명한 접근자에는 주석을 반복하지 않는다.
- 이 주석 기준은 `hr-auth`의 사용자·인증·팀 기능을 포함한 모든 백엔드 업무 모듈에 동일하게 적용한다. 반환값을 제거하거나 처리 흐름을 바꾸면 관련 주석도 즉시 고치거나 삭제한다.
- Controller는 Repository를 직접 주입하거나 호출하지 않는다. Controller는 요청/응답 처리만 맡고 조회, 권한, 검증, 상태 변경, 트랜잭션은 해당 도메인 Service를 거쳐 수행한다.
- 의존성은 `final` 필드로 선언하고, 단순 생성자 주입은 Lombok `@RequiredArgsConstructor`를 사용한다. 생성자에 별도 검증이나 조립 로직이 필요한 경우에만 명시적 생성자를 둔다.
- 주입 필드는 `service`, `repository` 같은 일반명이 아니라 `customerService`, `projectRepository`처럼 실제 타입의 역할로 이름 짓는다. 단순 조회 한 줄이나 `XxxResponse.from(entity)` 한 줄만 감싼 Service helper는 만들지 않는다. 반환을 없앤 코드에 남은 응답 변환 주석과 불필요한 빈 줄은 함께 제거한다.
- Java 코드의 형식은 읽기 전용 참조인 PaymentModule의 Controller/Service/DTO/Entity 관례를 따른다. Lombok `@Getter`, 필요한 응답 DTO의 `@Builder`, `getXxx()` 접근자, 한 줄에 한 처리문, 문맥별 빈 줄, 여러 줄 Javadoc과 처리 단계 주석을 사용한다. 모든 `if` 분기 시작 전에는 반드시 한 줄을 비운다. 분기 설명 주석이 있으면 빈 줄 다음에 주석을 쓰고 그 바로 아래 `if`를 둔다. 다만 이 프로젝트의 보안·스키마 요구사항은 우선한다.
- Controller에는 Swagger/OpenAPI의 `@Tag`, 각 API 메서드에는 `@Operation`과 주요 `@ApiResponse`를 작성한다. 반환 데이터가 있는 API의 `@ApiResponse`에는 `@Content(schema = @Schema(implementation = XxxResponse.class))`로 응답 DTO를 명시한다. Swagger UI에서 JWT Bearer 인증을 입력할 수 있게 설정한다.
- 요청·응답 DTO의 클래스와 노출 필드에는 `@Schema` 설명을 작성한다. 역할 권한은 `USER`, `ADMIN`만 사용하고 각 Controller API 메서드의 `@Secured`로 제한한다. Service에는 역할 어노테이션을 두지 않는다.
- 조회·로그인처럼 데이터가 필요한 API만 공통 `SuccessResponse.of(data)`로 반환한다. 등록·수정·사용 여부 변경에서 반환값이 필요하지 않으면 Service는 `void`, Controller는 `SuccessResponse.ok()`를 사용한다. 업무·검증·DB 제약 오류는 공통 코드·메시지 응답으로 변환한다.
- 인증은 PaymentModule의 `SecurityConfig`·`JwtProvider`·`JwtFilter`·`CookieUtils` 구조를 참고한다. 로그인은 HttpOnly Access·Refresh 쿠키를 발급하고 갱신은 Refresh 쿠키를 검증해 두 쿠키를 재발급하며, 로그아웃은 쿠키를 만료시킨다. Redis 전용 처리는 가져오지 않는다. Swagger의 Bearer 인증도 허용한다. 인증·인가 실패와 예기치 않은 서버 오류는 상태와 원인을 로그에 남기되 토큰·비밀번호·쿠키 값은 기록하지 않는다.
- API 접근 로그는 요청 메서드·경로·헤더·파라미터와 응답 상태·처리 시간·헤더를 줄바꿈으로 구분해 기록한다. 쿠키·인증 헤더·토큰·비밀번호·인증 코드와 비밀값은 가린다. 업무 예외는 예외 객체를 로거에 전달해 원래 스택을 남기고, 클라이언트 응답은 공통 오류 코드와 안전한 안내 문구를 유지한다.

## 패키지 및 코드 작성
- 클래스명은 `{기능}Controller`, `{기능}Service`, `{Entity}Repository`처럼 역할을 드러낸다. 단건·목록 서비스 조회에는 각각 단수·복수 명사를 사용한다. 재시도·검증·상태 변경 등 별도 의미가 있는 업무 메서드는 그 의미를 이름에 적는다. private 메서드도 수행하는 처리나 판정 대상을 드러내고 모호한 약어를 피한다.
- 업무 요청·응답 DTO 클래스명은 기본적으로 `{대상}Request`, `{대상}Response`로 작성한다. 행위를 구분해야 할 때만 `{대상}{행위}Request`, `{대상}{행위}Response`로 작성한다. 처음에는 행위를 생략할 수 있으며, 이후 같은 대상의 DTO가 추가되어 구분이 필요해지면 행위를 붙인다. 요청 DTO는 `dto/request`, 응답 DTO는 `dto/response`, 요청·응답 어느 쪽도 아닌 내부 전달 DTO는 `dto`에 둔다. Request·Response의 내부 클래스 DTO와 내부에서만 사용하는 DTO에도 같은 명명 기준을 적용한다. 내부 클래스는 해당 Request·Response 파일과 패키지에 둔다.
- Controller는 경로·HTTP 메서드·요청 바인딩·입력 검증·응답 처리만 담당한다. 본문 DTO에는 필요한 경우 `@Valid @RequestBody`, 경로 식별자에는 `@PathVariable`, 선택 조회 조건에는 `@RequestParam`을 사용한다. 인증·권한 선언은 보안 설정과 일치시키고 업무 상태를 직접 변경하지 않는다.
- 조회·검색 조건은 `@RequestParam`으로 받는다. 요청 이름과 Java 파라미터명이 같으면 `name`을 생략하고, 이름이 다르면 명시한다. 경로 변수는 식별자 하나로 단건을 조회할 때만 사용한다. 등록·수정·사용 여부 변경에 필요한 식별자는 요청 DTO 본문에 둔다. Java 컴파일에는 `-parameters`를 적용해 요청 바인딩과 Swagger에 사용할 파라미터명을 보존한다.
- 문의 API URL은 조회 대상과 행위를 구체적으로 드러낸다. 고정 조건 조회에 포괄적인 `/search`를 붙이지 않고, 작업 차수 목록은 `/api/v1/processors/work-no?inquiryId=...`처럼 반환하는 `WORK_NO`에 맞춰 이름 짓는다. 단건 문의 조회는 `/api/v1/inquiries/detail?inquiryId=...`처럼 요청 파라미터를 사용한다. 수정·상태 변경의 식별자는 요청 DTO 본문에 둔다. 경로 변수가 필요한 경우에는 특별한 이유가 없으면 URL 맨 뒤에 둔다. 한 API가 분석·실행·결과·답변 초안을 모두 반환하도록 합치지 않고 화면 책임에 따라 나누며, 동일한 최신·선택 보고서 조회 API를 중복 생성하지 않는다.
- 접수와 반려는 `/api/v1/inquiries/status`의 한 상태 변경 API로 처리한다. 최초 분석, 다음 차수 생성과 재분석 요청, 문제 해결 실행은 `hr-ai`의 실행 API가 소유한다. 재분석 요청 화면은 작업 실행 탭이다. `hr-inquiry`의 작업 차수 조회와 조건 저장은 `processorId`를 기준으로 하되 불필요한 다단계 경로 변수를 만들지 않는다. 자동 생성되는 답변 초안 조회와 실제 처리 결과 조회는 별도 API로 둔다.
- Service는 대상 조회 → 권한·중복·참조 검증 → Entity 업무 메서드 호출 → 저장 → 응답 DTO 변환의 순서가 드러나게 작성한다. 읽기 전용 조회에는 `@Transactional(readOnly = true)`를 사용한다. 변경 트랜잭션은 함께 성공하거나 실패해야 하는 저장 작업을 기준으로 정한다. 외부 통신이 있으면 호출과 DB 트랜잭션의 경계를 업무 요구에 따라 명시한다.
- Entity는 역할을 설명하는 클래스 상단 Javadoc, 보호된 기본 생성자와 필요한 Getter를 둔다. 생성용 Builder 또는 생성자는 실제 생성 경로에 맞춰 선택한다. 필드는 스키마의 테이블·컬럼명, 길이, null 허용 여부와 맞춘다. 모든 Entity 테이블과 컬럼에 의미가 드러나는 한글 DB `COMMENT`를 반드시 작성한다. 현재 Jakarta Persistence 3.1의 `@Table`·`@Column`에는 `comment` 속성이 없으므로 Entity에는 Hibernate `@Comment`를 사용하고, 그 설명을 `schema.sql`의 테이블·컬럼 `COMMENT`와 일치시킨다. 수정 가능한 값은 공개 Setter 대신 업무 의미가 있는 메서드에서 변경하고, 상태 변경 시각은 실제 상태가 달라질 때 갱신한다. 공통 생성·수정 감사 값은 `hr-core`의 BaseEntity에서 관리한다.
- Entity의 FK는 별도 `Long` 필드와 중복 매핑하지 않고 `@ManyToOne(fetch = LAZY)` 연관 객체 하나로 관리한다. 요청에서 받은 ID는 Service에서 대상 Entity를 확인한 뒤 관계에 연결한다. 이미 조회한 Entity의 관련 정보는 연관관계로 읽고 같은 대상을 Repository로 다시 조회하지 않는다. 부모에서 자식 목록을 실제로 탐색할 때만 `@OneToMany`를 추가한다. 모듈 간 활성 사용자 조회 계약은 `User` Entity를 반환하며 ID·소속·권한별 중복 조회 메서드를 만들지 않는다.
- 요청 DTO는 API 단계별로 필요한 필드만 두고 필요한 입력 제약을 필드에 표시한다. 응답 DTO는 노출할 필드만 두고 Entity 변환을 해당 응답 DTO의 변환 메서드에 둔다. `@Getter`를 기본으로 하되 `@Builder`, 생성자, `@Setter`는 생성·직렬화 방식에 실제 필요한 경우에만 사용한다. 목록과 상세의 응답 구조가 같으면 불필요하게 분리하지 않는다.
- 외부 시스템의 요청 DTO는 `api/{외부시스템}/dto/request`, 응답 DTO는 `api/{외부시스템}/dto/response`, 어느 쪽도 아닌 내부 전달 DTO는 `api/{외부시스템}/dto`에 둔다. 업무 DTO와 같은 `{대상}{행위}` 명명 기준을 적용한다. 외부 JSON 역직렬화에 필요한 Setter·기본 생성자·알 수 없는 필드 무시는 외부 응답 DTO에 한해 사용한다. 외부 응답 DTO를 내부 업무 응답으로 그대로 반환하지 않는다.
- Repository의 단건 부재가 정상적인 조회는 `Optional<Entity>`, 목록은 `List` 또는 `Page`로 반환한다. 사용자·프로젝트 등 접근 범위는 조회 조건에 포함하고 페이징과 정렬은 목적에 맞춰 명시한다. 동시 변경을 막는 잠금은 필요한 조회에만 적용한다. 권한 판단과 업무 상태 결정은 Service에서 한다. 동적 조건과 QueryDSL Custom/Impl의 기존 규칙은 유지한다.
- Repository와 QueryDSL 구현체는 DB 조회·저장과 검색 조건 구성만 담당한다. 입력·참조·소속·상태·권한의 업무 검증과 예외 결정은 Service에 둔다. 여러 기능에서 반복되는 검증은 해당 정보를 소유한 도메인의 Service로 모아 재사용한다.
- QueryDSL 페이징 조회는 RepositoryCustom의 한 `search` 메서드 안에서 목록 쿼리와 전체 건수 쿼리, 총 두 쿼리를 실행한다. API 응답용 목록의 반환 타입은 `Page<XxxResponse>`이며 `Projections.bean`으로 필요한 필드만 조회한다. 건수는 `long total = Optional.ofNullable(...fetchOne()).orElse(0L)` 형태로 받는다. 두 쿼리에 같은 검색·접근 범위 조건을 적용하고 건수 쿼리에는 정렬·페이지 제한을 넣지 않는다. `new PageImpl<>(content, pageable, total)`을 반환한다.
- 외부 시스템별 API 클래스에 HTTP 호출을 모으고 URL·인증값은 해당 `@ConfigurationProperties`에서 받는다. HTTP 오류, 응답 본문 오류, 응답을 받지 못한 통신 실패를 구분한다. 외부 오류를 검증한 뒤 내부 업무 예외 또는 결과로 변환하고 인증 헤더·토큰·비밀값은 로그에서 가린다. 재시도·멱등성 정책은 해당 연동 요구사항을 확인한 뒤 정한다.
- 외부 시스템 오류와 내부 업무 오류를 구분한다. ExceptionHandler에서 클라이언트에 전달할 HTTP 상태·오류 코드·안내 문구를 결정하고, 외부 오류 문구가 비어 있으면 정의된 기본 문구를 사용한다. 상태별 표시명·이력 유형·처리 대상 여부처럼 Enum 값에 고정된 속성은 해당 Enum에 둔다.
- 업무 오류는 `BusinessException`을 상속한 의미별 예외 클래스로 발생시킨다. 중복은 `DuplicatedException`과 `ResponseCode.DUPLICATED`, 일반 상태 충돌은 `ConflictException`, 조회 대상 없음은 `DataNotFoundException`을 사용한다. 요청값·인증·권한·서비스 준비 오류도 대응하는 전용 예외를 사용하고 Service에서 `new BusinessException(ResponseCode, ...)`를 직접 만들지 않는다.
- `Optional.orElseThrow`에서 인자 없는 예외 생성자를 넘길 때는 `() -> new DataNotFoundException()` 대신 `DataNotFoundException::new`처럼 생성자 메서드 참조를 사용한다. 예외 메시지나 다른 인자가 필요한 경우에만 람다를 사용한다.
- 비동기 후속 작업이 필요한 경우에만 이벤트와 리스너를 만든다. 리스너는 재전달·중복 실행과 실패 시 유지할 상태를 명시한다. Scheduler는 `@ConfigurationProperties`의 주기·유예시간을 사용한다. 한 건의 실패가 다른 건을 막지 않아야 하면 건별로 예외를 처리한다.
- 비동기 실행기는 업무 기능별 `XxxExecutorConfig`로 나누고, `@Async`에서 참조하는 Bean 이름은 대상 리스너·작업 클래스가 드러나도록 지정한다. 스레드 풀 설정은 해당 기능의 `@ConfigurationProperties`로 관리한다.
- 공개 업무 메서드에는 목적이 드러나는 짧은 Javadoc을 작성한다. 파라미터·반환값에 오해의 여지가 있으면 `@param`·`@return`을 덧붙인다. 메서드 본문의 처리 줄에는 가능한 한 바로 위에 한 문장의 짧은 이유 주석을 작성한다. 한 줄에 한 처리문을 두고 처리 단계 사이를 빈 줄로 구분하며, `if` 앞의 빈 줄은 처리 단계와 관계없이 반드시 둔다.
- 공개 메서드와 private 메서드의 Javadoc은 여러 줄 형식으로 작성하고, 첫 줄은 `문의 등록`, `작업 차수 조회`, `답변 완료`처럼 짧은 작업명으로 적는다. 클래스 Javadoc은 역할 설명을 유지한다.

## 모듈 및 DB
- hr-automation만 실행 모듈, hr-core는 모든 Entity 및 공통 Enum/객체/예외, 나머지는 업무 모듈이다. 사용자·인증 업무 모듈은 `hr-auth`로 명명하고 사용자 관련 Java 패키지와 클래스에는 `member` 대신 `user`를 사용한다. Entity 패키지는 Gradle 모듈 단위가 아니라 서로 밀접한 작은 기능 단위로 `hr-core/src/main/java/com/hr/core/data/model/entity/{기능}` 아래에 나눈다. 예를 들어 `entity.user`에는 사용자 설정과 관련된 `User`, `Team`, `TeamGroup`을 함께 두고, `entity.customer`에는 고객사 설정 관련 Entity를, `entity.project`에는 프로젝트 설정 관련 Entity를 둔다. 개별 Entity마다 하위 패키지를 만들지 않는다. `BaseEntity`처럼 여러 기능에 공통인 Entity 기반 클래스만 `entity` 바로 아래에 둔다. 현재 단일 앱 단계의 Repository는 `hr-core/data/repository/{기능}`에 둔다. 중복 인터페이스의 메서드와 QueryDSL 기능을 보존하고 덮어쓰지 않는다. core는 업무 모듈에 의존하지 않는다. 순환 의존 금지.
- 문의 SQL의 `INQUIRY_CATEGORY`, `INQUIRY`, `INQUIRY_HISTORY`, `INQUIRY_ATTACHMENT`, `COMMUNITY_HISTORY`, `COMMUNITY_ATTACHMENT`, `INQUIRY_PROCESSOR`, `INQUIRY_PROCESSOR_TASK`, `INQUIRY_PROCESSOR_TASK_HISTORY`, `GIT_HISTORY`는 모두 `hr-inquiry` 업무 소유다. 문의·Processor 데이터의 조회·저장 API는 `hr-inquiry`의 `domain/inquiry`, `domain/processor`, `domain/category`에서 제공한다. 공유 Repository는 `hr-core`에 둔다. 최초 분석·재분석·문제 해결 실행 요청 API와 AI 세션·실행 기록은 `hr-ai`가 소유한다. `hr-ai`의 실행 결과가 문의 데이터를 바꿀 때는 `hr-inquiry`의 서비스 계약을 거치고 DB 상태 변경과 이력 저장은 해당 서비스 트랜잭션에서 처리한다. Entity는 기존 규칙대로 `hr-core`에 둔다.
- 실행용 `schema.sql` 기준: 테이블과 컬럼은 대문자 snake_case, BIGINT ID, DATETIME(6), CREATED_BY/UPDATED_BY는 로그인 ID, 모든 컬럼/테이블 한글 COMMENT를 사용한다. `USER`, `CUSTOMER` 외 테이블의 PK는 `AUTO_INCREMENT`로 생성한다. 설계된 DB FK와 UNIQUE 제약을 유지하고 서비스에서도 소속·참조 관계를 검증한다. 명시적 `@Table`·`@Column`으로 실제 명칭을 일치시킨다.
- 모든 Entity의 PK 필드와 테이블 PK 컬럼은 각각 `id`, `ID`로 통일한다. FK 컬럼은 참조 테이블명 뒤에 `_ID`를 붙인다(예: `TEAM_GROUP_ID`, `INQUIRY_CATEGORY_ID`). 같은 테이블을 역할별로 여러 번 참조하거나 자기 자신을 참조하면 역할을 앞에 명시한다(예: `REPLY_USER_ID`, `PARENT_INQUIRY_CATEGORY_ID`). Entity의 FK 필드도 이에 대응하는 camelCase로 이름 짓는다.
- PK 생성은 기존 프로젝트 구현을 먼저 확인해 재사용 가능한 방식 선택. 없다면 충돌 안전한 애플리케이션 생성 방식을 채택하고 문서화한다. 브라우저에 BIGINT 식별자는 문자열로 전달한다.
- `USER.ID`와 `CUSTOMER.ID`는 각 Entity의 PK 필드에 Hibernate용 `@Tsid`를 적용한다. `LOGIN_ID`는 사용자 로그인 문자열이며 PK와 혼동하지 않는다. PK와 참조 ID 타입은 `BIGINT`/`Long`을 유지한다. 다른 Entity는 각 클래스의 `id` 필드에 `@GeneratedValue(strategy = GenerationType.IDENTITY)`를 적용한다.
- 비밀번호는 BCrypt 등 검증된 해시 사용. 비밀값은 환경변수/보안 저장소로 관리하고 응답·로그·Git에 노출하지 않는다. DB schema 자동 파괴/갱신 금지.
- 사용자 등록의 초기 비밀번호는 필수이며 화면에서 확인값의 일치 여부를 검증한다. 최소 길이는 별도로 요구한 경우에만 적용한다.
- Agent 유형별 구현은 `hr-ai`의 `AgentProcessor`와 `AgentProcessorRegistry`로 선택하고 Codex 구현은 `CodexAgentProcessor`로 명명한다. 계정 Entity는 `hr-core/data/model/entity/agent`에 둔다. 로컬 Codex 인증은 사용자·계정별 설정 가능한 홈에서 Device Code로 시작한다. 사용자가 화면에서 인증 완료 확인을 요청할 때 해당 계정의 파일과 CLI 상태를 확인하며 자동 확인 배치는 두지 않는다. 계정 토큰은 `AGENT_ACCOUNT`에 AES-GCM 암호문으로 저장하며 `ACCESS_TOKEN_AT`·`REFRESH_TOKEN_AT`은 각 토큰을 DB에 기록한 일시다. 토큰·계정 홈 경로는 API 응답·SSE·로그에 노출하지 않는다. 실제 대화 세션 실행과 Java OAuth 연동은 별도 작업으로 둔다.
- Codex 계정 인증 완료 직후 사용량과 다음 초기화 일시를 App Server의 `account/rateLimits/read`에서 한 번 조회해 `AGENT_ACCOUNT`에 저장한다. 사용량 조회 오류는 인증 실패로 바꾸지 않으며, 확인하지 못한 값을 임의로 채우지 않는다.

## 검증 및 완료
- 정상/실패/권한/중복 케이스 테스트, 실제 실행 여부 구분. 외부 연동은 기본 mock 또는 로컬 테스트만. 빌드 실패는 원인을 확인해 수정한다.
- 테스트는 변경된 동작의 경계를 검증한다. 저장·트랜잭션이 핵심이면 로컬 테스트 DB로 검증하고 외부 API 호출만 대체한다. BIGINT 식별자의 JSON 문자열 변환처럼 직렬화 경계가 중요하면 실제 사용 중인 Jackson 설정으로 확인한다. 테스트 전용 외부 키나 입력값은 운영 설정에 넣지 않는다.
- 운영 DB/SSH/ITSM/Jenkins, 실제 고객 데이터, 실제 AI 계정 접근 금지. 외부 서비스 호출, 커밋/push/배포는 명시적 승인 없이 금지.
- README에 실행 방법, 환경변수, 구현 상태, 검증 결과, 남은 작업을 갱신한다. 수정 파일과 실제 행 번호를 보고한다. 확인 못한 항목을 명시한다.
- 필요한 파일과 관련 구간만 탐색하고 반복 출력하지 않는다. 작업 중 진행 상태를 docs/PROGRESS.md에 기록하여 다음 세션에서 재개할 수 있게 한다.
