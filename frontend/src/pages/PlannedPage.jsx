import React from 'react'
import { useParams } from 'react-router'
import PageHeader from '../components/PageHeader.jsx'

export default function PlannedPage({ title }) {
  const { feature } = useParams()
  const label = title || feature || '기능'
  return <><PageHeader section="AI 관리" title={label} description="후속 개발 범위입니다." />
    <section className="panel"><p className="empty">이 기능은 준비 중입니다. 실제 AI 엔진은 연결되지 않았습니다.</p></section></>
}
