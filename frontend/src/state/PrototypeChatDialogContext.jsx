import React, { createContext, useContext, useEffect, useState } from 'react'
import PrototypeChat from '../pages/prototype/PrototypeChat.jsx'

const PrototypeChatDialogContext = createContext(null)

/** 프로토타입 전체에서 AI 작업 세션을 화면 안 팝업으로 연다. */
export function PrototypeChatDialogProvider({ children }) {
  const [dialog, setDialog] = useState(null)

  useEffect(() => {
    if (!dialog) return undefined
    const closeOnEscape = event => { if (event.key === 'Escape') setDialog(null) }
    window.addEventListener('keydown', closeOnEscape)
    return () => window.removeEventListener('keydown', closeOnEscape)
  }, [dialog])

  function openChat(roomId, intent = '') {
    setDialog({ roomId, intent })
  }

  return <PrototypeChatDialogContext.Provider value={{ openChat }}>
    {children}
    {dialog && <div className="prototype-chat-dialog-backdrop" role="presentation" onMouseDown={event => {
      if (event.target === event.currentTarget) setDialog(null)
    }}><section className="prototype-chat-dialog" role="dialog" aria-modal="true" aria-label="AI 작업 세션">
      <PrototypeChat key={dialog.roomId} roomId={dialog.roomId} intent={dialog.intent} embedded
        onClose={() => setDialog(null)} onRoomChange={roomId => setDialog({ roomId, intent: '' })} />
    </section></div>}
  </PrototypeChatDialogContext.Provider>
}

export function usePrototypeChatDialog() { return useContext(PrototypeChatDialogContext) }
