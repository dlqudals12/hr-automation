import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router'
import { inquiryDetailPath } from '../router/inquiryRoutes.js'
import { inquiryApi } from '../api/inquiry.js'
import { WorkEmpty, WorkStatus, WorkTitle } from '../components/WorkUi.jsx'
import { inquiryStatusLabels } from '../interfaces/inquiryApi.js'
import { useAuth } from '../state/AuthContext.jsx'

/** 실제 문의 건수와 미리보기를 프로토타입 대시보드 레이아웃에 표시한다. */
export default function InquiryDashboardPage() {
  const { token, user } = useAuth()
  const { data, isPending, error } = useQuery({
    queryKey: ['inquiry-dashboard', user?.id], queryFn: () => inquiryApi.dashboard(token)
  })
  const projects = useQuery({ queryKey: ['projects', user?.id], queryFn: () => inquiryApi.projects(token) })
  const customers = useQuery({ queryKey: ['customers', user?.id], queryFn: () => inquiryApi.customers(token) })
  const previews = [
    ['내 미처리 문의', data?.myPendingInquiries || [], 'my'],
    ['그룹 미처리 문의', data?.groupPendingInquiries || [], 'group'],
    ['최근 접수 문의', data?.recentInquiries || [], 'all']
  ]

  return <><WorkTitle section="HR 운영" title="업무 대시보드" description="오늘 처리할 문의와 AI 작업을 확인합니다."
    actions={<Link className="prototype-button primary" to="/inquiries/my">내 문의로 이동</Link>} />
    {error && <p className="error" role="alert">{error.message}</p>}
    {isPending ? <WorkEmpty>대시보드를 불러오는 중입니다.</WorkEmpty> : <>
      <div className="prototype-summary">{Object.entries(inquiryStatusLabels).map(([status, label]) =>
        <div key={status}><span>{label}</span><strong>{data?.statusCounts?.[status] ?? 0}</strong></div>)}</div>
      <div className="prototype-dashboard-grid">{previews.map(([title, rows, scope]) => <section className="prototype-section" key={scope}>
        <div className="prototype-section-head"><h2>{title}</h2><Link to={`/inquiries/${scope}`}>전체 보기 ›</Link></div>
        {rows.length ? <table><thead><tr><th>번호</th><th>문의 제목</th><th>고객사</th><th>상태</th></tr></thead>
          <tbody>{rows.map(item => {
            const project = (projects.data || []).find(value => String(value.id) === String(item.projectId))
            const customer = (customers.data || []).find(value => String(value.id) === String(item.customerId))
            return <tr key={item.id}><td>{item.id}</td>
              <td><Link to={inquiryDetailPath(item.id)} state={{ inquiryListScope: scope }}>{item.title}</Link></td><td>{customer?.customerName || '-'}</td>
              <td><WorkStatus value={item.inquiryStatus} /></td></tr>
          })}</tbody></table> : <WorkEmpty />}</section>)}</div>
      <div className="prototype-dashboard-grid"><section className="prototype-section"><div className="prototype-section-head"><h2>현재 AI 실행 중인 작업</h2></div>
        <WorkEmpty>AI 실행 조회 API 연결 전입니다.</WorkEmpty></section>
        <section className="prototype-section"><div className="prototype-section-head"><h2>최근 완료 작업</h2></div>
          <WorkEmpty>AI 실행 이력 조회 API 연결 전입니다.</WorkEmpty></section></div>
    </>}
  </>
}
