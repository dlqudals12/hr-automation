import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { usePrototype } from '../../state/PrototypeContext.jsx'
import { PrototypeTitle, PrototypeModal, PrototypeEmpty, PrototypeStatus } from '../../components/PrototypeUi.jsx'
import Icon from '../../components/Icon.jsx'

const names = { customers: '고객사', projects: '프로젝트', users: '사용자', teams: '팀', groups: '그룹', files: '파일' }
const projectTabs = ['기본 정보', 'Git 관리', 'ITSM 관리', '환경 설정', 'DB 설정', '서버 설정', '배포 설정', '프로젝트 지침', '관련 문의']
const now = () => new Date().toISOString().slice(0, 16).replace('T', ' ')

export default function PrototypeCatalog({ type, id, manage = false }) {
  const navigate = useNavigate()
  const { data, setData } = usePrototype()
  const rows = data.catalog?.[type] || []
  const selected = rows.find(row => row.id === id)
  const [keyword, setKeyword] = useState('')
  const [appliedKeyword, setAppliedKeyword] = useState('')
  const [modal, setModal] = useState('')
  const [editing, setEditing] = useState(null)
  const [tab, setTab] = useState('기본 정보')
  const [notice, setNotice] = useState('')
  const label = names[type] || type
  const base = `/prototype/${manage ? 'manage' : 'catalog'}/${type}`
  const visible = rows.filter(row => JSON.stringify(row).toLowerCase().includes(appliedKeyword.toLowerCase()))

  function save(event) {
    event.preventDefault()
    const fields = Object.fromEntries(new FormData(event.currentTarget).entries())
    const newId = editing?.id || String(Math.max(800, ...rows.map(row => Number(row.id) || 0)) + 1)
    const item = { ...(editing || {}), ...fields, id: newId, enabledYn: true }
    if (type === 'projects' && !editing) item.gitStatus = 'PENDING'
    setData(current => ({ ...current, catalog: { ...current.catalog, [type]: editing ?
      current.catalog[type].map(row => row.id === newId ? item : row) : [...current.catalog[type], item] } }))
    if (type === 'projects' && !editing) {
      window.setTimeout(() => setData(current => ({ ...current, catalog: { ...current.catalog,
        projects: current.catalog.projects.map(row => row.id === newId ? { ...row, gitStatus: 'CLONING' } : row) } })), 500)
      window.setTimeout(() => setData(current => ({ ...current, catalog: { ...current.catalog,
        projects: current.catalog.projects.map(row => row.id === newId ? { ...row, gitStatus: item.name.includes('실패') ? 'FAILED' : 'READY' } : row) } })), 1800)
    }
    setModal('')
    navigate(`${base}/${newId}`)
  }

  function updateSelected(change) {
    setData(current => ({ ...current, catalog: { ...current.catalog, [type]: current.catalog[type].map(row =>
      row.id === id ? { ...row, ...change } : row) } }))
  }

  function mockAction(message, change) {
    if (change) updateSelected(change)
    setNotice(`${message} · Mock 처리 완료 (${now()})`)
  }

  const rowName = row => row.name || row.customerName || row.projectName || row.fileName || row.id
  if (id && !selected) return <section className="prototype-section"><p>항목을 찾을 수 없습니다.</p><Link to={base}>목록으로</Link></section>

  return <><PrototypeTitle section={manage || ['users', 'teams', 'groups', 'files'].includes(type) ? '시스템 관리' : 'HR 운영'}
    parent={manage ? '관리' : '기준 정보'} title={selected ? `${label} 상세` : `${label} ${manage ? '관리' : '조회'}`}
    description={selected ? `${rowName(selected)} · #${selected.id}` : `${label} 정보를 조회하고 관리합니다.`}
    actions={selected ? <><button onClick={() => navigate(base)}>목록</button><button onClick={() => { setEditing(selected); setModal('edit') }}>수정</button>
      <button className={selected.enabledYn ? 'danger' : ''} onClick={() => updateSelected({ enabledYn: !selected.enabledYn })}>{selected.enabledYn ? '비활성화' : '활성화'}</button></> :
      <button className="primary" onClick={() => { setEditing(null); setModal('edit') }}><Icon name="plus" /> {label} 등록</button>} />
    {notice && <div className="prototype-info-note">{notice}</div>}
    {!selected ? <><section className="prototype-filter compact"><label>검색어<input value={keyword} onChange={event => setKeyword(event.target.value)} placeholder={`${label} 이름 또는 ID`} /></label>
      <button onClick={() => { setKeyword(''); setAppliedKeyword('') }}>초기화</button>
      <button className="primary" onClick={() => setAppliedKeyword(keyword.trim())}>조회</button></section>
      <section className="prototype-section"><div className="prototype-section-head"><h2>{label} 목록 <small>{visible.length}건</small></h2></div>
        <div className="prototype-table-wrap"><table className="prototype-data-table"><thead><tr><th>ID</th><th>이름</th>
          <th>{type === 'projects' ? '고객사' : type === 'users' ? '팀' : type === 'groups' ? '소속 팀' : '설명 / 소유자'}</th><th>상태</th><th>관리</th></tr></thead>
          <tbody>{visible.map(row => <tr key={row.id}><td>{row.id}</td><td><Link to={`${base}/${row.id}`}>{rowName(row)}</Link></td>
            <td>{row.customer || row.team || row.description || row.owner || '-'}</td><td><span className={`prototype-state ${row.enabledYn ? 'state-completed' : 'state-cancelled'}`}>{row.enabledYn ? '사용' : '미사용'}</span></td>
            <td><button className="prototype-link-button" onClick={() => navigate(`${base}/${row.id}`)}>상세</button></td></tr>)}</tbody></table>
          {!visible.length && <PrototypeEmpty />}</div></section></> :
      <section className="prototype-section prototype-catalog-detail">
        {type === 'projects' && <div className="prototype-tabs">{projectTabs.map(name => <button key={name} className={tab === name ? 'active' : ''} onClick={() => setTab(name)}>{name}</button>)}</div>}
        {type === 'projects' && tab === 'Git 관리' ? <><h2>Git Repository</h2><dl><dt>Repository URL</dt><dd>{selected.gitUrl || '-'}</dd>
          <dt>초기화 상태</dt><dd><PrototypeStatus value={selected.gitStatus || 'PENDING'} type="ai" /></dd>
          <dt>기본 브랜치</dt><dd>{selected.branch || 'main'}</dd><dt>마지막 동기화</dt><dd>{selected.lastSynced || '-'}</dd></dl>
          <div className="prototype-inline-actions"><button onClick={() => mockAction('Git 동기화', { gitStatus: 'READY', lastSynced: now() })}>Mock Git 동기화</button>
            <button onClick={() => mockAction('초기화 재시도', { gitStatus: 'READY' })}>초기화 재시도</button></div>
          <p className="prototype-muted">브랜치: main · develop · release (예시)</p></> :
        type === 'projects' && tab === 'ITSM 관리' ? <><h2>프로젝트 ITSM 설정</h2>
          <div className="prototype-info-note">프로젝트 식별 정보만 Mock으로 저장합니다. 실제 ITSM 연결이나 인증정보 저장은 수행하지 않습니다.</div>
          <form key={selected.id} onSubmit={event => {
            event.preventDefault()
            const fields = new FormData(event.currentTarget)
            updateSelected({ itsmProjectKey: String(fields.get('itsmProjectKey') || ''), itsmSyncYn: fields.has('itsmSyncYn') })
            setNotice(`ITSM 설정 · Mock 저장 완료 (${now()})`)
          }}><div className="prototype-form-grid"><label>ITSM 프로젝트 식별값<input name="itsmProjectKey" defaultValue={selected.itsmProjectKey || ''} placeholder="예: HR-SERVICE" /></label>
            <label className="prototype-check"><input name="itsmSyncYn" type="checkbox" defaultChecked={Boolean(selected.itsmSyncYn)} />사용</label></div>
            <div className="prototype-inline-actions"><button className="primary" type="submit">설정 저장</button></div></form></> :
        type === 'projects' && tab === '관련 문의' ? <><h2>관련 문의</h2><table><thead><tr><th>번호</th><th>제목</th><th>상태</th></tr></thead><tbody>
          {(data.inquiries || []).filter(item => item.project === selected.name).map(item => <tr key={item.id}><td>{item.id}</td>
            <td><Link to={`/prototype/inquiries/all/${item.id}`}>{item.title}</Link></td><td><PrototypeStatus value={item.inquiryStatus} /></td></tr>)}</tbody></table></> :
        type === 'projects' && ['DB 설정', '서버 설정', '배포 설정'].includes(tab) ? <><h2>{tab}</h2>
          <div className="prototype-info-note">연결 테스트는 화면용 Mock 결과만 표시합니다. 실제 연결정보나 인증정보는 저장하지 않습니다.</div>
          <div className="prototype-form-grid"><label>이름<input placeholder={tab === 'DB 설정' ? '인사 DB' : tab === '서버 설정' ? 'DEV WAS' : '배포 Job'} /></label>
            <label>환경<select><option>DEV</option><option>PROD</option></select></label>
            <label>Host / 서버<input placeholder="example.invalid" /></label><label>Port / Job<input placeholder="예시 값" /></label></div>
          <div className="prototype-inline-actions"><button onClick={() => mockAction(`${tab} 연결 테스트`)}>Mock 연결 테스트</button><button className="primary" onClick={() => mockAction(`${tab} 설정 저장`)}>설정 저장</button></div></> :
        type === 'projects' && tab === '환경 설정' ? <><h2>실행 환경</h2><table><thead><tr><th>환경</th><th>상태</th><th>설명</th></tr></thead><tbody>
          {['DEV', 'PROD'].map(name => <tr key={name}><td>{name}</td><td>사용</td><td>{name === 'DEV' ? '개발 및 검증' : '운영'}</td></tr>)}</tbody></table>
          <button onClick={() => mockAction('환경 추가')}>+ 환경 추가</button></> :
        type === 'projects' && tab === '프로젝트 지침' ? <><h2>프로젝트 AGENTS.md</h2><p className="prototype-muted">지침 관리 화면에서 편집합니다.</p>
          <Link to="/prototype/ai/instructions/company-project">공통 프로젝트 지침 관리로 이동 →</Link></> :
        <><h2>기본 정보</h2><dl>{Object.entries(selected).filter(([key]) => key !== 'password').map(([key, value]) => <React.Fragment key={key}>
          <dt>{({ id: 'ID', name: '이름', code: '고객사 코드', externalId: '외부 시스템 ID', group: '담당 그룹', manager: '주 담당자',
            gitStatus: 'Git 초기화 상태', gitUrl: 'Git Repository URL', branch: '기본 브랜치', enabledYn: '활성화' })[key] || key}</dt>
          <dd>{typeof value === 'boolean' ? value ? '사용' : '미사용' : String(value ?? '-')}</dd></React.Fragment>)}</dl></>}
        {type === 'customers' && <div className="prototype-two-col"><div><h3>연결 프로젝트</h3>{(data.catalog.projects || []).filter(item => item.customer === selected.name).map(item =>
          <p key={item.id}><Link to={`/prototype/catalog/projects/${item.id}`}>{item.name}</Link></p>)}</div>
          <div><h3>최근 문의</h3>{(data.inquiries || []).filter(item => item.customer === selected.name).map(item =>
            <p key={item.id}><Link to={`/prototype/inquiries/all/${item.id}`}>#{item.id} {item.title}</Link></p>)}</div></div>}
        {type === 'groups' && <div className="prototype-two-col"><div><h3>소속 사용자</h3><p>{selected.members || '배정 없음'}</p>
          <button onClick={() => setModal('members')}>사용자 추가·제거</button></div></div>}
      </section>}
    {modal === 'edit' && <PrototypeModal title={`${label} ${editing ? '수정' : '등록'}`} onClose={() => setModal('')} wide
      footer={<><button onClick={() => setModal('')}>취소</button><button className="primary" type="submit" form="prototype-catalog-form">저장</button></>}>
      <form id="prototype-catalog-form" onSubmit={save} className="prototype-form-grid"><label>이름 *<input name="name" defaultValue={editing?.name || ''} required /></label>
        {type === 'projects' && <><label>고객사 *<select name="customer" defaultValue={editing?.customer || ''} required><option value="">선택</option>
          {(data.catalog.customers || []).map(item => <option key={item.id}>{item.name}</option>)}</select></label>
          <label className="span-two">Git Repository URL<input name="gitUrl" defaultValue={editing?.gitUrl || ''} placeholder="https://example.invalid/repository.git" /></label>
          <label>Git 인증 설정<select name="gitAuth" defaultValue={editing?.gitAuth || '공통 인증 설정'}><option>공통 인증 설정</option><option>프로젝트 전용 인증</option><option>미설정</option></select></label>
          <label>기본 브랜치<input name="branch" defaultValue={editing?.branch || 'main'} /></label></>}
        {type === 'customers' && <><label>고객사 코드<input name="code" defaultValue={editing?.code || ''} /></label>
          <label>외부 시스템 ID<input name="externalId" defaultValue={editing?.externalId || ''} /></label>
          <label>담당 그룹<select name="group" defaultValue={editing?.group || ''}><option value="">선택</option>{(data.catalog.groups || []).map(item => <option key={item.id}>{item.name}</option>)}</select></label>
          <label>주 담당자<select name="manager" defaultValue={editing?.manager || ''}><option value="">선택</option>{(data.catalog.users || []).map(item => <option key={item.id}>{item.name}</option>)}</select></label></>}
        {type === 'groups' && <label>소속 팀<select name="team" defaultValue={editing?.team || ''}><option value="">선택</option>{(data.catalog.teams || []).map(item => <option key={item.id}>{item.name}</option>)}</select></label>}
        {type === 'users' && <><label>로그인 ID<input name="loginId" defaultValue={editing?.loginId || ''} /></label>
          <label>팀<select name="team" defaultValue={editing?.team || ''}>{(data.catalog.teams || []).map(item => <option key={item.id}>{item.name}</option>)}</select></label>
          <label>권한<select name="role" defaultValue={editing?.role || 'USER'}><option>USER</option><option>ADMIN</option></select></label></>}
        {type === 'files' && <label className="span-two">파일 선택<input type="file" onChange={event => {
          const file = event.target.files?.[0]
          if (file) { event.currentTarget.form.elements.name.value = file.name; event.currentTarget.form.elements.description.value = `${(file.size / 1024).toFixed(1)} KB · 화면 예시` }
        }} /></label>}
        <label className="span-two">설명<textarea name="description" rows="3" defaultValue={editing?.description || ''} /></label></form></PrototypeModal>}
    {modal === 'members' && <PrototypeModal title="소속 사용자 배정" onClose={() => setModal('')}
      footer={<button className="primary" onClick={() => setModal('')}>완료</button>}>
      {(data.catalog[modal === 'members' ? 'users' : 'customers'] || []).map(item => <label className="prototype-check" key={item.id}>
        <input type="checkbox" checked={String(selected?.[modal] || '').split(', ').includes(item.name)} onChange={event => {
          const values = String(selected?.[modal] || '').split(', ').filter(Boolean)
          updateSelected({ [modal]: event.target.checked ? [...values, item.name].join(', ') : values.filter(value => value !== item.name).join(', ') })
        }} />{item.name}</label>)}</PrototypeModal>}
  </>
}
