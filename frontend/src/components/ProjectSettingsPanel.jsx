import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { catalog, saveCatalog } from '../api/catalog.js'
import { useAuth } from '../state/AuthContext.jsx'

const sections = [
  { type: 'DB', label: 'DB 설정', defaultGroup: 'MAIN_DB' },
  { type: 'SERVER', label: '서버 설정', defaultGroup: 'WAS_01' }
]

export default function ProjectSettingsPanel({ projectId }) {
  const { token, user } = useAuth()
  const queryClient = useQueryClient()
  const [environmentType, setEnvironmentType] = useState('DEV')
  const [draft, setDraft] = useState({})
  const settingsKey = ['project-settings', user?.id, projectId]
  const settings = useQuery({
    queryKey: settingsKey,
    queryFn: () => catalog(token, 'projectSettings', { projectId })
  })
  const definitions = useQuery({
    queryKey: ['setting-codes', user?.id, 'active'],
    queryFn: () => catalog(token, 'settingCodes', { useYn: true })
  })
  const codes = definitions.data || []
  const rows = (settings.data || []).filter(row => row.environmentType === environmentType)
  const environmentDraft = draft[environmentType] || {}
  const groups = sections.flatMap(section => {
    const sectionCodes = codes.filter(code => code.settingType === section.type)
      .sort((a, b) => a.sortOrder - b.sortOrder)
    if (!sectionCodes.length) return []

    const ids = new Set(sectionCodes.map(code => code.id))
    const sectionRows = rows.filter(row => ids.has(row.settingCodeId))
    const groupNames = [...new Set(sectionRows.map(row => row.settingGroupCode))]
    return (groupNames.length ? groupNames : [section.defaultGroup]).map(name => ({
      name, label: section.label, type: section.type,
      fields: sectionCodes.map(code => ({
        key: `${name}:${code.id}`,
        code,
        row: sectionRows.find(row => row.settingGroupCode === name && row.settingCodeId === code.id)
      }))
    }))
  })
  const changes = groups.flatMap(group => group.fields.flatMap(({ key, code, row }) => {
    const value = environmentDraft[key]
    if (value === undefined || value === (row?.settingValue ?? '')) return []
    return [{ key, code, row, group: group.name, value }]
  }))
  const save = useMutation({
    mutationFn: async () => {
      const results = await Promise.allSettled(changes.map(({ code, row, group, value }) =>
        saveCatalog(token, 'projectSettings', {
          projectId, environmentType, settingGroupCode: group, settingCodeId: code.id,
          settingValue: value.trim() ? value : null
        }, row?.id)
      ))
      return results.map((result, index) => {
        const { key, code, group } = changes[index]
        return { ...result, field: { key, code, group } }
      })
    },
    onSuccess: async results => {
      await queryClient.invalidateQueries({ queryKey: settingsKey })
      setDraft(current => {
        const remaining = { ...current[environmentType] }
        for (const result of results) {
          if (result.status === 'fulfilled') delete remaining[result.field.key]
        }
        return { ...current, [environmentType]: remaining }
      })
    },
    gcTime: 0
  })

  function update(key, value) {
    save.reset()
    setDraft(current => ({
      ...current, [environmentType]: { ...current[environmentType], [key]: value }
    }))
  }

  if (settings.isPending || definitions.isPending) return <p className="prototype-muted">설정을 불러오는 중입니다.</p>
  const failure = settings.error || definitions.error
  if (failure) return <p className="error" role="alert">{failure.message}</p>
  const saveFailures = save.data?.filter(result => result.status === 'rejected') || []

  return <>
    <div className="prototype-section-head"><h3>DB 및 서버 설정</h3>
      <label className="prototype-field">환경<select value={environmentType} disabled={save.isPending} onChange={event => {
        save.reset()
        setEnvironmentType(event.target.value)
      }}>
        <option value="COMMON">공통</option><option value="DEV">개발</option><option value="PROD">운영</option>
      </select></label>
    </div>
    {groups.length ? groups.map(group => <section key={`${group.type}:${group.name}`} className="ped-card">
      <div className="ped-card-title"><h3>{group.label}</h3><span>{group.name}</span></div>
      <div className="prototype-form-grid">{group.fields.map(({ key, code, row }) =>
        <label key={key}>{code.settingName}{code.requiredYn ? ' *' : ''}
          <input type={code.encryptYn ? 'password' : 'text'}
            inputMode={code.valueType === 'INTEGER' ? 'numeric' : undefined}
            autoComplete={code.encryptYn ? 'new-password' : undefined}
            placeholder={code.encryptYn && row ? '비워 두면 기존 값 유지' : code.defaultValue ?? undefined}
            value={environmentDraft[key] ?? row?.settingValue ?? ''}
            disabled={save.isPending} onChange={event => update(key, event.target.value)} />
          {row && !row.useYn && <small>미사용 설정</small>}
        </label>
      )}</div>
    </section>) : <p className="prototype-muted">등록된 DB 및 서버 설정 항목이 없습니다.</p>}
    {saveFailures.map(({ field, reason }) => <p key={field.key} className="error" role="alert">
      {field.group} · {field.code.settingName} — {reason.message}
    </p>)}
    {save.isSuccess && !saveFailures.length && <p role="status">설정을 저장했습니다.</p>}
    <div className="prototype-inline-actions">
      <button className="primary" type="button" disabled={save.isPending || !changes.length}
        onClick={() => save.mutate()}>{save.isPending ? '저장 중...' : '설정 저장'}</button>
    </div>
  </>
}
