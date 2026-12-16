export const inquiryStatusLabels = {
  RECEIVED: '접수 대기', IN_PROGRESS: '처리 중', REJECTED: '반려', COMPLETED: '답변 완료'
}

export const processorStatusLabels = {
  ANALYZING: '분석 중', READY: '실행 준비', RUNNING: '실행 중', COMPLETED: '작업 완료', FAILED: '작업 실패'
}

export const conditionOptions = [
  ['source', '소스 수정'], ['routine', 'DB Routine 수정'], ['schema', 'DB Schema 수정'],
  ['data', '데이터 수정'], ['logs', '로그 확인'], ['testData', '테스트 데이터 생성'], ['verify', '검증 수행']
]

export const inquiryScopes = { all: 'ALL', my: 'MY', group: 'GROUP' }
