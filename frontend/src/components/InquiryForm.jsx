import React, { useState } from 'react'
import { registerInquiry } from '../api/inquiries.js'
import { useAuth } from '../state/AuthContext.jsx'

export default function InquiryForm({ onClose, onSaved }) {
  const { token } = useAuth()
  const [error, setError] = useState('')

  async function submit(event) {
    event.preventDefault()
    try { onSaved(await registerInquiry(token, new FormData(event.currentTarget))) }
    catch (failure) { setError(failure.message) }
  }

  return <div className="modal-backdrop"><form className="modal" onSubmit={submit}>
    <div className="modal-head"><h2>문의 등록</h2><button type="button" onClick={onClose}>✕</button></div>
    <label>고객사 ID<input name="customerId" required inputMode="numeric" /></label>
    <label>프로젝트 ID<input name="projectId" inputMode="numeric" /></label>
    <label>문의 출처<select name="sourceType"><option>ETC</option><option>ITSM</option><option>EMAIL</option><option>PHONE</option></select></label>
    <label>제목<input name="title" required /></label><label>내용<textarea name="content" required rows="6" /></label>
    {error && <p className="error" role="alert">{error}</p>}
    <div className="modal-actions"><button type="button" onClick={onClose}>취소</button><button className="primary" type="submit">등록</button></div>
  </form></div>
}
