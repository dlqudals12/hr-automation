import React, { useEffect, useState } from 'react'
import { catalog, changeCatalogUse } from '../api/catalog.js'
import { catalogLabels } from '../interfaces/navigation.js'
import { useAuth } from '../state/AuthContext.jsx'
import PageHeader from '../components/PageHeader.jsx'
import CatalogForm from '../components/CatalogForm.jsx'

export default function CatalogPage() {
  const type = 'users'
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
    if (user?.roleType !== 'ADMIN') { setLoading(false); return () => { active = false } }
    catalog(token, type).then(result => active && setItems(result))
      .catch(failure => active && setError(failure.message))
      .finally(() => active && setLoading(false))
    return () => { active = false }
  }, [token, user?.roleType, refresh])

  const label = catalogLabels[type]
  const section = '사용자 관리'
  const admin = user?.roleType === 'ADMIN'
  return <><PageHeader section={section} title={label} description={`${label} 정보를 확인합니다.`}
    action={admin && <button className="primary" onClick={() => setEditing(null)}>+ {label} 등록</button>} />
    {error && <p className="error" role="alert">{error}</p>}
    {selected && <section className="panel detail-panel"><button onClick={() => setSelected(null)}>← 목록으로</button>
      <h2>{selected.userName}</h2>
      <dl>{Object.entries(selected).filter(([key]) => key !== 'password').map(([key, value]) =>
        <React.Fragment key={key}><dt>{key}</dt><dd>{String(value ?? '')}</dd></React.Fragment>)}</dl>
      {admin && <><button className="primary" onClick={() => setEditing(selected)}>수정</button>
        <button onClick={async () => {
          try {
            await changeCatalogUse(token, type, selected.id, !selected.useYn)
            setSelected({ ...selected, useYn: !selected.useYn })
            setRefresh(value => value + 1)
          } catch (failure) { setError(failure.message) }
        }}>{selected.useYn ? '사용 중지' : '사용'}</button></>}</section>}
    {admin ? <section className="panel"><h2>{label} 목록</h2>{loading ? <p className="empty">불러오는 중...</p>
      : items.length === 0 ? <p className="empty">표시할 항목이 없습니다.</p>
      : <div className="table-wrap"><table><thead><tr><th>ID</th><th>이름</th><th>상태</th></tr></thead><tbody>
        {items.map(item => <tr className="clickable" key={item.id} onClick={() => setSelected(item)}><td>{item.id}</td><td>{item.userName}</td>
          <td>{item.useYn ? '사용' : '미사용'}</td></tr>)}
      </tbody></table></div>}</section> : <section className="panel"><h2>내 계정</h2><p>{user?.userName}</p></section>}
    {editing !== undefined && <CatalogForm type={type} item={editing} onClose={() => setEditing(undefined)}
      onSaved={result => { setEditing(undefined); setSelected(result || null); setRefresh(value => value + 1) }} />}
  </>
}
