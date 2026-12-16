import React, { useState } from 'react'
import { analysisStatusLabels, reportSections } from '../interfaces/prototypeWorkflow.js'
import PrototypeMarkdown from './PrototypeMarkdown.jsx'

/** 최초 분석과 재분석을 같은 순서와 표시 방식으로 보여준다. */
export default function PrototypeAnalysisReport({ reports = [], selectedVersion, onSelectVersion }) {
  const [localVersion, setLocalVersion] = useState(null)
  if (!reports.length) return <div className="prototype-empty">분석 전 문의입니다. AI 작업 세션에서 최초 분석을 시작할 수 있습니다.</div>

  const latest = reports[reports.length - 1]
  const report = reports.find(item => item.version === (selectedVersion ?? localVersion)) || latest

  return <div className="prototype-report">
    <div className="prototype-report-meta"><span className="badge">{analysisStatusLabels[report.status] || report.status}</span>
      <strong>분석 v{report.version}</strong><time>{report.analyzedAt}</time>
      <label>분석 이력 <select aria-label="분석 이력" value={report.version}
        onChange={event => onSelectVersion ? onSelectVersion(Number(event.target.value)) : setLocalVersion(Number(event.target.value))}>
        {reports.slice().reverse().map(item => <option key={item.version} value={item.version}>v{item.version} · {item.analyzedAt}</option>)}
      </select></label></div>
    <div className="prototype-info-note">화면 검토용 Mock 보고서입니다. 실제 AI 분석이나 소스·DB 조회 결과가 아닙니다.</div>
    {reportSections.map(([key, label], index) => <section className="prototype-report-section" key={key}>
      <h3>{index + 1}. {label}</h3>
      {key === 'tasks' ? report.tasks?.length ? <ul className="prototype-report-tasks">{report.tasks.map(item =>
        <li key={item.taskId}><strong>[{item.type}]</strong> {item.description}</li>)}</ul> : <p>예상 작업 없음</p> :
        <PrototypeMarkdown text={String(report[key] || '없음')} />}
    </section>)}
  </div>
}
