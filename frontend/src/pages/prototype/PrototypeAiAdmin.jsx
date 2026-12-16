import React, { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { usePrototype } from '../../state/PrototypeContext.jsx'
import { usePrototypeChatDialog } from '../../state/PrototypeChatDialogContext.jsx'
import { PrototypeTitle, PrototypeModal, PrototypeStatus, PrototypeEmpty } from '../../components/PrototypeUi.jsx'
import PrototypeMarkdown from '../../components/PrototypeMarkdown.jsx'

const instructionTypes = [
  ['COMPANY_GLOBAL', '회사 전체 공통', '회사', '-'], ['COMPANY_PROJECT', '회사 프로젝트별', '회사', '인사 포털'],
  ['PERSONAL_GLOBAL', '개인 전체 공통', '이관리', '-'], ['PERSONAL_PROJECT', '개인 프로젝트별', '이관리', '근태 관리']
]
const baseRules = [
  { id: 'g1', name: '이메일 주소 마스킹', target: '이메일', type: 'REGEX', pattern: 'email', action: 'MASK', priority: 10, enabledYn: true, updatedAt: '2026-12-10' },
  { id: 'g2', name: '비밀번호 차단', target: '인증정보', type: 'KEYWORD', pattern: 'password', action: 'BLOCK', priority: 1, enabledYn: true, updatedAt: '2026-12-10' }
]

export default function PrototypeAiAdmin({ feature, sub }) {
  const { data, setData } = usePrototype()
  const { openChat } = usePrototypeChatDialog()
  const [modal, setModal] = useState('')
  const [editing, setEditing] = useState(null)
  const [authState, setAuthState] = useState('인증 대기')
  const [selectedInstruction, setSelectedInstruction] = useState(sub === 'project' ? 'COMPANY_PROJECT' : sub === 'personal' ? 'PERSONAL_GLOBAL' : 'COMPANY_GLOBAL')
  const [instructionText, setInstructionText] = useState(data.instructions || '')
  const [preview, setPreview] = useState(false)
  const [guardInput, setGuardInput] = useState('담당자 email@example.com에게 문의하세요.')
  const [guardResult, setGuardResult] = useState('')
  const [categoryName, setCategoryName] = useState('')
  const [categoryDraft, setCategoryDraft] = useState(null)
  const [categoryError, setCategoryError] = useState('')
  const accounts = data.accounts || []
  const rules = data.guardrails?.length ? data.guardrails : baseRules

  useEffect(() => {
    const code = sub === 'project' ? 'COMPANY_PROJECT' : sub === 'personal' ? 'PERSONAL_GLOBAL' : 'COMPANY_GLOBAL'
    setSelectedInstruction(code)
    setInstructionText(data.instructionDocs?.[code]?.text || data.instructions || '')
  }, [sub])

  function addAccount(event) {
    event.preventDefault()
    const fields = Object.fromEntries(new FormData(event.currentTarget).entries())
    const account = { id: `a${Date.now()}`, ...fields, auth: '미인증', enabledYn: true, runs: 0, lastUsed: '-' }
    setData(current => ({ ...current, accounts: [...(current.accounts || []), account] }))
    setModal('')
  }

  function saveInstruction() {
    setData(current => ({ ...current, instructionDocs: { ...current.instructionDocs, [selectedInstruction]: {
      text: instructionText, updatedAt: new Date().toLocaleString('ko-KR'), enabledYn: true,
      history: [...(current.instructionDocs?.[selectedInstruction]?.history || []), new Date().toLocaleString('ko-KR')]
    } } }))
  }

  function testGuardrail() {
    if (/password\s*[:=]|api[_ -]?key\s*[:=]|bearer\s+[\w.-]+/i.test(guardInput)) {
      setGuardResult('BLOCK · 인증정보가 포함되어 외부 전송을 차단합니다. 원문은 저장하지 않습니다.')
    } else {
      setGuardResult(`MASK · ${guardInput.replace(/[\w.+-]+@[\w.-]+\.[A-Za-z]{2,}/g, '[EMAIL_MASKED]')
        .replace(/\b(?:\d{1,3}\.){3}\d{1,3}\b/g, '[IP_MASKED]')}`)
    }
  }

  function editCategory(category) {
    setCategoryDraft({ id: category.id, code: category.code || category.id.toUpperCase().replaceAll('-', '_'),
      name: category.name, parentId: category.parentId || '', description: category.description || '',
      order: category.order ?? 0, enabledYn: category.enabledYn !== false })
    setCategoryError('')
    setModal('edit-category')
  }

  function saveCategory(event) {
    event.preventDefault()
    const code = categoryDraft.code.trim().toUpperCase()
    const name = categoryDraft.name.trim()
    const categories = data.categories || []

    if (!code || !name) {
      setCategoryError('카테고리 코드와 이름을 입력하세요.')
      return
    }

    if (categories.some(item => item.id !== categoryDraft.id &&
      (item.code || item.id.toUpperCase().replaceAll('-', '_')).toUpperCase() === code)) {
      setCategoryError('이미 사용 중인 카테고리 코드입니다.')
      return
    }

    let parent = categories.find(item => item.id === categoryDraft.parentId)
    while (parent) {
      if (parent.id === categoryDraft.id) {
        setCategoryError('자신 또는 하위 카테고리를 상위 카테고리로 선택할 수 없습니다.')
        return
      }
      parent = categories.find(item => item.id === parent.parentId)
    }

    const updated = categories.map(item => item.id === categoryDraft.id ? { ...item,
      code, name, parentId: categoryDraft.parentId || null, description: categoryDraft.description.trim(),
      order: Number(categoryDraft.order), enabledYn: categoryDraft.enabledYn } : item)
    const levelOf = item => {
      const parentCategory = updated.find(value => value.id === item.parentId)
      return parentCategory ? levelOf(parentCategory) + 1 : 1
    }
    setData(current => ({ ...current, categories: updated.map(item => ({ ...item, level: levelOf(item) })) }))
    setModal('')
  }

  const title = ({ agents: 'AI Agent 설정', accounts: 'AI 계정 관리', models: '모델 설정', instructions: 'AGENTS.md 지침 관리',
    categories: '카테고리 관리',
    mcp: 'MCP 설정', guardrails: '가드레일 관리', runs: 'AI 실행 현황', usage: 'AI 사용 이력', tokens: '토큰 사용량' })[feature] || feature

  return <><PrototypeTitle section="AI 관리" title={title} description="연결되지 않은 항목은 화면용 예시로 표시합니다."
    actions={feature === 'accounts' ? <button className="primary" onClick={() => setModal('new-account')}>+ 계정 등록</button> :
      feature === 'guardrails' ? <button className="primary" onClick={() => { setEditing(null); setModal('rule') }}>+ 규칙 등록</button> : null} />
    {feature === 'agents' && <section className="prototype-section"><h2>사용 가능한 Agent</h2><table><thead><tr><th>Agent</th><th>설명</th><th>기본 사용</th><th>상태</th></tr></thead><tbody>
      {['CODEX', 'CLAUDE_CODE'].map(name => <tr key={name}><td>{name}</td><td>코드·업무 분석 작업용 Agent</td>
        <td><input type="radio" name="agent" checked={(data.selectedAgent || 'CODEX') === name} onChange={() => setData(current => ({ ...current, selectedAgent: name }))} /></td>
        <td><PrototypeStatus value="IDLE" type="ai" /></td></tr>)}</tbody></table></section>}
    {feature === 'models' && <section className="prototype-section"><h2>기본 실행 설정</h2><div className="prototype-form-grid">
      <label>기본 Agent<select value={data.preferences?.agent || 'CODEX'} onChange={event => setData(current => ({ ...current, preferences: { ...current.preferences, agent: event.target.value } }))}><option>CODEX</option><option>CLAUDE_CODE</option></select></label>
      <label>모델<select value={data.preferences?.model || '기본 모델'} onChange={event => setData(current => ({ ...current, preferences: { ...current.preferences, model: event.target.value } }))}><option>기본 모델</option><option>분석 모델</option></select></label>
      <label>Reasoning<select value={data.preferences?.reasoning || 'MEDIUM'} onChange={event => setData(current => ({ ...current, preferences: { ...current.preferences, reasoning: event.target.value } }))}><option>LOW</option><option>MEDIUM</option><option>HIGH</option></select></label></div></section>}
    {feature === 'categories' && <section className="prototype-section"><h2>문의 카테고리</h2>
      <p className="prototype-muted">분류는 문의 제목·내용과 활성 카테고리만 사용하는 Mock 예시입니다. 실제 AI 분류는 수행하지 않습니다.</p>
      <div className="prototype-inline-actions"><input value={categoryName} placeholder="새 카테고리명" onChange={event => setCategoryName(event.target.value)} />
        <button className="primary" disabled={!categoryName.trim()} onClick={() => { const id = `cat-${Date.now()}`
          setData(current => ({ ...current, categories: [...(current.categories || []), {
            id, code: id.toUpperCase().replaceAll('-', '_'), name: categoryName.trim(), parentId: null,
            level: 1, description: '', enabledYn: true, order: (current.categories || []).length + 1 }] })); setCategoryName('') }}>등록</button></div>
      <div className="prototype-table-wrap"><table><thead><tr><th>순서</th><th>코드</th><th>카테고리명</th><th>상위 카테고리</th><th>사용 여부</th><th>관리</th></tr></thead><tbody>
        {(data.categories || []).slice().sort((left, right) => left.order - right.order).map(category => <tr key={category.id}>
          <td>{category.order}</td><td>{category.code || category.id.toUpperCase().replaceAll('-', '_')}</td><td>{category.name}</td>
          <td>{(data.categories || []).find(item => item.id === category.parentId)?.name || '-'}</td><td>{category.enabledYn ? '사용' : '미사용'}</td>
          <td><button onClick={() => editCategory(category)}>수정</button>
            <button onClick={() => setData(current => ({ ...current, categories: current.categories.map(item => item.id === category.id ? { ...item, enabledYn: !item.enabledYn } : item) }))}>
              {category.enabledYn ? '비활성화' : '활성화'}</button></td></tr>)}</tbody></table></div></section>}
    {feature === 'accounts' && <section className="prototype-section"><div className="prototype-section-head"><h2>AI 계정 목록</h2><small>{accounts.length}건</small></div>
      <div className="prototype-table-wrap"><table><thead><tr><th>계정명</th><th>Agent</th><th>소유 범위</th><th>소유자</th><th>인증 상태</th><th>활성화</th><th>실행 수</th><th>최근 사용</th><th>관리</th></tr></thead>
        <tbody>{accounts.map(account => <tr key={account.id}><td>{account.name}</td><td>{account.agent}</td><td>{account.scope}</td><td>{account.owner}</td>
          <td>{account.auth}</td><td>{account.enabledYn ? '사용' : '미사용'}</td><td>{account.runs}</td><td>{account.lastUsed}</td>
          <td><button onClick={() => { setEditing(account); setAuthState('인증 대기'); setModal('auth') }}>인증</button></td></tr>)}</tbody></table></div></section>}
    {feature === 'instructions' && <div className="prototype-instruction-layout"><section className="prototype-section"><h2>지침 목록</h2>
      {instructionTypes.filter(([code]) => !sub || (sub === 'company' ? code.startsWith('COMPANY') : sub === 'personal' ? code.startsWith('PERSONAL') : code.includes('PROJECT')))
        .map(([code, label, owner, project]) => <button className={`prototype-instruction-item${selectedInstruction === code ? ' active' : ''}`} key={code}
          onClick={() => { setSelectedInstruction(code); setInstructionText(data.instructionDocs?.[code]?.text || data.instructions || '') }}>
          <strong>{label}</strong><small>{owner} · {project} · {data.instructionDocs?.[code]?.enabledYn === false ? '비활성' : '활성'}</small></button>)}</section>
      <section className="prototype-section"><div className="prototype-section-head"><h2>{instructionTypes.find(([code]) => code === selectedInstruction)?.[1]} AGENTS.md</h2>
        <div><button onClick={() => setPreview(value => !value)}>{preview ? '원본 편집' : 'Markdown 미리보기'}</button>
          <button className="primary" onClick={saveInstruction}>저장</button></div></div>
        {preview ? <div className="prototype-markdown-preview"><PrototypeMarkdown text={instructionText} /></div> :
          <textarea className="prototype-code-editor" spellCheck="false" value={instructionText} onChange={event => setInstructionText(event.target.value)} rows="18" />}
        <div className="prototype-inline-actions"><label className="prototype-check"><input type="checkbox" checked={data.instructionDocs?.[selectedInstruction]?.enabledYn !== false}
          onChange={event => setData(current => ({ ...current, instructionDocs: { ...current.instructionDocs,
            [selectedInstruction]: { ...current.instructionDocs?.[selectedInstruction], text: instructionText, enabledYn: event.target.checked } } }))} />활성화</label>
          <button onClick={() => setModal('history')}>변경 이력</button></div></section></div>}
    {feature === 'guardrails' && <><section className="prototype-section"><h2>가드레일 규칙</h2><div className="prototype-table-wrap"><table><thead><tr><th>우선순위</th><th>규칙명</th><th>검사 대상</th><th>방식</th><th>패턴</th><th>처리</th><th>상태</th><th>수정 일시</th><th>관리</th></tr></thead>
      <tbody>{rules.map(rule => <tr key={rule.id}><td>{rule.priority || '-'}</td><td>{rule.name}</td><td>{rule.target || '입력'}</td><td>{rule.type}</td><td>{rule.pattern || '-'}</td><td>{rule.action}</td>
        <td>{rule.enabledYn ? '사용' : '미사용'}</td><td>{rule.updatedAt || '-'}</td><td><button onClick={() => { setEditing(rule); setModal('rule') }}>수정</button></td></tr>)}</tbody></table></div></section>
      <section className="prototype-section"><h2>가드레일 테스트</h2><p className="prototype-muted">예시 입력만 사용하세요. 테스트 내용은 저장하지 않습니다.</p>
        <textarea rows="4" className="prototype-full-textarea" value={guardInput} onChange={event => setGuardInput(event.target.value)} />
        <div className="prototype-inline-actions"><button className="primary" onClick={testGuardrail}>테스트</button></div>
        {guardResult && <pre className="prototype-guard-result">{guardResult}</pre>}</section></>}
    {feature === 'mcp' && <section className="prototype-section"><h2>도구 목록</h2><div className="prototype-info-note">실제 도구 연결은 기본 비활성화입니다. 아래 항목은 설정 화면 예시입니다.</div>
      <table><thead><tr><th>도구</th><th>용도</th><th>상태</th><th>연결 테스트</th></tr></thead><tbody>
        {['Git', 'DB 조회', '로그 조회', 'SSH', 'Jenkins'].map(name => <tr key={name}><td>{name}</td><td>{name} 작업 도구</td><td>미연결</td><td><button onClick={() => setModal('mock-connection')}>Mock 테스트</button></td></tr>)}</tbody></table></section>}
    {feature === 'runs' && <section className="prototype-section"><h2>프로젝트 + 카테고리 실행 대기열 · Mock</h2>
      <p className="prototype-muted">같은 조합의 문의를 순차 실행하는 화면 예시입니다. 실제 실행 슬롯이나 Agent 세션은 사용하지 않습니다.</p>
      <div className="prototype-table-wrap"><table><thead><tr><th>문의</th><th>프로젝트</th><th>카테고리</th><th>대기 상태</th><th>시연</th></tr></thead><tbody>
        {(data.executionQueue || []).map(item => <tr key={item.id}><td>#{item.inquiryId}</td><td>{item.project}</td>
          <td>{(data.categories || []).find(category => category.id === item.categoryId)?.name || '미분류'}</td><td>{item.status}</td>
          <td><button onClick={() => setData(current => ({ ...current, executionQueue: current.executionQueue.map(row => row.id === item.id
            ? { ...row, status: row.status === 'QUEUED' ? 'RUNNING' : row.status === 'RUNNING' ? 'COMPLETED' : 'QUEUED' } : row) }))}>
            {item.status === 'QUEUED' ? 'Mock 시작' : item.status === 'RUNNING' ? 'Mock 완료' : '다시 대기'}</button></td></tr>)}</tbody></table></div></section>}
    {['runs', 'usage', 'tokens'].includes(feature) && <section className="prototype-section"><h2>{title}</h2>
      {Object.entries(data.chats || {}).length ? <table><thead><tr><th>대화방</th><th>문의</th><th>Agent</th><th>실행 상태</th><th>메시지</th><th>열기</th></tr></thead><tbody>
        {Object.entries(data.chats).map(([id, chat]) => <tr key={id}><td>{chat.title || id}</td><td>{id.startsWith('general') ? '-' : id}</td><td>{chat.agent || 'CODEX'}</td>
          <td><PrototypeStatus value={chat.status} type="ai" /></td><td>{chat.messages?.length || 0}</td>
          <td><button onClick={() => openChat(id)}>열기</button></td></tr>)}</tbody></table> :
        <PrototypeEmpty>아직 Mock 실행 이력이 없습니다. 문의 상세에서 분석을 시작해 보세요.</PrototypeEmpty>}
      {feature === 'tokens' && <p className="prototype-muted">실제 토큰 사용량은 연결된 AI 서비스가 없어 표시하지 않습니다.</p>}</section>}
    {modal === 'edit-category' && categoryDraft && <PrototypeModal title="문의 카테고리 수정" onClose={() => setModal('')} wide
      footer={<><button onClick={() => setModal('')}>취소</button><button className="primary" type="submit" form="prototype-category-edit-form">저장</button></>}>
      <form id="prototype-category-edit-form" className="prototype-form-grid" onSubmit={saveCategory}>
        <label>카테고리 코드 *<input value={categoryDraft.code} required maxLength="100"
          onChange={event => setCategoryDraft(current => ({ ...current, code: event.target.value }))} /></label>
        <label>카테고리명 *<input value={categoryDraft.name} required maxLength="200"
          onChange={event => setCategoryDraft(current => ({ ...current, name: event.target.value }))} /></label>
        <label>상위 카테고리<select value={categoryDraft.parentId}
          onChange={event => setCategoryDraft(current => ({ ...current, parentId: event.target.value }))}>
          <option value="">최상위 카테고리</option>{(data.categories || []).filter(item => item.id !== categoryDraft.id).map(item =>
            <option key={item.id} value={item.id}>{item.name}</option>)}</select></label>
        <label>표시 순서<input type="number" min="0" required value={categoryDraft.order}
          onChange={event => setCategoryDraft(current => ({ ...current, order: event.target.value }))} /></label>
        <label className="span-two">설명<textarea rows="4" maxLength="500" value={categoryDraft.description}
          onChange={event => setCategoryDraft(current => ({ ...current, description: event.target.value }))} /></label>
        <label className="span-two prototype-check"><input type="checkbox" checked={categoryDraft.enabledYn}
          onChange={event => setCategoryDraft(current => ({ ...current, enabledYn: event.target.checked }))} />사용</label>
        {categoryError && <p className="span-two prototype-form-error" role="alert">{categoryError}</p>}
      </form></PrototypeModal>}
    {modal === 'new-account' && <PrototypeModal title="AI 계정 등록" onClose={() => setModal('')} footer={<><button onClick={() => setModal('')}>취소</button><button form="prototype-account-form" className="primary">등록</button></>}>
      <form id="prototype-account-form" className="prototype-form-grid" onSubmit={addAccount}><label>계정명<input name="name" required /></label>
        <label>Agent<select name="agent"><option>CODEX</option><option>CLAUDE_CODE</option></select></label><label>소유 범위<select name="scope"><option>COMPANY</option><option>GROUP</option><option>PERSONAL</option></select></label>
        <label>소유 그룹 또는 사용자<input name="owner" placeholder="회사 / 그룹 / 사용자" /></label><label className="span-two">설명<textarea name="description" rows="3" /></label></form></PrototypeModal>}
    {modal === 'auth' && <PrototypeModal title={`${editing?.name} 인증 진행 · Mock`} onClose={() => setModal('')} footer={<><button onClick={() => { setAuthState('중지됨'); setModal('') }}>인증 중지</button>
      <button className="primary" onClick={() => { setAuthState('인증 완료 (예시)'); setData(current => ({ ...current, accounts: current.accounts.map(account => account.id === editing.id ? { ...account, auth: '인증 완료 (예시)' } : account) })) }}>Mock 인증 완료</button></>}>
      <p>진행 상태: <strong>{authState}</strong></p><pre className="prototype-code">$ codex login --preview<br />실제 CLI 또는 계정에 연결하지 않았습니다.</pre>
      <dl><dt>인증 URL</dt><dd>https://example.invalid/mock-auth</dd><dt>인증 코드</dt><dd>DEMO-CODE (실제 코드 아님)</dd></dl>
      <div className="prototype-inline-actions"><button onClick={() => navigator.clipboard?.writeText('DEMO-CODE')}>예시 코드 복사</button>
        <button onClick={() => setAuthState('예시 인증 페이지는 열지 않습니다.')}>인증 페이지 열기</button></div></PrototypeModal>}
    {modal === 'history' && <PrototypeModal title="지침 변경 이력" onClose={() => setModal('')} footer={<button onClick={() => setModal('')}>닫기</button>}>
      {(data.instructionDocs?.[selectedInstruction]?.history || []).map((time, index) => <p key={index}>{time} · 이관리 · 내용 저장</p>)}
      {!data.instructionDocs?.[selectedInstruction]?.history?.length && <PrototypeEmpty>저장된 변경 이력이 없습니다.</PrototypeEmpty>}</PrototypeModal>}
    {modal === 'rule' && <PrototypeModal title={`가드레일 규칙 ${editing ? '수정' : '등록'}`} onClose={() => setModal('')} footer={<><button onClick={() => setModal('')}>취소</button><button className="primary" form="prototype-rule-form">저장</button></>}>
      <form id="prototype-rule-form" className="prototype-form-grid" onSubmit={event => { event.preventDefault(); const fields = Object.fromEntries(new FormData(event.currentTarget).entries())
        const rule = { ...editing, ...fields, id: editing?.id || `g${Date.now()}`, priority: Number(fields.priority), enabledYn: true, updatedAt: new Date().toISOString().slice(0, 10) }
        setData(current => ({ ...current, guardrails: editing ? current.guardrails.map(item => item.id === editing.id ? rule : item) : [...current.guardrails, rule] })); setModal('') }}>
        <label>규칙명<input name="name" defaultValue={editing?.name || ''} required /></label><label>검사 대상<select name="target" defaultValue={editing?.target || '이메일'}>{['IP 주소', '사용자 ID', '이메일', '개인정보', '서버 주소', 'DB 연결정보', '인증정보', '로그', '소스 코드', '첨부파일'].map(value => <option key={value}>{value}</option>)}</select></label>
        <label>검사 방식<select name="type" defaultValue={editing?.type || 'REGEX'}><option>REGEX</option><option>KEYWORD</option><option>COLUMN</option><option>FILE_PATH</option><option>LENGTH</option></select></label>
        <label>처리 방식<select name="action" defaultValue={editing?.action || 'MASK'}><option>MASK</option><option>REPLACE</option><option>BLOCK</option></select></label>
        <label>패턴<input name="pattern" defaultValue={editing?.pattern || ''} /></label><label>우선순위<input name="priority" type="number" defaultValue={editing?.priority || 10} /></label></form></PrototypeModal>}
    {modal === 'mock-connection' && <PrototypeModal title="Mock 연결 테스트" onClose={() => setModal('')} footer={<button onClick={() => setModal('')}>닫기</button>}>
      <p>화면 흐름만 확인했습니다. 실제 외부 도구에는 연결하지 않았습니다.</p></PrototypeModal>}
  </>
}
