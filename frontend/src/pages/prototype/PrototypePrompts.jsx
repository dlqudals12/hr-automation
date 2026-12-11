import React, { useState } from 'react'
import { usePrototype } from '../../state/PrototypeContext.jsx'
import { promptTypes, defaultPrompts } from '../../interfaces/prototypeWorkflow.js'
import { PrototypeTitle } from '../../components/PrototypeUi.jsx'
import PrototypeMarkdown from '../../components/PrototypeMarkdown.jsx'

/** AGENTS.md 지침과 별도로 실행 유형별 Mock 프롬프트를 편집한다. */
export default function PrototypePrompts() {
  const { data, setData } = usePrototype()
  const [selected, setSelected] = useState('ANALYZE')
  const [draft, setDraft] = useState((data.prompts?.ANALYZE || defaultPrompts.ANALYZE).text)
  const [preview, setPreview] = useState(false)
  const prompt = data.prompts?.[selected] || defaultPrompts[selected]

  function choose(code) {
    setSelected(code)
    setDraft((data.prompts?.[code] || defaultPrompts[code]).text)
    setPreview(false)
  }

  function save() {
    setData(current => ({ ...current, prompts: { ...current.prompts, [selected]: {
      text: draft, version: (current.prompts?.[selected]?.version || 0) + 1,
      updatedAt: new Date().toLocaleString('sv-SE').slice(0, 16) } } }))
  }

  return <><PrototypeTitle section="AI 관리" parent="AI 컨텍스트 관리" title="프롬프트 설정"
    description="기능별 실행 지시를 관리합니다. 공통 지침 및 보안 정책과 별도입니다." />
    <div className="prototype-instruction-layout"><section className="prototype-section"><h2>작업 유형</h2>
      {promptTypes.map(([code, label]) => <button className={`prototype-instruction-item${selected === code ? ' active' : ''}`}
        key={code} onClick={() => choose(code)}><strong>{label}</strong><small>{code} · v{(data.prompts?.[code] || defaultPrompts[code]).version}</small></button>)}</section>
      <section className="prototype-section"><div className="prototype-section-head"><h2>{promptTypes.find(([code]) => code === selected)?.[1]}</h2>
        <div><button onClick={() => setPreview(value => !value)}>{preview ? '원본 편집' : 'Markdown 미리보기'}</button>
          <button className="primary" onClick={save}>저장</button></div></div>
        <p className="prototype-muted">적용 버전 v{prompt.version} · 최근 수정 {prompt.updatedAt}</p>
        {preview ? <div className="prototype-markdown-preview"><PrototypeMarkdown text={draft} /></div> :
          <textarea className="prototype-code-editor" rows="20" spellCheck="false" value={draft} onChange={event => setDraft(event.target.value)} />}
        <p className="prototype-muted">화면용 Mock 값입니다. 실제 AI 실행이나 보안 정책을 변경하지 않습니다.</p>
      </section></div></>
}
