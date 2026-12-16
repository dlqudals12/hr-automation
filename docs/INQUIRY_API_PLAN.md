# 문의 화면 API 연결안

> 아래는 초기 설계 기록이다. 2026-12-14 기준 구현 경로와 미구현 기능은 [README](../README.md)의 "문의 API" 항목을 따른다. 이 문서의 과거 URL 가안은 현재 API 계약으로 사용하지 않는다.

## 현재 모듈 경계

| 모듈 | API 책임 | 구현 상태 |
| --- | --- | --- |
| `hr-inquiry` | 문의·카테고리·Processor 데이터 조회, 문의 상태·답변·처리 조건 저장 | 기본 API 구현 |
| `hr-ai` | 최초 분석 요청, 추가 질문을 동반한 재분석 및 다음 차수 생성, 문제 해결 실행, AI 작업 세션 | AI 모델 설계 후 구현 |

최초 분석은 문의 등록·가져오기 흐름에서 자동으로 `hr-ai`에 요청한다. `hr-ai`는 실행을 조율하고, 문의·Processor 변경은 `hr-inquiry`의 서비스 계약을 통해 처리한다. AI 호출 중 DB 트랜잭션을 유지하지 않는다. `/api/v1/processors/reanalyze` 같은 실행 경로는 더 이상 `hr-inquiry`에 추가하지 않는다. 실제 `hr-ai` URL과 요청·응답은 AI 모델 설계 시 확정한다.

2026-12-14 기준 제안이다. 현재 `hr-inquiry`의 Controller·Service·Repository는 구현되지 않았으며, 아래 경로는 확정된 API가 아니다. `/prototype`은 계속 Mock 데이터로 동작한다.

## 모듈 소유권

- 제공받은 문의 SQL의 `INQUIRY_CATEGORY`, `INQUIRY`, `INQUIRY_HISTORY`, `INQUIRY_ATTACHMENT`, `COMMUNITY_HISTORY`, `COMMUNITY_ATTACHMENT`, `INQUIRY_PROCESSOR`, `INQUIRY_PROCESSOR_TASK`, `INQUIRY_PROCESSOR_TASK_HISTORY`, `GIT_HISTORY`는 모두 `hr-inquiry` 소유다. Processor와 개별 작업의 Controller·Service·Repository도 `hr-inquiry`에 둔다.
- 문의·Processor 데이터의 조회·변경 경로는 `hr-inquiry`가 제공한다. 최초 분석·재분석·문제 해결 실행 요청 경로는 `hr-ai`가 제공한다. AI 호출 동안 DB 트랜잭션을 유지하지 않는다.
- AI 대화 세션·메시지·실행 기록의 저장 모델은 아직 SQL에 없다. 화면의 AI 실행 상태는 추후 `hr-ai` 실행 기록에서 가져온다. `INQUIRY_PROCESSOR.STATUS`는 작업 차수 상태이며 AI 실행 상태를 대신하지 않는다.
- 고객사·프로젝트·사용자 선택은 기존 모듈 API를 사용하고, 파일 메타데이터·다운로드는 `hr-file` 설계 후 연결한다.

## 공통 기준

- 기본 경로는 `/api/v1`, 로그인 사용자의 권한은 Controller의 `@Secured`와 Service의 데이터 접근 범위 검사로 처리한다.
- `MY`는 현재 사용자, `GROUP`은 현재 사용자의 담당 그룹, `ALL`은 허용된 전체 범위다. 요청의 사용자 ID만 믿고 조회 범위를 정하지 않는다.
- 문의·이력·카테고리 관리 목록은 `page`(0부터 시작), `size`, `sort`를 받아 QueryDSL 동적 조건으로 페이징한다. RepositoryCustom 인터페이스는 `Page<Entity>`를 반환한다. 구현체의 **하나의 `search` 메서드 안에서** 목록 쿼리와 전체 건수 `long` 쿼리, 총 두 쿼리를 실행하고 `new PageImpl<>(content, pageable, total)`을 반환한다. 두 쿼리에 같은 검색·권한 조건을 적용하고, 건수 쿼리에는 페이지 제한과 정렬을 적용하지 않는다. 응답의 `data`에는 `content`, `page`, `size`, `totalElements`, `totalPages`를 포함한다. `BIGINT` 식별자는 JSON 문자열로 주고받는다.
- 등록 후 상세 화면 이동에 필요한 문의 ID만 응답한다. 수정·상태 변경처럼 반환 데이터가 필요 없는 API는 `SuccessResponse.ok()`를 사용한다.
- 문의 상태 변경과 `INQUIRY_HISTORY` 기록은 같은 트랜잭션에서 처리한다. 상태 변경 일시는 이력의 `CREATED_AT`에서 조회한다.
- 문의 상태는 `RECEIVED`(접수 대기), `IN_PROGRESS`(처리 중), `REJECTED`(반려), `COMPLETED`(답변 완료)만 사용한다. 등록 시 `RECEIVED`, 접수 시 `IN_PROGRESS`, 반려 시 `REJECTED`, 최종 답변 확정 시 `COMPLETED`로 변경한다. 작업 차수의 분석·실행·실패·완료는 문의 상태를 바꾸지 않는다.
- 최초 AI 분석을 시작한 뒤에는 문의 원문을 수정하지 못한다. 반려 사유는 `INQUIRY_HISTORY.DESCRIPTION`에 기록한다. Processor 상태는 `ANALYZING`, `READY`, `RUNNING`, `COMPLETED`, `FAILED`로 문의 상태와 독립적으로 관리한다.

## 업무 대시보드

문의 상태별 건수와 내 문의·그룹 문의·최근 접수 목록을 한 응답으로 보여준다. 대시보드 전용 조회가 각각의 목록에 필요한 접근 범위와 건수 제한을 서버에서 적용한다.

| API | 화면에서 사용하는 방법 | 범위 |
| --- | --- | --- |
| `GET /api/v1/inquiries/dashboard` | 상단 상태별 건수, 내 미처리 문의, 그룹 미처리 문의, 최근 접수 문의를 한 번에 표시 | 먼저 |

응답은 `statusCounts`, `myPendingInquiries`, `groupPendingInquiries`, `recentInquiries`로 구성한다. `statusCounts`는 상태별 집계값이며, 세 목록은 대시보드 미리보기 건수만 담고 전체 보기를 누르면 페이징된 문의 목록으로 이동한다. 사용자·담당 그룹 범위는 로그인 정보로 결정한다. AI 실행 중 작업과 최근 AI 작업 카드는 `hr-ai` 실행 모델이 정해진 뒤 이 응답에 포함할지 별도 AI 조회로 둘지 정한다.

## 문의 관리: 전체·내·그룹 문의

세 메뉴는 동일한 목록 API에 `scope=ALL|MY|GROUP`을 전달한다. 검색 조건은 고객사 ID, 프로젝트 ID, 카테고리 ID, 문의 상태, 접수 경로, 담당 사용자 ID, 접수일 범위, 번호·제목 검색어다. 화면의 ‘총 N건’은 목록 응답의 `totalElements`를 사용하며 페이지 이동에는 `page`·`size`를 전달한다.

| API | 화면에서 사용하는 방법 | 범위 |
| --- | --- | --- |
| `GET /api/v1/inquiries?scope=ALL&page=0&size=10&sort=createdAt,desc` | 검색·초기화·페이지 이동·새로고침 시 `content`와 `totalElements`를 함께 갱신 | 먼저 |
| `POST /api/v1/inquiries` | 문의 등록 후 응답 ID로 상세 화면 이동. 최초 상태 `RECEIVED` 및 접수 이력 저장 | 먼저 |
| 기존 `GET /api/v1/customers`, `GET /api/v1/projects`, `GET /api/v1/users` | 고객사·프로젝트·담당자 선택과 검색 조건 표시 | 기존 API 재사용 |
| `GET /api/v1/inquiry-categories/options?keyword=...` | 문의 등록·검색의 활성 카테고리 선택. 검색어에 맞는 제한된 후보만 반환 | 먼저 |

첨부파일 업로드·연결은 `FILE` 테이블과 `hr-file` API가 없으므로 다음 단계로 둔다. AI 분석 일괄 시작 버튼도 `hr-ai`에서 실행 API를 설계할 때 연결한다.

## 문의 상세: 문의 정보

| API | 화면에서 사용하는 방법 | 범위 |
| --- | --- | --- |
| `GET /api/v1/inquiries/{inquiryId}` | 제목·내용·고객사·프로젝트·카테고리·담당자·상태·접수 일시 표시 | 먼저 |
| `PUT /api/v1/inquiries/{inquiryId}` | 최초 AI 분석 시작 전 문의의 제목·내용·카테고리·담당자 수정. Service에서 수정 가능 여부 재검증 | 먼저 |
| `POST /api/v1/inquiries/{inquiryId}/accept` | 접수 대기 문의를 접수하여 `IN_PROGRESS`로 변경하고 이력 저장 | 먼저 |
| `POST /api/v1/inquiries/{inquiryId}/reject` | 접수 대기 문의를 필수 반려 사유와 함께 `REJECTED`로 변경하고 이력 저장 | 먼저 |

문의 첨부파일 목록·추가는 `hr-file` 설계 후 연결한다. 기존 `INQUIRY_ATTACHMENT.FILE_ID`만으로는 파일 메타데이터와 다운로드를 제공할 수 없다.

## 문의 상세: 분석 결과

다음 경로는 화면 연결을 위한 **가안**이다. 분석 보고서의 원본과 버전 이력은 `hr-ai` 메시지 모델을 설계할 때 확정한다.

| API 가안 | 화면에서 사용하는 방법 | 범위 |
| --- | --- | --- |
| `GET /api/v1/inquiries/{inquiryId}/analyses/latest` | 분석 상태·버전·일시와 최신 8개 항목 보고서 표시 | AI 설계 후 |
| `GET /api/v1/inquiries/{inquiryId}/analyses?page=0&size=10` | 분석 이력 선택 목록을 페이징 조회 | AI 설계 후 |
| `GET /api/v1/inquiries/{inquiryId}/analyses/{analysisId}` | 선택한 이전 분석 보고서 표시 | AI 설계 후 |
| `POST /api/v1/inquiries/{inquiryId}/analyses` | AI 작업 세션에서 최초 분석·재분석 요청. 요청에 실행 유형을 구분 | AI 설계 후 |

분석 결과 탭에는 작업 차수마다 참조한 분석 버전을 표시한다. 차수를 선택하면 해당 버전의 보고서를 열고, 작업 실행 탭에서도 적용 보고서로 이동한다. Processor가 참조하는 분석 ID 또는 버전의 저장 계약은 AI 모델 설계에서 확정한다.

## 문의 상세: 작업 실행

화면은 현재 적용된 분석 결과의 Processor와 예상 작업을 조회한다. 작업 실패·완료 후 답변 전에는 `WORK_NO`가 증가하는 새 Processor를 만들 수 있다. 이전 Processor와 작업 결과는 유지한다. 조건·선택 저장은 문의 데이터 변경이며, 실제 실행과 진행 이벤트는 AI 모델 설계 후 구현한다.

| API 가안 | 화면에서 사용하는 방법 | 범위 |
| --- | --- | --- |
| `GET /api/v1/inquiries/{inquiryId}/processors/latest` | 처리 조건·추가 작업 지시·예상 작업·작업별 상태·수행 시간 표시 | Processor 데이터 확정 후 |
| `GET /api/v1/inquiries/{inquiryId}/processors?page=0&size=20` | 작업 실행 탭의 차수 선택과 처리 결과 탭의 전체 차수 내역 표시 | Processor 데이터 확정 후 |
| `GET /api/v1/inquiries/{inquiryId}/processors/{processorId}` | 선택한 작업 차수의 예상 작업·작업별 상태 조회 | Processor 데이터 확정 후 |
| `POST /api/v1/inquiries/{inquiryId}/processors` | 실패·완료 후 답변 전 필수 추가 질문을 받아 다음 작업 차수를 생성하고 재분석을 요청. Processor ID·`WORK_NO`·분석 실행 ID 반환 | Processor 저장은 `hr-inquiry`, AI 연동은 후속 설계 |
| `PUT /api/v1/inquiries/{inquiryId}/processors/{processorId}/conditions` | 처리 조건과 추가 작업 지시 저장 | Processor 데이터 확정 후 |
| `PUT /api/v1/inquiries/{inquiryId}/processors/{processorId}/tasks/selection` | 예상 작업 선택과 정렬 순서 저장 | 작업 데이터 확정 후 |
| `POST /api/v1/inquiries/{inquiryId}/processors/{processorId}/executions` | 해당 작업 차수의 문제 해결 실행 요청. 실행 ID 반환 | AI 설계 후 |
| `GET /api/v1/inquiries/{inquiryId}/processors/{processorId}/executions/{executionId}` | 팝업 재오픈·SSE 재연결 시 저장된 최신 실행 상태 조회 | AI 설계 후 |

진행 중에는 화면에서 조건·작업 선택을 잠그고 중복 실행을 막는다. 종료된 작업의 조건·선택도 새 작업을 생성하기 전까지 잠근다. 서버는 답변 완료 여부와 상태 전이, 중복 요청을 검증한다. 작업 실행 탭에는 진행률·작업별 상태·수행 시간·실패 원인과 처리 결과 탭으로 이동하는 버튼을 표시한다. 상세 수행 결과는 처리 결과 탭에서 조회한다.

추가 질문은 다음 차수 생성 시 필수로 입력받는다. API는 새 Processor를 저장하고 재분석을 요청한 뒤 응답한다. 화면은 즉시 분석 결과 탭으로 이동해 분석 중 상태를 표시한다. 재분석 보고서는 `AGENT_EXECUTION.INQUIRY_PROCESSOR_ID`로 연결된 `AGENT_SESSION_MESSAGE`에 새 메시지로 저장하며, 이전 보고서를 보존한다. 기존 `INQUIRY_PROCESSOR.CONTENT`는 추가 작업 지시이므로 질문 저장 위치와 실패 시 재시도·복구 방식은 AI 세션 모델 설계에서 별도로 정한다. 작업 차수는 참조 분석 버전과 함께 보여주며, 과거 차수의 조건과 선택은 읽기 전용으로 표시한다.

## 문의 상세: 처리 결과

| API 가안 | 화면에서 사용하는 방법 | 범위 |
| --- | --- | --- |
| `GET /api/v1/inquiries/{inquiryId}/processors/{processorId}/result` | 선택한 작업 차수의 실제 수행 작업, 변경 파일·DB 객체, 검증 결과, 실패·미처리 사항 표시 | AI 결과 계약 후 |

처리 결과 탭에서는 모든 작업 차수를 최신순으로 펼쳐 보고, 차수 안에서 개별 작업의 상태·수행 시간·결과를 확인한다. 현재 `INQUIRY_PROCESSOR.RESULT_CONTENT`와 작업 이력만으로 프로토타입의 모든 구조화된 결과 항목을 바로 제공할 수 있는지 AI 결과 모델에서 확인한다.

## 문의 상세: 처리 이력

| API | 화면에서 사용하는 방법 | 범위 |
| --- | --- | --- |
| `GET /api/v1/inquiries/{inquiryId}/history?page=0&size=20` | 접수·상태 변경·수동 수정 이력을 `totalElements`와 함께 최신순으로 표시 | 먼저 |

AI 분석·실행 단계와 작업별 이력은 해당 기능이 기록을 생성하기 시작하면 같은 화면에 합쳐 표시한다. 이력은 `CREATED_AT`, 동시각이면 ID로 정렬한다.

| API 가안 | 화면에서 사용하는 방법 | 범위 |
| --- | --- | --- |
| `GET /api/v1/inquiries/{inquiryId}/processors/{processorId}/tasks/{taskId}/history?page=0&size=20` | 선택한 작업의 시작·완료·실패 및 재실행 이력 표시 | 작업 데이터 확정 후 |

## 문의 상세: 답변

현재 문의 상세 조회의 `replyContent`는 최종 답변용이다. 초안 저장은 스키마를 정한 뒤 다음 경로로 연결한다.

| API 가안 | 화면에서 사용하는 방법 | 범위 |
| --- | --- | --- |
| `PUT /api/v1/inquiries/{inquiryId}/reply-draft` | 담당자가 입력한 답변 초안 저장 | 초안 저장 구조 결정 후 |
| `POST /api/v1/inquiries/{inquiryId}/reply` | 검토된 최종 답변 확정·답변 일시 기록 후 `COMPLETED`로 변경 | 답변 업무 흐름 결정 후 |
| `POST /api/v1/inquiries/{inquiryId}/reply-suggestions` | AI 답변 초안 생성 요청 | AI 설계 후 |

ITSM 전송은 이 확정 API와 분리해 외부 연동 설계 때 정한다.

## 문의 상세에서 여는 AI 작업 세션 팝업

팝업은 열 때 저장된 최신 세션·메시지를 조회한다. 새 메시지는 커서로 증분 조회하고 일시적인 진행 메시지는 SSE로 받는다.

| API 가안 | 화면에서 사용하는 방법 | 범위 |
| --- | --- | --- |
| `GET /api/v1/inquiries/{inquiryId}/ai-sessions/current` | 문의에 연결된 현재 작업 세션과 실행 상태 조회 | AI 설계 후 |
| `GET /api/v1/ai-sessions/{sessionId}/messages?afterId=...&size=...` | 기존 대화 로드 및 새 메시지 증분 조회 | AI 설계 후 |
| `POST /api/v1/ai-sessions/{sessionId}/messages` | 담당자 추가 대화·직접 작업 지시 전달 | AI 설계 후 |
| `GET /api/v1/ai-sessions/{sessionId}/events` | 임시 진행 메시지와 저장 데이터 Refresh 이벤트 수신 | AI 설계 후 |

세션·메시지·실행 경로는 `hr-ai`의 Entity와 권한 경계를 정한 뒤 확정한다. 문의·프로젝트 접근 권한은 세션 조회와 메시지 전송에도 적용한다.

## AI 관리: 문의 카테고리 관리

현재 메뉴 위치는 유지하되, 데이터와 API의 소유 모듈은 `hr-inquiry`다.

| API | 화면에서 사용하는 방법 | 범위 |
| --- | --- | --- |
| `GET /api/v1/inquiry-categories?page=0&size=20` | 관리 목록과 전체 건수를 페이징해 표시 | 먼저 |
| `POST /api/v1/inquiry-categories` | 카테고리 등록 | 먼저 |
| `PUT /api/v1/inquiry-categories/{categoryId}` | 이름·설명·상위 카테고리·정렬 순서 수정 | 먼저 |
| `PATCH /api/v1/inquiry-categories/{categoryId}/use` | 활성·비활성 전환 | 먼저 |

등록·수정·사용 여부 변경은 `ADMIN`만 허용한다. 조회는 `USER`, `ADMIN`이 사용한다. 카테고리 목록에는 비활성 항목까지 볼지 결정할 수 있도록 `useYn` 조회 조건을 둔다.

## API 구현 전에 정할 스키마 차이

1. 프로토타입의 **답변 초안 저장**은 현재 `INQUIRY.REPLY_CONTENT`의 ‘최종 답변 내용’ 의미와 다르다. 초안 컬럼 또는 별도 초안 저장 구조를 정하기 전에는 실제 초안 API를 만들지 않는다.
2. 작업 실행 화면은 **작업 유형**을 표시하지만 `INQUIRY_PROCESSOR_TASK`에는 `TASK_TYPE` 컬럼이 없다. 작업 API 전에 컬럼 또는 저장 형태를 정해야 한다.
3. `FILE` 테이블과 API가 없으므로 첨부파일 API는 이번 문의 기본 기능 범위에 넣지 않는다.
4. AI 분석 버전·대화 이력과 실제 실행 API는 `hr-ai` 설계에서 정한다. 현재 `INQUIRY_PROCESSOR`만으로 분석 이력 전체를 제공한다고 간주하지 않는다.
