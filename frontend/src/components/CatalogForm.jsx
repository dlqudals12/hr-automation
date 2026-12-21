import { useEffect, useState } from 'react'
import { catalog, catalogDetail, saveCatalog } from '../api/catalog.js'
import { catalogConfigs, catalogPayload } from '../interfaces/catalog.js'
import { useAuth } from '../state/AuthContext.jsx'
import ProjectGitPanel from './ProjectGitPanel.jsx'
import ProjectSettingsPanel from './ProjectSettingsPanel.jsx'

export default function CatalogForm({ type, item, readOnly = false, onClose, onSaved, onToggleUse }) {
  const { token, user } = useAuth()
  const config = catalogConfigs[type]
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)
  const [tab, setTab] = useState('basic')
  const [options, setOptions] = useState({})
  const [values, setValues] = useState(item || {
    roleType: 'USER', environmentType: 'COMMON', settingGroupCode: 'DEFAULT', sortOrder: 0
  })
  const teamId = values.teamId || ''
  const customerId = values.customerId || ''

  useEffect(() => {
    if (type !== 'projects' || !item?.groupId) return
    catalogDetail(token, 'groups', item.groupId).then(group =>
      setValues(current => ({ ...current, teamId: group.teamId })))
      .catch(failure => setError(failure.message))
  }, [token, type, item?.groupId])

  useEffect(() => {
    if (readOnly) return
    let active = true
    const sources = [...new Set(config.fields.filter(field => field.source).map(field => field.source))]
    Promise.all(sources.map(async source => {
      if (source === 'groups' && !teamId) return [source, []]
      if (source === 'managers' && !customerId) return [source, []]
      const params = source === 'groups' ? { teamId } : source === 'managers' ? { customerId } :
        source === 'categories' ? { page: 0, size: 100 } : {}
      const result = await catalog(token, source, params)
      return [source, Array.isArray(result) ? result : result?.content || []]
    })).then(entries => { if (active) setOptions(Object.fromEntries(entries)) })
      .catch(failure => { if (active) setError(failure.message) })
    return () => { active = false }
  }, [token, type, teamId, customerId, readOnly])

  async function submit(event) {
    event.preventDefault()
    if (readOnly || tab !== 'basic') return
    setError('')
    const fields = new FormData(event.currentTarget)
    if (type === 'users' && !item && fields.get('password') !== fields.get('passwordConfirm')) {
      setError('비밀번호와 비밀번호 확인이 일치하지 않습니다.')
      return
    }
    fields.delete('passwordConfirm')
    setSaving(true)
    try {
      await saveCatalog(token, type, catalogPayload(type, fields, item), item?.id)
      onSaved()
    } catch (failure) {
      setError(failure.message)
    } finally {
      setSaving(false)
    }
  }

  async function toggleUse() {
    setError('')
    try {
      const updated = await onToggleUse(values)
      setValues(updated)
    } catch (failure) {
      setError(failure.message)
    }
  }

  return <div className="prototype-modal-backdrop" role="presentation" onMouseDown={event => {
    if (event.target === event.currentTarget) onClose()
  }}><form className={`prototype-modal catalog-dialog ${type === 'projects' && item ? 'project-dialog' : ''}`} onSubmit={submit}>
    <header><h2>{config.label} {item ? readOnly ? '조회' : '수정' : '등록'}</h2><button type="button" aria-label="닫기" onClick={onClose}>✕</button></header>
    {type === 'projects' && item && <nav className="project-dialog-tabs" aria-label="프로젝트 상세 메뉴">
      <button type="button" className={tab === 'basic' ? 'active' : ''} onClick={() => setTab('basic')}>기본 정보</button>
      <button type="button" className={tab === 'git' ? 'active' : ''} onClick={() => setTab('git')}>Git 저장소</button>
      {!readOnly && user?.roleType === 'ADMIN' &&
        <button type="button" className={tab === 'settings' ? 'active' : ''} onClick={() => setTab('settings')}>설정</button>}
    </nav>}
    <div className="prototype-modal-body">
      {tab === 'settings' && type === 'projects' && item ? <ProjectSettingsPanel projectId={item.id} />
        : tab === 'git' && type === 'projects' && item ? <ProjectGitPanel projectId={item.id} readOnly={readOnly} /> : <>
      {item && <div className="catalog-user-summary">
        <div><span>{config.label} ID</span><strong>{item.id}</strong></div>
        <div><span>{type === 'users' ? '로그인 ID' : config.label + '명'}</span>
          <strong>{type === 'users' ? item.loginId : item[config.name] || '-'}</strong></div>
        <div><span>사용 상태</span><strong>{values.useYn ? '사용' : '미사용'}</strong></div>
      </div>}
      <div className="prototype-form-grid">
      {config.fields.filter(field => !item || !field.createOnly).map(field => <label key={field.name}>
        {field.type === 'checkbox' ? <span className="catalog-checkbox"><input name={field.name} type="checkbox"
          defaultChecked={Boolean(item?.[field.name])} disabled={readOnly} /> {field.label}</span> : <>{field.label}
          {readOnly ? <input value={String(values[field.name] ?? '-')} disabled /> : field.source || field.options ? <select name={field.name} required={field.required}
            disabled={readOnly || Boolean(item && ((type === 'groups' && field.name === 'teamId') ||
              (type === 'managers' && field.name === 'customerId')))}
            value={values[field.name] ?? ''} onChange={event => setValues(current => ({ ...current,
              [field.name]: event.target.value,
              ...(field.name === 'teamId' ? { groupId: '' } : {}),
              ...(field.name === 'customerId' ? { customerManagerId: '' } : {})
            }))}><option value="">선택</option>
            {(field.options || options[field.source] || []).map(value => {
              const option = typeof value === 'string' ? { id: value, name: value } : value
              const sourceConfig = catalogConfigs[field.source]
              return <option key={option.id} value={option.id}>{sourceConfig ? option[sourceConfig.name] || option.id : option.name}</option>
            })}</select> : <input name={field.name} type={field.type || 'text'} required={field.required}
            minLength={field.minLength} autoComplete={field.type === 'password' ? 'new-password' : undefined}
            defaultValue={item?.[field.name] ?? ''} disabled={readOnly} />}</>}
      </label>)}
      </div>{error && <p className="error" role="alert">{error}</p>}</>}
    </div>
    <footer>{tab === 'basic' && onToggleUse && item && <button type="button" onClick={toggleUse} disabled={saving}>
      {values.useYn ? '사용 중지' : '사용'}</button>}
      <button type="button" onClick={onClose}>닫기</button>{tab === 'basic' && !readOnly && <button className="primary" disabled={saving} type="submit">
      {saving ? '저장 중...' : '저장'}</button>}</footer>
  </form></div>
}
