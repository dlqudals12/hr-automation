/** @typedef {{id:string, customerId:string, projectId:string|null, title:string, content:string, inquiryStatus:string, statusChangedAt:string, sourceType:string, receivedAt:string}} Inquiry */
/** @typedef {{scope:'ALL'|'MY'|'GROUP', page:number, keyword:string, inquiryStatus:string}} InquiryQuery */

export const statuses = ['RECEIVED', 'IN_PROGRESS', 'REJECTED', 'COMPLETED']
export const statusLabels = { RECEIVED: '접수 대기', IN_PROGRESS: '처리 중', REJECTED: '반려', COMPLETED: '답변 완료' }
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
