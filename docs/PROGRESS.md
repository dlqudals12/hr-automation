# 진행 상태

## 완료
- 초기 요구사항과 스키마, 읽기 전용 참조 프로젝트, UI 시안 확인.
- Java 21·Spring Boot 3.5.7·Gradle 다중 모듈과 업무 API, React 기본 화면 구현.
- PaymentModule의 모듈 내부 패키지 관례에 맞춰 user/team/customer/project/group과 Repository를 분리하고 공통 `AuthUtil`을 hr-core로 이동. JWT 필터와 Swagger 설정도 해당 구조로 정리.
- 문의 상태 `inquiryStatus`, 변경 시각, `inquiry_history`, 상태별 QueryDSL 집계, 상세 상태 변경·이력 화면 구현.
- Java multi-stage 이미지, React/Nginx 이미지, 운영·개발 Compose 분리, DB·파일 volume, health check와 실행 순서 구성.
- `/prototype`에 전체 메뉴·접기 가능한 사이드바, 업무 대시보드, 문의 목록·상세·등록, 별도 창 Mock AI 대화방, 고객사·프로젝트·조직·AI 관리·연동 설정 화면을 연결. Mock 데이터와 API를 실제 호출 코드에서 분리.
- 사용자 제공 프런트 지시서와 Jira 화면 참조를 `docs/PROTOTYPE_SPEC.md`, `docs/PROTOTYPE_DESIGN.md`, `docs/prototype-jira-reference.png`로 보관하고 `docs/HANDOFF.md`에 재개 방법 기록.
- GitHub 원격 `https://github.com/dlqudals12/hr-automation.git`을 사용자 요청으로 연결. push 결과는 작업 완료 시 확인.

## 진행 중
- 문의 첨부·AI 대화·가드레일 등 초기 지시서의 미완료 기능.

## 결정
- Java 21, Spring Boot 3.5.7, Gradle 9.3 wrapper 사용. 참조 프로젝트는 Boot 4.1.0/Java 25이므로 요구사항에 맞춰 버전을 조정함.
- 운영 연동과 자동 AI 실행은 제외.
- 기존 문의 DB는 `migration/V2__inquiry_status_history.sql` 수동 적용. JPA는 `validate`; 자동 변경하지 않음.
- hr-rag와 Vector DB는 독립 Compose profile로 비활성화. RAG는 현재 health API만 제공.

## 검증 및 다음 작업
- 전체 Gradle `build` 및 상태 변경 정상/중복/권한 테스트 통과, 프런트 `npm run build` 성공, 기본·개발·선택 profile Compose `config --quiet` 통과.
- Docker Desktop 시작 명령이 설치 레지스트리 경로를 찾지 못해 이미지 빌드·컨테이너 기동·DB 실제 검증은 미실행.
- 로컬 Python 실행기도 접근 불가하여 RAG health API 실행 검증은 미실행.
- 프런트 프로토타입 확장 후 `npm run build` 및 `npm run test:prototype`(39개 경로 서버 렌더링) 통과. 사용자가 화면 확인을 직접 진행하기로 했으며, 이 환경의 브라우저에서 로컬 Vite 주소 접속이 실패해 실제 클릭·시각 검증은 미완료.
- Windows Java attach 파이프 오류는 Mockito agent를 테스트 JVM 시작 시 로드해 해결함.
- 기존 DB에 수동 migration 적용 후 JPA schema 검증, Docker 이미지·서비스 health 확인 필요.
