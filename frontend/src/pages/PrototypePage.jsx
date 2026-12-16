import React from 'react'
import { Navigate, useLocation } from 'react-router'
import { PrototypeProvider } from '../state/PrototypeContext.jsx'
import { PrototypeChatDialogProvider } from '../state/PrototypeChatDialogContext.jsx'
import PrototypeShell from '../layout/PrototypeShell.jsx'
import PrototypeDashboard from './prototype/PrototypeDashboard.jsx'
import PrototypeInquiryList from './prototype/PrototypeInquiryList.jsx'
import PrototypeInquiryDetail from './prototype/PrototypeInquiryDetail.jsx'
import PrototypeChat from './prototype/PrototypeChat.jsx'
import PrototypeCatalog from './prototype/PrototypeCatalog.jsx'
import PrototypeAiAdmin from './prototype/PrototypeAiAdmin.jsx'
import PrototypeOperations from './prototype/PrototypeOperations.jsx'
import PrototypeSystem from './prototype/PrototypeSystem.jsx'
import PrototypeInstructions from './prototype/PrototypeInstructions.jsx'
import PrototypePrompts from './prototype/PrototypePrompts.jsx'

function PrototypeContent() {
  const { pathname } = useLocation()
  const [first, second, third, fourth] = pathname.replace(/^\/prototype\/?/, '').split('/').filter(Boolean)

  if (first === 'chat') return <PrototypeChat key={second || 'general'} roomId={second || 'general'} />
  if (first === 'login') return <PrototypeSystem category="login" />
  if (first === 'integrations') return <Navigate to="/prototype/manage/projects" replace />
  if (first === 'ai' && second === 'conditions') return <Navigate to="/prototype/ai/agents" replace />

  let page = <PrototypeDashboard />
  if (first === 'inquiries') {
    const scope = ['all', 'my', 'group'].includes(second) ? second : 'all'
    const id = third || (second && !['all', 'my', 'group'].includes(second) ? second : null)
    page = id ? <PrototypeInquiryDetail scope={scope} id={id} /> : <PrototypeInquiryList scope={scope} />
  } else if (first === 'catalog') page = <PrototypeCatalog type={second || 'customers'} id={third} />
  else if (first === 'manage' && second !== 'managers') page = <PrototypeCatalog type={second || 'customers'} id={third} manage />
  else if (first === 'manage') page = <PrototypeSystem category="manage" feature={second} />
  else if (first === 'chats' || first === 'executions') page = <PrototypeOperations feature={first} />
  else if (first === 'ai' && second === 'instructions') page = <PrototypeInstructions scope={third || 'company'} />
  else if (first === 'ai' && second === 'prompts') page = <PrototypePrompts />
  else if (first === 'ai') page = <PrototypeAiAdmin feature={second || 'agents'} sub={third} />
  else if (first === 'system') page = <PrototypeSystem category="system" feature={second} />
  else if (first === 'preferences') page = <PrototypeSystem category="preferences" />

  return <PrototypeShell>{page}</PrototypeShell>
}

export default function PrototypePage() {
  return <PrototypeProvider><PrototypeChatDialogProvider><PrototypeContent /></PrototypeChatDialogProvider></PrototypeProvider>
}
