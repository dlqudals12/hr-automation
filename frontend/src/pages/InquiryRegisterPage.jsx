import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useNavigate } from 'react-router'
import { inquiryApi } from '../api/inquiry.js'
import { WorkModal, WorkTitle } from '../components/WorkUi.jsx'
import { useAuth } from '../state/AuthContext.jsx'

const empty = { customerId: '', projectId: '', customerManagerId: '', categoryId: '', userId: '',
  externalCommunityId: '', title: '', content: '' }

/** 프로토타입 등록 양식에 실제 문의 등록 API를 연결한다. */
export default function InquiryRegisterPage({ modal = false, onClose }) {
  const { token, user } = useAuth()
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [form, setForm] = useState(empty)
  const customers = useQuery({ queryKey: ['customers', user?.id], queryFn: () => inquiryApi.customers(token) })
  const projects = useQuery({ queryKey: ['projects', user?.id], queryFn: () => inquiryApi.projects(token) })
  const categories = useQuery({ queryKey: ['inquiry-categories', user?.id], queryFn: () => inquiryApi.categories(token) })
  const users = useQuery({ queryKey: ['users', user?.id], queryFn: () => inquiryApi.users(token) })
  const register = useMutation({
    mutationFn: payload => inquiryApi.register(token, payload),
    onSuccess: result => {
      queryClient.invalidateQueries({ queryKey: ['inquiries'] })
      queryClient.invalidateQueries({ queryKey: ['inquiry-dashboard'] })
      onClose?.()
      navigate(`/inquiries/all/${result.inquiryId}`)
    }
  })
  const filteredProjects = (projects.data || []).filter(item => item.useYn &&
    (!form.customerId || String(item.customerId) === String(form.customerId)))

  function update(name, value) { setForm(current => ({ ...current, [name]: value })) }
  function submit(event) {
    event.preventDefault()
    register.mutate({ projectId: form.projectId, customerManagerId: form.customerManagerId || null,
      categoryId: form.categoryId || null, userId: form.userId || null,
      externalCommunityId: form.externalCommunityId.trim() || null,
      title: form.title.trim(), content: form.content.trim() })
  }

  const formElement = <form id="inquiry-register-form" className="prototype-form-grid" onSubmit={submit}>
    <label>고객사 *<select required value={form.customerId} onChange={event => setForm(current => ({ ...current, customerId: event.target.value, projectId: '' }))}>
      <option value="">선택</option>{(customers.data || []).filter(item => item.useYn).map(item =>
        <option key={item.id} value={item.id}>{item.customerName}</option>)}</select></label>
    <label>프로젝트 *<select required value={form.projectId} onChange={event => update('projectId', event.target.value)}>
      <option value="">선택</option>{filteredProjects.map(item => <option key={item.id} value={item.id}>{item.projectName}</option>)}</select></label>
    <label>담당자<select value={form.userId} onChange={event => update('userId', event.target.value)}>
      <option value="">미지정</option>{(users.data || []).filter(item => item.useYn).map(item =>
        <option key={item.id} value={item.id}>{item.userName}</option>)}</select></label>
    <label>카테고리<select value={form.categoryId} onChange={event => update('categoryId', event.target.value)}>
      <option value="">미분류</option>{(categories.data || []).map(item =>
        <option key={item.id} value={item.id}>{item.categoryName}</option>)}</select></label>
    <label className="span-two">외부 문의 ID<input maxLength="125" value={form.externalCommunityId}
      onChange={event => update('externalCommunityId', event.target.value)} placeholder="있는 경우 입력" /></label>
    <label className="span-two">문의 제목 *<input required maxLength="125" value={form.title}
      onChange={event => update('title', event.target.value)} /></label>
    <label className="span-two">문의 내용 *<textarea required rows="6" value={form.content}
      onChange={event => update('content', event.target.value)} /></label>
    {register.error && <p className="error span-two" role="alert">{register.error.message}</p>}
    {(customers.error || projects.error) && <p className="error span-two" role="alert">고객사 또는 프로젝트를 불러오지 못했습니다.</p>}
  </form>

  if (modal) return <WorkModal title="문의 등록" onClose={onClose} wide footer={<><button onClick={onClose}>취소</button>
    <button className="primary" type="submit" form="inquiry-register-form" disabled={register.isPending || projects.isPending}>등록</button></>}>
    {formElement}</WorkModal>

  return <><WorkTitle section="HR 운영" parent="문의 관리" title="문의 등록" description="문의 원문과 프로젝트를 등록합니다." />
    <section className="prototype-section">{formElement}<div className="prototype-inline-actions"><button onClick={() => navigate('/inquiries/all')}>취소</button>
      <button className="primary" type="submit" form="inquiry-register-form" disabled={register.isPending || projects.isPending}>등록</button></div></section></>
}
