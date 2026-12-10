import React, { useEffect, useState } from 'react'
import { useParams } from 'react-router'
import { catalog } from '../api/catalog.js'
import { catalogLabels } from '../interfaces/navigation.js'
import { useAuth } from '../state/AuthContext.jsx'
import PageHeader from '../components/PageHeader.jsx'
import CatalogForm from '../components/CatalogForm.jsx'

export default function CatalogPage() {
  const { type } = useParams()
  const { token, user } = useAuth()
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [editing, setEditing] = useState(undefined)
  const [selected, setSelected] = useState(null)
  const [refresh, setRefresh] = useState(0)

  useEffect(() => {
    let active = true
    setLoading(true)
    catalog(token, type).then(result => active && setItems(result))
      .catch(failure => active && setError(failure.message))
      .finally(() => active && setLoading(false))
    return () => { active = false }
  }, [token, type, refresh])

  const label = catalogLabels[type] || '업무 정보'
  const section = ['users', 'teams', 'groups'].includes(type) ? '시스템 관리' : 'HR 운영'
  const admin = user?.role === 'ADMIN'
  return <><PageHeader section={section} title={label} description={`${label} 정보를 확인합니다.`}
    action={admin && <button className="primary" onClick={() => setEditing(null)}>+ {label} 등록</button>} />
    {error && <p className="error" role="alert">{error}</p>}
    {selected && <section className="panel detail-panel"><button onClick={() => setSelected(null)}>← 목록으로</button>
      <h2>{selected.customerName || selected.projectName || selected.userName || selected.teamName || selected.groupName}</h2>
      <dl>{Object.entries(selected).filter(([key]) => key !== 'password').map(([key, value]) =>
        <React.Fragment key={key}><dt>{key}</dt><dd>{String(value ?? '')}</dd></React.Fragment>)}</dl>
      {admin && <button className="primary" onClick={() => setEditing(selected)}>수정</button>}</section>}
    <section className="panel"><h2>{label} 목록</h2>{loading ? <p className="empty">불러오는 중...</p>
      : items.length === 0 ? <p className="empty">표시할 항목이 없습니다.</p>
      : <div className="table-wrap"><table><thead><tr><th>ID</th><th>이름</th><th>상태</th></tr></thead><tbody>
        {items.map(item => <tr className="clickable" key={item.id} onClick={() => setSelected(item)}><td>{item.id}</td><td>{item.customerName || item.projectName || item.userName || item.teamName || item.groupName}</td>
          <td>{item.enabledYn ? '사용' : '미사용'}</td></tr>)}
      </tbody></table></div>}</section>
    {editing !== undefined && <CatalogForm type={type} item={editing} onClose={() => setEditing(undefined)}
      onSaved={result => { setEditing(undefined); setSelected(result || null); setRefresh(value => value + 1) }} />}
  </>
}
