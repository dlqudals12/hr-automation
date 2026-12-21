import { useEffect, useRef, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  companyInstruction, deleteProjectInstruction, instructionProjects, projectInstruction,
  projectInstructions, saveCompanyInstruction, saveProjectInstruction
} from '../api/agentInstruction.js'
import AnalysisMarkdown from '../components/AnalysisMarkdown.jsx'
import { PrototypeEmpty, PrototypeTitle } from '../components/PrototypeUi.jsx'
import { instructionDraft, instructionTitles, projectLabel } from '../interfaces/agentInstruction.js'
import { useAuth } from '../state/AuthContext.jsx'

const companyKey = ['agent-instructions', 'company']
const projectKey = ['agent-instructions', 'company-project']

function InstructionMarkdown({ content, onChange, readOnly }) {
  const [preview, setPreview] = useState(readOnly)
  return <div className="instruction-markdown">
    <div className="prototype-section-head">
      <h3>Markdown 내용</h3>
      <button type="button" onClick={() => setPreview(value => !value)}>
        {preview ? (readOnly ? '원본 보기' : '원본 편집') : 'Markdown 미리보기'}
      </button>
    </div>
    {preview ? <div className="prototype-markdown-preview">
      {content ? <AnalysisMarkdown text={content} /> : <PrototypeEmpty>작성된 내용이 없습니다.</PrototypeEmpty>}
    </div> : <textarea aria-label="Markdown 내용" className="prototype-code-editor" rows="16"
      spellCheck={false} value={content} readOnly={readOnly} onChange={event => onChange(event.target.value)} />}
  </div>
}

function GlobalInstruction({ admin }) {
  const queryClient = useQueryClient()
  const query = useQuery({ queryKey: companyKey, queryFn: companyInstruction })
  const [draft, setDraft] = useState(null)
  const content = draft ?? query.data?.content ?? ''
  const save = useMutation({
    mutationFn: saveCompanyInstruction,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: companyKey })
      setDraft(null)
    }
  })

  return <section className="prototype-section prototype-instruction-editor">
    {query.isPending && <PrototypeEmpty>지침을 불러오는 중입니다.</PrototypeEmpty>}
    {query.isError && <p role="alert">{query.error.message}</p>}
    {query.data && <>
      <InstructionMarkdown content={content} onChange={setDraft} readOnly={!admin || save.isPending} />
      <div className="instruction-actions">
        <span className="prototype-muted">마지막 저장 {query.data.updatedAt?.replace('T', ' ').slice(0, 16) || '없음'}</span>
        {admin && <button className="primary" disabled={save.isPending || content === query.data.content}
          onClick={() => save.mutate(content)}>저장</button>}
      </div>
    </>}
    {save.isError && <p role="alert">{save.error.message}</p>}
  </section>
}

function InstructionProjectPicker({ projects, onToggle }) {
  const [input, setInput] = useState('')
  const [keyword, setKeyword] = useState('')
  const query = useQuery({
    queryKey: [...projectKey, 'projects', keyword],
    queryFn: () => instructionProjects(keyword)
  })

  return <div>
    <h3>적용 프로젝트 · 다중 선택</h3>
    <form className="instruction-search" onSubmit={event => { event.preventDefault(); setKeyword(input.trim()) }}>
      <input aria-label="프로젝트 검색어" placeholder="고객사명 또는 프로젝트명"
        value={input} onChange={event => setInput(event.target.value)} />
      <button type="submit">검색</button>
    </form>
    {query.isError && <p role="alert">{query.error.message}</p>}
    <div className="prototype-project-picker">
      {query.isPending && <span>프로젝트를 불러오는 중입니다.</span>}
      {query.data?.length === 0 && <span>검색 조건에 해당하는 프로젝트가 없습니다.</span>}
      {query.data?.map(project => <label className="prototype-check" key={project.id}>
        <input type="checkbox" checked={projects.some(selected => selected.id === project.id)}
          onChange={() => onToggle(project)} />
        {projectLabel(project)}
      </label>)}
    </div>
    {projects.length > 0 && <div className="instruction-selected">
      {projects.map(project => <button key={project.id} type="button" onClick={() => onToggle(project)}
        aria-label={`${projectLabel(project)} 선택 해제`}>{projectLabel(project)} ×</button>)}
    </div>}
  </div>
}

function ProjectInstructionDialog({ title, busy = false, onClose, children, actions }) {
  const dialogRef = useRef(null)

  useEffect(() => {
    const dialog = dialogRef.current
    dialog.showModal()
    return () => dialog.close()
  }, [])

  return <dialog ref={dialogRef} className="prototype-modal catalog-dialog instruction-dialog"
    aria-labelledby="project-instruction-dialog-title"
    onCancel={event => {
      event.preventDefault()
      if (!busy) onClose()
    }}
    onClick={event => {
      if (!busy && event.target === event.currentTarget) onClose()
    }}>
    <header>
      <h2 id="project-instruction-dialog-title">{title}</h2>
      <button type="button" aria-label="닫기" onClick={onClose} disabled={busy}>✕</button>
    </header>
    <div className="prototype-modal-body">{children}</div>
    {actions && <footer>{actions}</footer>}
  </dialog>
}

function ProjectInstructionEditor({ instruction, admin, onClose }) {
  const queryClient = useQueryClient()
  const [draft, setDraft] = useState(() => instructionDraft(instruction))
  const [confirmDelete, setConfirmDelete] = useState(false)
  const save = useMutation({
    mutationFn: () => saveProjectInstruction(instruction?.id, draft),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: projectKey, exact: true })
      if (instruction) await queryClient.invalidateQueries({ queryKey: [...projectKey, 'detail', instruction.id], exact: true })
      onClose()
    }
  })
  const remove = useMutation({
    mutationFn: () => deleteProjectInstruction(instruction.id),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: projectKey, exact: true })
      onClose()
    }
  })
  const busy = save.isPending || remove.isPending

  function toggleProject(project) {
    setDraft(current => ({
      ...current,
      projects: current.projects.some(item => item.id === project.id)
        ? current.projects.filter(item => item.id !== project.id) : [...current.projects, project]
    }))
  }

  return <ProjectInstructionDialog title={instruction?.title || '새 프로젝트 지침'} busy={busy} onClose={onClose}
    actions={admin && <>
      {confirmDelete && <span role="status">이 지침을 삭제할까요?</span>}
      {confirmDelete && <button type="button" disabled={busy} onClick={() => setConfirmDelete(false)}>취소</button>}
      {instruction && <button className="danger" type="button" disabled={busy}
        onClick={() => confirmDelete ? remove.mutate() : setConfirmDelete(true)}>
        {confirmDelete ? '삭제 확인' : '삭제'}
      </button>}
      <button className="primary" type="button" disabled={busy || confirmDelete || !draft.title.trim() || !draft.projects.length}
        onClick={() => save.mutate()}>저장</button>
    </>}>
    {admin ? <fieldset className="instruction-edit-fields" disabled={busy}>
      <label className="prototype-field">지침명
        <input maxLength={125} value={draft.title}
          onChange={event => setDraft(current => ({ ...current, title: event.target.value }))} />
      </label>
      <InstructionProjectPicker projects={draft.projects} onToggle={toggleProject} />
      <label className="prototype-check">
        <input type="checkbox" checked={draft.useYn}
          onChange={event => setDraft(current => ({ ...current, useYn: event.target.checked }))} /> 활성화
      </label>
    </fieldset> : <p className="prototype-muted">{draft.projects.map(projectLabel).join(', ')}</p>}
    <InstructionMarkdown content={draft.content} readOnly={!admin || busy}
      onChange={content => setDraft(current => ({ ...current, content }))} />
    {(save.isError || remove.isError) && <p role="alert">{(save.error || remove.error).message}</p>}
  </ProjectInstructionDialog>
}

function ProjectInstructions({ admin }) {
  const [selection, setSelection] = useState(null)
  const list = useQuery({ queryKey: projectKey, queryFn: projectInstructions })
  const detail = useQuery({
    queryKey: [...projectKey, 'detail', selection?.id],
    queryFn: () => projectInstruction(selection.id),
    enabled: Boolean(selection?.id)
  })
  const close = () => setSelection(null)

  return <>
    <section className="prototype-section">
      <div className="prototype-section-head">
        <h2>지침 목록</h2>
        {admin && <button className="primary" aria-haspopup="dialog" onClick={() => setSelection({ create: true })}>+ 지침 등록</button>}
      </div>
      {list.isError && <p role="alert">{list.error.message}</p>}
      {list.isPending && <PrototypeEmpty>지침 목록을 불러오는 중입니다.</PrototypeEmpty>}
      {list.data?.length === 0 && <PrototypeEmpty>등록된 프로젝트 지침이 없습니다.</PrototypeEmpty>}
      {list.data?.length > 0 && <div className="prototype-table-wrap" role="region" aria-label="공통 프로젝트 지침 목록" tabIndex={0}>
        <table><thead><tr><th>지침명</th><th>적용 프로젝트</th><th>활성화</th><th>최종 수정일</th></tr></thead>
          <tbody>{list.data.map(item => <tr key={item.id} className="catalog-row-clickable"
            onClick={() => setSelection({ id: item.id, title: item.title })}>
            <td><button type="button" aria-haspopup="dialog">{item.title}</button></td>
            <td>{item.projects.map(projectLabel).join(', ')}</td>
            <td>{item.useYn ? '사용' : '미사용'}</td>
            <td>{item.updatedAt?.replace('T', ' ').slice(0, 16) || '-'}</td>
          </tr>)}</tbody>
        </table>
      </div>}
    </section>
    {selection?.id && !detail.data && <ProjectInstructionDialog title={selection.title} onClose={close}>
      {detail.isError ? <p role="alert">{detail.error.message}</p> :
        <PrototypeEmpty>지침을 불러오는 중입니다.</PrototypeEmpty>}
    </ProjectInstructionDialog>}
    {(selection?.create || (selection?.id && detail.data)) && <ProjectInstructionEditor
      key={selection.id || 'new'} instruction={selection.create ? null : detail.data}
      admin={admin} onClose={close} />}
  </>
}

export default function AgentInstructionPage({ projectMode }) {
  const { user } = useAuth()
  const admin = user?.roleType === 'ADMIN'

  return <>
    <PrototypeTitle section="AI 관리" parent="AI 컨텍스트 관리"
      title={projectMode ? instructionTitles.project : instructionTitles.company}
      description={projectMode ? '프로젝트별로 적용할 회사 지침을 관리합니다.' : '회사 전체에서 사용하는 하나의 지침입니다.'} />
    {projectMode ? <ProjectInstructions admin={admin} /> : <GlobalInstruction admin={admin} />}
  </>
}
