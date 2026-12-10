/** @typedef {{id:string, customerId:string, projectId:string|null, title:string, content:string, inquiryStatus:string, statusChangedAt:string, sourceType:string, receivedAt:string}} Inquiry */
/** @typedef {{scope:'ALL'|'MY'|'GROUP', page:number, keyword:string, inquiryStatus:string}} InquiryQuery */

export const statuses = ['RECEIVED', 'ANALYZING', 'ANALYZED', 'RESOLVING', 'VERIFYING', 'RESOLVED', 'COMPLETED', 'ON_HOLD']
export const statusLabels = { RECEIVED: '접수', ANALYZING: '분석 중', ANALYZED: '분석 완료', RESOLVING: '처리 중', VERIFYING: '검증 중', RESOLVED: '해결', COMPLETED: '완료', ON_HOLD: '보류' }
export const statusClass = status => `badge status-${status?.toLowerCase() || 'unknown'}`
export const scopes = { all: 'ALL', my: 'MY', group: 'GROUP' }

export function inquiryPayload(fields) {
  return {
    customerId: fields.get('customerId'),
    projectId: fields.get('projectId') || null,
    assigneeId: null,
    sourceType: fields.get('sourceType'),
    externalId: null,
    title: fields.get('title'),
    content: fields.get('content')
  }
}
