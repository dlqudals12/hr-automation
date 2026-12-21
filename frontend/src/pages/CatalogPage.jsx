import { useEffect, useState } from 'react'
import { useLocation } from 'react-router'
import { catalog, catalogDetail, changeCatalogUse } from '../api/catalog.js'
import { catalogConfigs } from '../interfaces/catalog.js'
import { menuItems } from '../interfaces/navigation.js'
import { useAuth } from '../state/AuthContext.jsx'
import PageHeader from '../components/PageHeader.jsx'
import CatalogForm from '../components/CatalogForm.jsx'

export default function CatalogPage({ type }) {
  const { token, user } = useAuth()
  const { pathname } = useLocation()
  const config = catalogConfigs[type]
  const optionalParent = type === 'groups' || type === 'managers'
  const admin = user?.roleType === 'ADMIN'
  const readOnly = pathname.startsWith('/catalog/') && ['customers', 'projects'].includes(type)
  const rowPopup = type === 'projects' || (admin && !readOnly && ['users', 'teams', 'groups', 'customers', 'managers'].includes(type))
  const [items, setItems] = useState([])
  const [parents, setParents] = useState([])
  const [parentId, setParentId] = useState('')
  const [appliedParentId, setAppliedParentId] = useState('')
  const [keyword, setKeyword] = useState('')
  const [search, setSearch] = useState('')
  const [searchVersion, setSearchVersion] = useState(0)
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(1)
  const [totalElements, setTotalElements] = useState(0)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [editing, setEditing] = useState(undefined)
  const [selected, setSelected] = useState(null)
  const [refresh, setRefresh] = useState(0)

  useEffect(() => {
    if (!config.parentSource) return
    let active = true
    catalog(token, config.parentSource).then(result => { if (active) setParents(result) })
      .catch(failure => { if (active) setError(failure.message) })
    return () => { active = false }
  }, [token, type])

  useEffect(() => {
    if (config.parent && !optionalParent && !appliedParentId) {
      setItems([])
      setTotalElements(0)
      setTotalPages(1)
      return
    }

    if (!admin && !readOnly) return
    let active = true
    setLoading(true)
    setError('')
    const params = { ...(config.parent && appliedParentId ? { [config.parent]: appliedParentId } : {}),
      ...(config.paged ? { page, size: 20, ...(search ? { keyword: search } : {}) } :
        search ? { [config.name]: search } : {}) }
    catalog(token, type, params).then(result => {
      if (!active) return
      setItems(Array.isArray(result) ? result : result?.content || [])
      setTotalPages(result?.totalPages || 1)
      setTotalElements(result?.totalElements ?? result?.length ?? 0)
    }).catch(failure => { if (active) setError(failure.message) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [token, type, optionalParent, appliedParentId, search, searchVersion, page, refresh, admin, readOnly])

  function applySearch() {
    setAppliedParentId(parentId)
    setSearch(keyword.trim())
    setPage(0)
    setSearchVersion(value => value + 1)
    setSelected(null)
  }

  function resetSearch() {
    setParentId('')
    setAppliedParentId('')
    setKeyword('')
    setSearch('')
    setPage(0)
    setSearchVersion(value => value + 1)
    setSelected(null)
  }

  async function openDetail(item) {
    setError('')
    try {
      const detail = type === 'categories' ? item : await catalogDetail(token, type, item.id,
        config.parent && appliedParentId ? { [config.parent]: appliedParentId } : {})
      if (rowPopup) setEditing(detail)
      else setSelected(detail)
    } catch (failure) { setError(failure.message) }
  }

  async function toggleUse() {
    try {
      await changeCatalogUse(token, type, selected.id, !selected.useYn, selected.projectId)
      setSelected({ ...selected, useYn: !selected.useYn })
      setRefresh(value => value + 1)
    } catch (failure) { setError(failure.message) }
  }

  async function togglePopupUse(item) {
    await changeCatalogUse(token, type, item.id, !item.useYn, item.projectId)
    const updated = { ...item, useYn: !item.useYn }
    setEditing(updated)
    setRefresh(value => value + 1)
    return updated
  }

  const section = menuItems.find(item => item.path === pathname)?.section || '시스템 관리'
  const fields = config.fields.filter(field => !field.createOnly && field.type !== 'password')

  return <><PageHeader section={section} title={`${config.label} ${readOnly ? '조회' : '관리'}`}
    description={`${config.label} 정보를 조회하고 관리합니다.`}
    action={admin && !readOnly && <button className="primary" onClick={() => setEditing(null)}>+ {config.label} 등록</button>} />
    {error && <p className="error" role="alert">{error}</p>}
    {!admin && !readOnly ? <section className="prototype-section"><p className="empty">관리자 권한이 필요한 화면입니다.</p></section> : <>
      <section className="prototype-filter compact">
        {config.parent && <label>{catalogConfigs[config.parentSource].label}<select value={parentId}
          onChange={event => setParentId(event.target.value)}>
          <option value="">{optionalParent ? '전체' : '선택'}</option>{parents.map(parent => <option key={parent.id} value={parent.id}>
            {parent[catalogConfigs[config.parentSource].name]}</option>)}</select></label>}
        <label>검색어<input value={keyword} onChange={event => setKeyword(event.target.value)}
          placeholder={`${config.label} 이름`} /></label>
        <button onClick={resetSearch}>초기화</button>
        <button className="primary" onClick={applySearch}>조회</button>
      </section>
      <section className="prototype-section"><div className="prototype-section-head"><h2>{config.label} 목록 <small>{totalElements}건</small></h2></div>
        {config.parent && !optionalParent && !appliedParentId ?
          <p className="empty">{catalogConfigs[config.parentSource].label}을 선택하고 조회하세요.</p> :
          loading ? <p className="empty">불러오는 중...</p> : items.length === 0 ?
          <p className="empty">표시할 항목이 없습니다.</p> : <div className="prototype-table-wrap"><table className="prototype-data-table">
          <thead><tr><th>ID</th><th>{config.label}명</th><th>{type === 'users' ? '로그인 ID' : '설명'}</th><th>상태</th>{!rowPopup && <th>관리</th>}</tr></thead>
            <tbody>{items.map(item => <tr key={item.id} className={rowPopup ? 'catalog-row-clickable' : ''}
              onClick={rowPopup ? () => openDetail(item) : undefined}><td>{item.id}</td><td>{item[config.name] || item.id}</td>
              <td>{type === 'users' ? item.loginId : item.description || '-'}</td><td>{item.useYn ? '사용' : '미사용'}</td>
              {!rowPopup && <td><button className="prototype-link-button" onClick={() => openDetail(item)}>상세</button></td>}</tr>)}</tbody>
          </table></div>}
        {config.paged && totalPages > 1 && <div className="pagination"><button disabled={page === 0} onClick={() => setPage(page - 1)}>이전</button>
          <span>{page + 1} / {totalPages}</span><button disabled={page + 1 >= totalPages} onClick={() => setPage(page + 1)}>다음</button></div>}
      </section>
      {selected && <section className="prototype-section prototype-catalog-detail"><div className="prototype-section-head">
        <h2>{config.label} 상세</h2><div><button onClick={() => setSelected(null)}>닫기</button>{admin && !readOnly && <>
          <button onClick={() => setEditing(selected)}>수정</button><button onClick={toggleUse}>{selected.useYn ? '사용 중지' : '사용'}</button></>}</div>
        </div><dl>{fields.map(field => <div className="catalog-detail-row" key={field.name}><dt>{field.label}</dt>
          <dd>{field.type === 'checkbox' ? (selected[field.name] ? '예' : '아니요') : String(selected[field.name] ?? '-')}</dd></div>)}
          <div className="catalog-detail-row"><dt>사용 여부</dt><dd>{selected.useYn ? '사용' : '미사용'}</dd></div></dl></section>}
    </>}
    {editing !== undefined && <CatalogForm type={type} item={editing} readOnly={readOnly} onClose={() => setEditing(undefined)}
      onToggleUse={rowPopup && !readOnly ? togglePopupUse : undefined}
      onSaved={() => { setEditing(undefined); setSelected(null); setRefresh(value => value + 1) }} />}
  </>
}
