import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { usePrototype } from '../../state/PrototypeContext.jsx'
import { PrototypeTitle, PrototypeModal, PrototypeEmpty } from '../../components/PrototypeUi.jsx'

const integrationNames = { git: 'Git 연동 설정', itsm: 'ITSM 연동 설정', jenkins: 'Jenkins 연동 설정', files: '파일 서버 설정' }

export default function PrototypeSystem({ category, feature }) {
  const navigate = useNavigate()
  const { data, setData } = usePrototype()
  const [notice, setNotice] = useState('')
  const [modal, setModal] = useState('')
  const [setting, setSetting] = useState({ name: '', url: '', description: '' })
  const [theme, setTheme] = useState(data.preferences?.theme || 'LIGHT')

  if (category === 'login') return <main className="prototype-login"><section><span className="prototype-logo-mark">H</span><h1>HR Automation</h1>
    <p>프로토타입 로그인 화면입니다. 실제 인증은 하지 않습니다.</p><label>로그인 ID<input defaultValue="sample.manager" /></label>
    <label>비밀번호<input type="password" placeholder="프로토타입에서는 입력하지 않아도 됩니다" /></label>
    <button className="primary" onClick={() => navigate('/prototype/dashboard')}>화면 미리보기 시작</button></section></main>

  if (category === 'preferences') return <><PrototypeTitle section="개인 설정" title="개인 설정" description="사용자 기본값과 화면 환경을 설정합니다."
    actions={<button className="primary" onClick={() => { setData(current => ({ ...current, preferences: { ...current.preferences, theme } })); setNotice('설정이 브라우저에 저장되었습니다.') }}>저장</button>} />
    {notice && <div className="prototype-info-note">{notice}</div>}
    <section className="prototype-section"><h2>사용자 기본 정보</h2><dl><dt>이름</dt><dd>이관리</dd><dt>로그인 ID</dt><dd>sample.manager</dd><dt>팀</dt><dd>HR 운영팀</dd></dl>
      <h2>화면 및 AI 기본값</h2><div className="prototype-form-grid"><label>기본 테마<select value={theme} onChange={event => setTheme(event.target.value)}><option value="LIGHT">Blue & White</option><option value="DARK">Dark Mode</option></select></label>
        <label>기본 Agent<select value={data.preferences?.agent || 'CODEX'} onChange={event => setData(current => ({ ...current, preferences: { ...current.preferences, agent: event.target.value } }))}><option>CODEX</option><option>CLAUDE_CODE</option></select></label>
        <label>기본 모델<select value={data.preferences?.model || '기본 모델'} onChange={event => setData(current => ({ ...current, preferences: { ...current.preferences, model: event.target.value } }))}><option>기본 모델</option><option>분석 모델</option></select></label>
        <label>Reasoning<select value={data.preferences?.reasoning || 'MEDIUM'} onChange={event => setData(current => ({ ...current, preferences: { ...current.preferences, reasoning: event.target.value } }))}><option>LOW</option><option>MEDIUM</option><option>HIGH</option></select></label></div>
      <h2>사용 가능한 AI 계정</h2><table><thead><tr><th>계정명</th><th>Agent</th><th>소유 범위</th><th>인증 상태</th></tr></thead><tbody>
        {(data.accounts || []).filter(account => account.enabledYn).map(account => <tr key={account.id}><td>{account.name}</td><td>{account.agent}</td><td>{account.scope}</td><td>{account.auth}</td></tr>)}</tbody></table></section></>

  if (category === 'manage' && feature === 'managers') return <><PrototypeTitle section="시스템 관리" title="담당자 관리" description="고객사별 주 담당자를 배정합니다." />
    <section className="prototype-section"><h2>고객사 담당자</h2><table><thead><tr><th>고객사</th><th>담당 그룹</th><th>주 담당자</th><th>변경</th></tr></thead><tbody>
      {(data.catalog.customers || []).map(customer => <tr key={customer.id}><td><Link to={`/prototype/manage/customers/${customer.id}`}>{customer.name}</Link></td><td>{customer.group}</td>
        <td>{customer.manager}</td><td><select value={customer.manager || ''} onChange={event => setData(current => ({ ...current, catalog: { ...current.catalog,
          customers: current.catalog.customers.map(item => item.id === customer.id ? { ...item, manager: event.target.value } : item) } }))}>
          {(data.catalog.users || []).map(user => <option key={user.id}>{user.name}</option>)}</select></td></tr>)}</tbody></table></section></>

  if (category === 'integrations') return <><PrototypeTitle section="시스템 관리" title={integrationNames[feature] || '연동 설정'} description="설정 흐름을 확인하는 Mock 화면입니다."
    actions={<button className="primary" onClick={() => setModal('add')}>+ 설정 추가</button>} />
    <div className="prototype-info-note">실제 Git Clone, ITSM 요청, Jenkins 실행, 파일 서버 연결은 수행하지 않습니다.</div>
    <section className="prototype-section"><h2>{integrationNames[feature]} 목록</h2>{(data.integrations?.[feature] || []).length ? <table><thead><tr><th>이름</th><th>주소</th><th>상태</th><th>관리</th></tr></thead><tbody>
      {data.integrations[feature].map(item => <tr key={item.id}><td>{item.name}</td><td>{item.url}</td><td>Mock 설정</td>
        <td><button onClick={() => setNotice(`${item.name}: Mock 연결 테스트 완료. 실제 접속은 하지 않았습니다.`)}>연결 테스트</button></td></tr>)}</tbody></table> :
        <PrototypeEmpty>등록된 설정이 없습니다.</PrototypeEmpty>}</section>
    {notice && <div className="prototype-info-note">{notice}</div>}
    {modal && <PrototypeModal title="연동 설정 추가" onClose={() => setModal('')} footer={<><button onClick={() => setModal('')}>취소</button><button className="primary" onClick={() => {
      setData(current => ({ ...current, integrations: { ...current.integrations, [feature]: [...(current.integrations?.[feature] || []), { ...setting, id: String(Date.now()) }] } }))
      setModal(''); setSetting({ name: '', url: '', description: '' })
    }}>저장</button></>}><div className="prototype-form-grid"><label>설정명<input value={setting.name} onChange={event => setSetting(current => ({ ...current, name: event.target.value }))} /></label>
      <label>주소<input value={setting.url} onChange={event => setSetting(current => ({ ...current, url: event.target.value }))} placeholder="example.invalid" /></label>
      <label className="span-two">설명<textarea value={setting.description} onChange={event => setSetting(current => ({ ...current, description: event.target.value }))} /></label></div>
      <p className="prototype-muted">인증정보는 프로토타입에 입력하지 마세요.</p></PrototypeModal>}</>

  if (category === 'system' && feature === 'history') return <><PrototypeTitle section="시스템 관리" title="시스템 이력" />
    <section className="prototype-section"><h2>최근 변경</h2><table><thead><tr><th>일시</th><th>대상</th><th>내용</th><th>작업자</th></tr></thead><tbody>
      {(data.inquiries || []).flatMap(item => (item.history || []).map(entry => ({ ...entry, item }))).sort((a, b) => b.changedAt.localeCompare(a.changedAt))
        .map((entry, index) => <tr key={index}><td>{entry.changedAt}</td><td>문의 #{entry.item.id}</td><td>{entry.inquiryStatus}</td><td>{entry.changedBy}</td></tr>)}</tbody></table></section></>

  return <><PrototypeTitle section="시스템 관리" title="공통 설정" description="시스템 기본값을 확인합니다." />
    <section className="prototype-section"><h2>공통 업무 설정</h2><div className="prototype-form-grid"><label>기본 조회 범위<select><option>내 문의</option><option>그룹 문의</option><option>전체 문의</option></select></label>
      <label>목록 페이지 크기<select><option>20건</option><option>50건</option><option>100건</option></select></label></div>
      <div className="prototype-inline-actions"><button className="primary" onClick={() => setNotice('공통 설정을 Mock 저장했습니다.')}>저장</button></div>
      {notice && <div className="prototype-info-note">{notice}</div>}</section></>
}
