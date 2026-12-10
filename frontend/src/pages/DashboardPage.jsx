import React from 'react'
import { Link } from 'react-router'
import PageHeader from '../components/PageHeader.jsx'

export default function DashboardPage() {
  return <><PageHeader title="대시보드" description="담당 업무로 이동합니다." />
    <section className="panel"><h2>바로가기</h2><p><Link to="/inquiries/my">내 문의 확인</Link></p>
      <p><Link to="/inquiries/group">그룹 문의 확인</Link></p></section></>
}
