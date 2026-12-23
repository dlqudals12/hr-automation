import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useNavigate, useParams } from 'react-router'
import { inquiryApi } from '../api/inquiry.js'
import { WorkModal, WorkTitle } from '../components/WorkUi.jsx'
import { useAuth } from '../state/AuthContext.jsx'
import { inquiryDetailPath } from '../router/inquiryRoutes.js'

const empty = { customerId: '', projectId: '', customerManagerId: '',
  externalCommunityId: '', title: '', content: '' }

/** 프로토타입 등록 양식에 실제 문의 등록 API를 연결한다. */
export default function InquiryRegisterPage({ modal = false, onClose }) {
  const { token, user } = useAuth()
  const navigate = useNavigate()
  const { scope } = useParams()
  const queryClient = useQueryClient()
  const [form, setForm] = useState(empty)
  const [files, setFiles] = useState([])
  const customers = useQuery({ queryKey: ['active-customers', user?.id],
    queryFn: () => inquiryApi.customers(token, { useYn: true }) })
  const projects = useQuery({ queryKey: ['active-projects', user?.id, form.customerId],
    queryFn: () => inquiryApi.projects(token, { customerId: form.customerId, useYn: true }),
    enabled: Boolean(form.customerId) })
  const register = useMutation({
    mutationFn: ({ payload, attachments }) => inquiryApi.register(token, payload, attachments),
    onSuccess: result => {
      queryClient.invalidateQueries({ queryKey: ['inquiries'] })
      queryClient.invalidateQueries({ queryKey: ['inquiry-dashboard'] })
      onClose?.()
      navigate(inquiryDetailPath(result.inquiryId), { state: { inquiryListScope: scope } })
    }
  })

  function update(name, value) { setForm(current => ({ ...current, [name]: value })) }
  function submit(event) {
    event.preventDefault()
    if (register.isPending) return
    register.mutate({
      payload: { projectId: form.projectId, customerManagerId: form.customerManagerId || null,
        externalCommunityId: form.externalCommunityId.trim() || null,
        title: form.title.trim(), content: form.content.trim() },
      attachments: files
    })
  }

  const formElement = <form id="inquiry-register-form" className="prototype-form-grid" onSubmit={submit}>
    <label>고객사 *<select required value={form.customerId} onChange={event => setForm(current => ({ ...current, customerId: event.target.value, projectId: '' }))}>
      <option value="">선택</option>{(customers.data || []).map(item =>
        <option key={item.id} value={item.id}>{item.customerName}</option>)}</select></label>
    <label>프로젝트 *<select required value={form.projectId} onChange={event => update('projectId', event.target.value)}>
      <option value="">선택</option>{(projects.data || []).map(item => <option key={item.id} value={item.id}>{item.projectName}</option>)}</select></label>
    <label>담당자<input readOnly value={user?.userName || user?.loginId || '등록자'} /></label>
    <label className="span-two">외부 문의 ID<input maxLength="125" value={form.externalCommunityId}
      onChange={event => update('externalCommunityId', event.target.value)} placeholder="있는 경우 입력" /></label>
    <label className="span-two">문의 제목 *<input required maxLength="125" value={form.title}
      onChange={event => update('title', event.target.value)} /></label>
    <label className="span-two">문의 내용 *<textarea required rows="6" value={form.content}
      onChange={event => update('content', event.target.value)} /></label>
    <div className="span-two">
      <label>첨부파일<input type="file" multiple disabled={register.isPending} onChange={event => {
        const selected = Array.from(event.target.files)
        setFiles(current => [...current, ...selected])
        event.target.value = ''
      }} /></label>
      <p className="prototype-muted">첨부를 포함한 등록 요청은 최대 20MB입니다.</p>
      {files.length > 0 && <ul>{files.map((file, index) => <li key={`${file.name}-${file.lastModified}-${index}`}>
        {file.name}{' '}
        <button type="button" aria-label={`${file.name} 첨부 제거`} disabled={register.isPending}
          onClick={() => setFiles(current => current.filter((_, position) => position !== index))}>제거</button>
      </li>)}</ul>}
    </div>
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
