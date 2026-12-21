import { useEffect, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { agentAccountApi } from '../api/agentAccount.js'
import PageHeader from '../components/PageHeader.jsx'
import { WorkModal } from '../components/WorkUi.jsx'
import { agentAccountScopeLabels, agentAuthStatusLabels, agentTypeLabels } from '../interfaces/agentAccount.js'
import { sseEventType } from '../interfaces/sse.js'
import { useAuth } from '../state/AuthContext.jsx'

/** 실제 Codex 계정 API와 Device Code 인증 상태를 표시한다. */
export default function AgentAccountPage() {
  const { token, user } = useAuth()
  const queryClient = useQueryClient()
  const [accountName, setAccountName] = useState('')
  const [accountScope, setAccountScope] = useState('PERSONAL')
  const [editing, setEditing] = useState(null)
  const [formOpen, setFormOpen] = useState(false)
  const [deviceCode, setDeviceCode] = useState(null)
  const [authDialogOpen, setAuthDialogOpen] = useState(false)
  const [copyMessage, setCopyMessage] = useState('')
  const [error, setError] = useState('')
  const queryKey = ['agent-accounts', user?.id]
  const accounts = useQuery({
    queryKey,
    queryFn: () => agentAccountApi.list(token)
  })
  const save = useMutation({
    mutationFn: () => editing
      ? agentAccountApi.update(token, editing.id, accountName.trim(), accountScope)
      : agentAccountApi.register(token, accountName.trim(), accountScope),
    onSuccess: () => {
      setAccountName('')
      setAccountScope('PERSONAL')
      setEditing(null)
      setFormOpen(false)
      setError('')
      queryClient.invalidateQueries({ queryKey })
    },
    onError: failure => setError(failure.message)
  })

  useEffect(() => {
    function onSse(event) {
      if (event.detail?.type !== sseEventType.AGENT_ACCOUNT_AUTH_CHANGED) return
      queryClient.invalidateQueries({ queryKey })
      if (event.detail.contents?.authStatus !== 'AUTHENTICATING') {
        setDeviceCode(null)
        setAuthDialogOpen(false)
      }
    }

    window.addEventListener('hr:sse', onSse)
    return () => window.removeEventListener('hr:sse', onSse)
  }, [queryClient, user?.id])

  async function run(action) {
    setError('')
    try {
      await action()
      await queryClient.invalidateQueries({ queryKey })
      return true
    } catch (failure) {
      setError(failure.message)
      return false
    }
  }

  function edit(item) {
    setEditing(item)
    setAccountName(item?.accountName || '')
    setAccountScope(item?.accountScope || 'PERSONAL')
    setFormOpen(true)
  }

  async function startAuth(item) {
    await run(async () => {
      const code = await agentAccountApi.startAuth(token, item.id)
      setDeviceCode({ ...code, accountId: item.id, accountName: item.accountName })
      setCopyMessage('')
      setAuthDialogOpen(true)
    })
  }

  async function completeAuth(accountId) {
    if (await run(() => agentAccountApi.completeAuth(token, accountId))) {
      setDeviceCode(null)
      setAuthDialogOpen(false)
    }
  }

  async function cancelAuth(accountId) {
    if (await run(() => agentAccountApi.cancelAuth(token, accountId))) {
      setDeviceCode(null)
      setAuthDialogOpen(false)
    }
  }

  function copyCode() {
    if (!deviceCode?.userCode) return
    const text = document.createElement('textarea')
    text.value = deviceCode.userCode
    text.setAttribute('readonly', '')
    text.style.position = 'fixed'
    text.style.opacity = '0'
    document.body.appendChild(text)
    let copied = false
    try {
      text.select()
      copied = document.execCommand('copy')
    } catch {
      copied = false
    } finally {
      text.remove()
    }
    if (copied) {
      setCopyMessage('인증 코드를 클립보드에 복사했습니다.')
      return
    }
    if (navigator.clipboard?.writeText) {
      navigator.clipboard.writeText(deviceCode.userCode)
        .then(() => setCopyMessage('인증 코드를 클립보드에 복사했습니다.'))
        .catch(() => setCopyMessage('자동 복사에 실패했습니다. 코드를 직접 복사해 주세요.'))
      return
    }
    setCopyMessage('자동 복사에 실패했습니다. 코드를 직접 복사해 주세요.')
  }

  return <>
    <PageHeader section="AI 관리" title="AI 계정 관리" description="Codex 계정을 등록하고 사용자 PC에서 인증합니다."
      action={<button className="primary" onClick={() => edit(null)}>+ 계정 등록</button>} />
    {error && <p className="error" role="alert">{error}</p>}
    <section className="prototype-section">
      <div className="prototype-section-head"><h2>AI 계정 목록 <small>{(accounts.data || []).length}건</small></h2>
        <button onClick={() => accounts.refetch()}>새로고침</button></div>
      {accounts.error && <p className="error" role="alert">{accounts.error.message}</p>}
      {accounts.isPending ? <p className="empty">계정을 불러오는 중입니다.</p>
        : !(accounts.data || []).length ? <p className="empty">등록된 계정이 없습니다.</p>
          : <div className="prototype-table-wrap agent-account-table-wrap" role="region" aria-label="AI 계정 목록 표" tabIndex={0}>
            <table><thead><tr>
            <th>계정명</th><th>사용 범위</th><th>Agent</th><th>인증 계정</th><th>인증 상태</th><th>기본 사용량</th><th>추가 사용량</th><th>사용</th><th>관리</th>
          </tr></thead><tbody>{accounts.data.map(item => <tr key={item.id}>
            <td>{item.accountName}</td><td>{agentAccountScopeLabels[item.accountScope] || '-'}</td>
            <td>{agentTypeLabels[item.agentType] || item.agentType}</td>
            <td>{item.accountEmail || '-'}</td><td>{agentAuthStatusLabels[item.authStatus] || item.authStatus}</td>
            <td>{item.primaryUsedPercent == null ? '-' : `${item.primaryUsedPercent}%`}
              {item.primaryResetAt && <small>초기화 {item.primaryResetAt.replace('T', ' ').slice(0, 16)}</small>}</td>
            <td>{item.secondaryUsedPercent == null ? '-' : `${item.secondaryUsedPercent}%`}
              {item.secondaryResetAt && <small>초기화 {item.secondaryResetAt.replace('T', ' ').slice(0, 16)}</small>}</td>
            <td>{item.useYn ? '사용' : '중지'}</td><td><div className="agent-account-actions">
              {item.manageable ? <>
              {item.authStatus === 'AUTHENTICATING'
                ? <>
                  {deviceCode?.accountId === item.id && <button onClick={() => setAuthDialogOpen(true)}>인증 안내</button>}
                  <button onClick={() => completeAuth(item.id)}>인증 완료 확인</button>
                  <button onClick={() => cancelAuth(item.id)}>인증 취소</button>
                </>
                : <button onClick={() => startAuth(item)} disabled={!item.useYn}>계정 연동</button>}
              <button onClick={() => edit(item)}>수정</button>
              <button onClick={() => run(() => agentAccountApi.changeUse(token, item.id, !item.useYn))}>
                {item.useYn ? '사용 중지' : '사용'}</button>
              <button disabled={item.authStatus === 'AUTHENTICATING'} onClick={() => {
                if (window.confirm(`${item.accountName} 계정을 삭제할까요?`)) run(() => agentAccountApi.remove(token, item.id))
              }}>삭제</button>
              </> : <span className="prototype-muted">-</span>}
            </div></td>
          </tr>)}</tbody></table></div>}
    </section>
    {deviceCode && authDialogOpen && <WorkModal title="Codex 계정 인증" onClose={() => setAuthDialogOpen(false)}
      footer={<><button onClick={() => cancelAuth(deviceCode.accountId)}>인증 취소</button>
        <button className="primary" onClick={() => completeAuth(deviceCode.accountId)}>인증 완료 확인</button></>}>
      <div className="agent-auth-dialog">
        <p><strong>{deviceCode.accountName}</strong> 계정을 연결합니다. 인증 페이지에서 아래 코드를 입력하세요.</p>
        <a className="prototype-button primary agent-auth-open" href={deviceCode.verificationUri}
          target="_blank" rel="noopener noreferrer" onClick={copyCode}>인증하기 ↗</a>
        <span className="prototype-muted">인증하기를 누르면 코드를 복사하고 인증 페이지를 새 탭으로 엽니다.</span>
        <button type="button" className="agent-device-copy" onClick={copyCode}
          aria-label="인증 코드 복사" title="클릭하여 코드 복사">{deviceCode.userCode}<span>복사</span></button>
        <p className="prototype-muted">코드 만료: {deviceCode.expiresAt?.replace('T', ' ').slice(0, 19)}</p>
        <p className="agent-auth-copy-message" role="status">{copyMessage || '코드를 눌러서 다시 복사할 수 있습니다.'}</p>
      </div>
    </WorkModal>}
    {formOpen && <WorkModal title={editing ? 'AI 계정 수정' : 'AI 계정 등록'} onClose={() => setFormOpen(false)}
      footer={<><button onClick={() => setFormOpen(false)}>취소</button><button className="primary" form="agent-account-form" type="submit" disabled={save.isPending}>
        {editing ? '저장' : '등록'}</button></>}>
      <form id="agent-account-form" className="prototype-form-grid" onSubmit={event => { event.preventDefault(); if (accountName.trim()) save.mutate() }}>
        <label className="span-two">계정명<input value={accountName} maxLength={125} required
          onChange={event => setAccountName(event.target.value)} placeholder="예: 회사 Codex 계정" /></label>
        <label className="span-two">사용 범위<select value={accountScope} onChange={event => setAccountScope(event.target.value)}>
          <option value="PERSONAL">{agentAccountScopeLabels.PERSONAL}</option>
          <option value="COMPANY">{agentAccountScopeLabels.COMPANY}</option>
        </select></label>
      </form>
    </WorkModal>}
  </>
}
