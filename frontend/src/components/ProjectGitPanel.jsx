import { useEffect, useState } from 'react'
import { changeGitRepositoryUse, cloneGitRepository, gitHistory, gitRepositories, gitRepository,
  saveGitRepository } from '../api/git.js'
import { emptyGitRepository, gitRepositoryPayload, gitSyncLabels } from '../interfaces/git.js'
import { useAuth } from '../state/AuthContext.jsx'

export default function ProjectGitPanel({ projectId, readOnly }) {
  const { token, user } = useAuth()
  const canManage = user?.roleType === 'ADMIN' && !readOnly
  const [repositories, setRepositories] = useState([])
  const [selectedId, setSelectedId] = useState('')
  const [details, setDetails] = useState(null)
  const [form, setForm] = useState({ ...emptyGitRepository })
  const [history, setHistory] = useState([])
  const [environmentType, setEnvironmentType] = useState('PROD')
  const [gitUsername, setGitUsername] = useState('')
  const [gitPassword, setGitPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  async function reload(preferredId = selectedId) {
    const rows = await gitRepositories(token, projectId)
    setRepositories(rows || [])
    const id = preferredId && rows?.some(row => row.id === preferredId) ? preferredId : rows?.[0]?.id || ''
    setSelectedId(id)

    if (!id) {
      setDetails(null)
      setHistory([])
      setForm({ ...emptyGitRepository })
      return
    }

    const [record, events] = await Promise.all([
      gitRepository(token, projectId, id), gitHistory(token, projectId, id)
    ])
    setDetails(record)
    setHistory(events || [])
    setForm({ ...emptyGitRepository, ...record })
    setEnvironmentType(record.devBranch ? 'DEV' : 'PROD')
  }

  useEffect(() => {
    let active = true
    setLoading(true)
    gitRepositories(token, projectId).then(rows => {
      if (!active) return
      setRepositories(rows || [])
      if (rows?.length) setSelectedId(rows[0].id)
    }).catch(failure => { if (active) setError(failure.message) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [token, projectId])

  useEffect(() => {
    if (!selectedId) return
    let active = true
    Promise.all([gitRepository(token, projectId, selectedId), gitHistory(token, projectId, selectedId)])
      .then(([record, events]) => {
        if (!active) return
        setDetails(record)
        setHistory(events || [])
        setForm({ ...emptyGitRepository, ...record })
        setEnvironmentType(record.devBranch ? 'DEV' : 'PROD')
      }).catch(failure => { if (active) setError(failure.message) })
    return () => { active = false }
  }, [token, projectId, selectedId])

  async function save() {
    setSaving(true)
    setError('')
    setMessage('')
    try {
      await saveGitRepository(token, gitRepositoryPayload(projectId, form))
      await reload(form.id)
      setMessage('Git 저장소 설정을 저장했습니다.')
    } catch (failure) { setError(failure.message) }
    finally { setSaving(false) }
  }

  async function toggleUse() {
    setSaving(true)
    setError('')
    try {
      await changeGitRepositoryUse(token, { id: details.id, projectId, useYn: !details.useYn })
      await reload(details.id)
    } catch (failure) { setError(failure.message) }
    finally { setSaving(false) }
  }

  async function clone() {
    setSaving(true)
    setError('')
    setMessage('')
    try {
      await cloneGitRepository(token, { gitRepositoryId: details.id, projectId, environmentType,
        username: gitUsername || null, password: gitPassword || null })
      setMessage('Git 복제가 완료되고 카테고리 분석 세션이 준비되었습니다.')
    } catch (failure) { setError(failure.message) }
    finally {
      setGitUsername('')
      setGitPassword('')
      try { await reload(details.id) } catch (failure) { setError(failure.message) }
      setSaving(false)
    }
  }

  const editable = canManage && (!details || ['NOT_CLONED', 'FAILED'].includes(details.syncStatus))

  return <section className="project-git-panel">
    <div className="project-git-toolbar">
      <h3>Git 저장소 <small>{repositories.length}건</small></h3>
      <div><button type="button" onClick={() => reload().catch(failure => setError(failure.message))}>새로고침</button>
        {canManage && <button type="button" onClick={() => {
          setSelectedId(''); setDetails(null); setHistory([]); setForm({ ...emptyGitRepository }); setError(''); setMessage('')
        }}>+ 저장소 등록</button>}</div>
    </div>
    {loading ? <p className="empty">Git 저장소를 불러오는 중입니다.</p> : <div className="project-git-layout">
      <div className="project-git-list">
        {repositories.length === 0 && <p className="empty">등록된 Git 저장소가 없습니다.</p>}
        {repositories.map(repository => <button type="button" key={repository.id}
          className={selectedId === repository.id ? 'active' : ''} onClick={() => { setSelectedId(repository.id); setError(''); setMessage('') }}>
          <strong>{repository.repositoryName}</strong><span>{gitSyncLabels[repository.syncStatus] || repository.syncStatus}</span>
        </button>)}
      </div>
      <div className="project-git-detail">
        <div className="project-git-heading"><h3>{details ? '저장소 정보' : '새 저장소'}</h3>
          {details && <span>{gitSyncLabels[details.syncStatus] || details.syncStatus}</span>}</div>
        <div className="project-git-fields">
          {[['repositoryName', '저장소명'], ['repositoryUrl', '원격 주소'], ['devBranch', '개발 브랜치'],
            ['prodBranch', '운영 브랜치'], ['description', '설명'], ['sortOrder', '표시 순서']].map(([key, label]) =>
            <label key={key}>{label}<input value={form[key] ?? ''} disabled={!editable} type={key === 'sortOrder' ? 'number' : 'text'}
              onChange={event => setForm(current => ({ ...current, [key]: event.target.value }))} /></label>)}
        </div>
        {details && <dl className="project-git-meta">
          <div><dt>사용 여부</dt><dd>{details.useYn ? '사용' : '미사용'}</dd></div>
          <div><dt>로컬 경로</dt><dd>{details.localPath || '-'}</dd></div>
          <div><dt>현재 브랜치</dt><dd>{details.currentBranch || '-'}</dd></div>
          <div><dt>마지막 커밋</dt><dd>{details.lastCommitHash || '-'}</dd></div>
          <div><dt>마지막 동기화</dt><dd>{details.lastSyncedAt || '-'}</dd></div>
        </dl>}
        {canManage && <div className="project-git-actions">
          {editable && <button type="button" className="primary" disabled={saving || !form.repositoryName || !form.repositoryUrl || !form.prodBranch}
            onClick={save}>{saving ? '처리 중...' : '설정 저장'}</button>}
          {details && <button type="button" disabled={saving} onClick={toggleUse}>{details.useYn ? '사용 중지' : '사용'}</button>}
        </div>}
        {details && <div className="project-git-clone"><h3>저장소 복제</h3>
          <p>서버의 프로젝트 폴더로 복제합니다. HTTPS 비공개 저장소는 이번 복제에 사용할 ID와 비밀번호 또는 액세스 토큰을 입력하세요. 입력값은 저장하지 않습니다.</p>
          <div className="project-git-credentials">
            <label>Git 사용자 ID<input autoComplete="off" value={gitUsername} disabled={!canManage || saving}
              onChange={event => setGitUsername(event.target.value)} /></label>
            <label>비밀번호 또는 액세스 토큰<input type="password" autoComplete="new-password"
              value={gitPassword} disabled={!canManage || saving}
              onChange={event => setGitPassword(event.target.value)} /></label>
          </div>
          <div><select aria-label="복제 환경" value={environmentType} disabled={!canManage || saving}
            onChange={event => setEnvironmentType(event.target.value)}>
            {details.devBranch && <option value="DEV">개발: {details.devBranch}</option>}
            <option value="PROD">운영: {details.prodBranch}</option>
          </select><button type="button" className="primary" onClick={clone}
            disabled={!canManage || saving || Boolean(gitUsername) !== Boolean(gitPassword) ||
              !details.useYn || !['NOT_CLONED', 'FAILED'].includes(details.syncStatus)}>
            {saving ? '처리 중...' : 'Git 복제'}</button></div>
        </div>}
        {details && <div className="project-git-history"><h3>작업 이력</h3>
          {history.length === 0 ? <p className="empty">작업 이력이 없습니다.</p> : history.map(event => <div key={event.id}>
            <strong>{event.actionType} · {event.environmentType || '-'} · {event.successYn ? '성공' : '실패'}</strong>
            <span>{event.completedAt || event.startedAt}</span><p>{event.errorMessage || event.resultContent || '-'}</p>
          </div>)}
        </div>}
      </div>
    </div>}
    {message && <p className="project-git-message" role="status">{message}</p>}
    {error && <p className="error" role="alert">{error}</p>}
  </section>
}
