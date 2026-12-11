import React, { useEffect, useState } from 'react'
import { usePrototype } from '../../state/PrototypeContext.jsx'
import { PrototypeTitle, PrototypeEmpty } from '../../components/PrototypeUi.jsx'
import PrototypeMarkdown from '../../components/PrototypeMarkdown.jsx'

const scopes = {
  company: { title: '공통 지침 관리', ownerType: 'COMPANY', scopeType: 'GLOBAL' },
  'company-project': { title: '공통 프로젝트 지침 관리', ownerType: 'COMPANY', scopeType: 'PROJECT' },
  personal: { title: '개인 지침 관리', ownerType: 'PERSONAL', scopeType: 'GLOBAL' },
  'personal-project': { title: '개인 프로젝트 지침 관리', ownerType: 'PERSONAL', scopeType: 'PROJECT' }
}
const stamp = () => new Date().toLocaleString('sv-SE').slice(0, 16)

/** 네 메뉴는 동일한 저장 구조를 사용하되 전역·프로젝트 편집 방식을 구분한다. */
export default function PrototypeInstructions({ scope }) {
  const { data, setData } = usePrototype()
  const config = scopes[scope] || scopes.company
  const globalKey = `${config.ownerType}_GLOBAL`
  const globalDoc = data.instructionDocs?.[globalKey] || { text: '', enabledYn: true }
  const projectRows = (data.projectInstructions || []).filter(item => item.ownerType === config.ownerType &&
    (config.ownerType !== 'PERSONAL' || item.owner === '이관리'))
  const [selectedId, setSelectedId] = useState(null)
  const [draft, setDraft] = useState({ name: '', text: '', projectIds: [], enabledYn: true })
  const [preview, setPreview] = useState(false)
  const [search, setSearch] = useState('')
  const [projectSearch, setProjectSearch] = useState('')
  const projectMode = config.scopeType === 'PROJECT'
  const selected = projectRows.find(item => item.id === selectedId)
  const projects = (data.catalog?.projects || []).filter(item => `${item.customer} ${item.name}`.toLowerCase().includes(projectSearch.toLowerCase()))

  useEffect(() => {
    setSelectedId(null)
    setDraft({ name: '', text: projectMode ? '' : globalDoc.text, projectIds: [], enabledYn: true })
    setPreview(false)
  }, [scope])

  function select(item) {
    setSelectedId(item?.id || null)
    setDraft(item ? { name: item.name, text: item.text, projectIds: [...item.projectIds], enabledYn: item.enabledYn }
      : { name: '', text: '', projectIds: [], enabledYn: true })
    setPreview(false)
  }

  function save() {
    if (!projectMode) {
      setData(current => ({ ...current, instructionDocs: { ...current.instructionDocs,
        [globalKey]: { ...current.instructionDocs?.[globalKey], text: draft.text, enabledYn: true, updatedAt: stamp() } } }))
      return
    }
    if (!draft.name.trim() || !draft.projectIds.length) return
    const id = selected?.id || `pi-${Date.now()}`
    const item = { id, ownerType: config.ownerType, scopeType: 'PROJECT', owner: config.ownerType === 'PERSONAL' ? '이관리' : null,
      name: draft.name.trim(), text: draft.text, projectIds: draft.projectIds, enabledYn: draft.enabledYn, updatedAt: stamp() }
    setData(current => ({ ...current, projectInstructions: selected
      ? current.projectInstructions.map(row => row.id === id ? item : row)
      : [...(current.projectInstructions || []), item] }))
    setSelectedId(id)
  }

  function remove() {
    if (!selected) return
    setData(current => ({ ...current, projectInstructions: current.projectInstructions.filter(item => item.id !== selected.id) }))
    select(null)
  }

  function toggleProject(id) {
    setDraft(current => ({ ...current, projectIds: current.projectIds.includes(id)
      ? current.projectIds.filter(value => value !== id) : [...current.projectIds, id] }))
  }

  return <><PrototypeTitle section="AI 관리" parent="AI 컨텍스트 관리" title={config.title}
    description="Markdown 지침을 화면용 Mock 데이터로 관리합니다. 실제 Git 지침 파일은 변경하지 않습니다." />
    {projectMode && <section className="prototype-section"><div className="prototype-section-head"><h2>지침 목록</h2><button className="primary" onClick={() => select(null)}>+ 지침 등록</button></div>
      <input className="prototype-search-input" placeholder="지침명, 고객사 또는 프로젝트 검색" value={search} onChange={event => setSearch(event.target.value)} />
      <div className="prototype-table-wrap"><table><thead><tr><th>지침명</th><th>적용 프로젝트</th><th>활성화</th><th>최종 수정일</th><th>관리</th></tr></thead><tbody>
        {projectRows.filter(item => `${item.name} ${item.projectIds.map(id => {
          const project = data.catalog.projects.find(row => row.id === id)
          return project ? `${project.customer} ${project.name}` : ''
        }).join(' ')}`.toLowerCase().includes(search.toLowerCase())).map(item => <tr key={item.id}>
          <td>{item.name}</td><td>{item.projectIds.map(id => { const project = data.catalog.projects.find(row => row.id === id)
            return project ? `${project.customer} / ${project.name}` : id }).join(', ')}</td>
          <td>{item.enabledYn ? '사용' : '미사용'}</td><td>{item.updatedAt}</td>
          <td><button onClick={() => select(item)}>편집</button></td></tr>)}</tbody></table></div>
      {!projectRows.length && <PrototypeEmpty>등록된 프로젝트 지침이 없습니다.</PrototypeEmpty>}</section>}
    <section className="prototype-section prototype-instruction-editor"><div className="prototype-section-head"><h2>{projectMode ? selected ? `${selected.name} 편집` : '새 프로젝트 지침' : config.title}</h2>
      <div><button onClick={() => setPreview(value => !value)}>{preview ? '원본 편집' : 'Markdown 미리보기'}</button>
        {projectMode && selected && <button className="danger" onClick={remove}>삭제</button>}
        <button className="primary" onClick={save} disabled={projectMode && (!draft.name.trim() || !draft.projectIds.length)}>저장</button></div></div>
      {projectMode && <><label className="prototype-field">지침명<input value={draft.name} onChange={event => setDraft(current => ({ ...current, name: event.target.value }))} /></label>
        <h3>적용 프로젝트 · 다중 선택</h3><input className="prototype-search-input" placeholder="고객사명 또는 프로젝트명 검색" value={projectSearch} onChange={event => setProjectSearch(event.target.value)} />
        <div className="prototype-project-picker">{projects.map(project => <label className="prototype-check" key={project.id}>
          <input type="checkbox" checked={draft.projectIds.includes(project.id)} onChange={() => toggleProject(project.id)} />{project.customer} / {project.name}</label>)}</div>
        <label className="prototype-check"><input type="checkbox" checked={draft.enabledYn} onChange={event => setDraft(current => ({ ...current, enabledYn: event.target.checked }))} />활성화</label></>}
      <h3>Markdown 내용</h3>{preview ? <div className="prototype-markdown-preview"><PrototypeMarkdown text={draft.text} /></div> :
        <textarea className="prototype-code-editor" rows="18" spellCheck="false" value={draft.text}
          onChange={event => setDraft(current => ({ ...current, text: event.target.value }))} />}
      {!projectMode && <p className="prototype-muted">{config.ownerType === 'PERSONAL' ? '로그인 사용자 이관리의 단일 지침입니다.' : '시스템 전체에 적용되는 단일 지침입니다.'} 마지막 저장: {globalDoc.updatedAt || '없음'}</p>}
    </section></>
}
