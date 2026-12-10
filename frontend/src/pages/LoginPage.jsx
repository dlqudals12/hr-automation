import React, { useState } from 'react'
import { useNavigate } from 'react-router'
import { useAuth } from '../state/AuthContext.jsx'

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState('')

  async function submit(event) {
    event.preventDefault()
    const fields = new FormData(event.currentTarget)
    try { await login(fields.get('userId'), fields.get('password')); navigate('/inquiries/my') }
    catch { setError('로그인 정보를 확인해 주세요.') }
  }

  return <main className="login-page"><form className="login-card" onSubmit={submit}>
    <div className="brand-mark">H</div><h1>HR Automation</h1><p>사내 HR 운영 플랫폼에 로그인하세요.</p>
    <label>로그인 ID<input name="userId" required autoFocus /></label>
    <label>비밀번호<input name="password" type="password" required /></label>
    {error && <p className="error" role="alert">{error}</p>}
    <button className="primary" type="submit">로그인</button>
  </form></main>
}
