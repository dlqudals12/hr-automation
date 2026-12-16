import { useLocation } from 'react-router'
import PageHeader from '../components/PageHeader.jsx'
import { menuItems } from '../interfaces/navigation.js'

export default function PendingFeaturePage() {
  const { pathname } = useLocation()
  const item = menuItems.find(entry => entry.path === pathname)
  const title = item?.label || '화면 준비 중'
  return <><PageHeader section={item?.section || 'HR 운영'} title={title}
    description="이 기능은 아직 API가 준비되지 않았습니다." />
    <section className="prototype-section"><p className="empty">{title} 기능은 현재 연동할 API가 없습니다.</p></section></>
}
