import React, { useState } from 'react'
import { saveCatalog } from '../api/catalog.js'
import { catalogFields, catalogPayload } from '../interfaces/catalog.js'
import { catalogLabels } from '../interfaces/navigation.js'
import { useAuth } from '../state/AuthContext.jsx'

export default function CatalogForm({ type, item, onClose, onSaved }) {
  const { token } = useAuth()
  const [error, setError] = useState('')
  const label = catalogLabels[type]

  async function submit(event) {
    event.preventDefault()
    try {
      const fields = new FormData(event.currentTarget)
      const result = await saveCatalog(token, type, catalogPayload(type, fields, item), item?.id)
      onSaved(result)
    } catch (failure) { setError(failure.message) }
  }

  return <div className="modal-backdrop"><form className="modal" onSubmit={submit}>
    <div className="modal-head"><h2>{label} {item ? '수정' : '등록'}</h2><button type="button" onClick={onClose}>✕</button></div>
    {catalogFields[type].filter(field => !item || !field.createOnly).map(field =>
      <label key={field.name}>{field.label}{field.options ?
        <select name={field.name} defaultValue={item?.[field.name] || field.options[0]}>
          {field.options.map(option => <option key={option}>{option}</option>)}</select> :
        <input name={field.name} type={field.type || 'text'} required={field.required}
          defaultValue={item?.[field.name] || ''} />}</label>)}
    {item && <label className="checkbox"><input name="enabledYn" type="checkbox" defaultChecked={item.enabledYn} />사용</label>}
    {error && <p className="error" role="alert">{error}</p>}
    <div className="modal-actions"><button type="button" onClick={onClose}>취소</button>
      <button className="primary" type="submit">저장</button></div>
  </form></div>
}
