import { inquiryStatusLabels, processorStatusLabels } from '../interfaces/inquiryApi.js'

/** 문의와 작업 차수의 코드값을 화면용 이름으로 표시한다. */
export default function InquiryStatusBadge({ status, processor = false }) {
  const label = processor ? processorStatusLabels[status] : inquiryStatusLabels[status]
  return <span className={`badge status-${String(status || '').toLowerCase()}`}>{label || status || '없음'}</span>
}
