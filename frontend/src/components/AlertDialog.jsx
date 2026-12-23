import { useEffect, useId, useRef } from 'react'

/** 확인 버튼과 Escape로 닫는 공통 알림 창. */
export default function AlertDialog({ title, children, onClose }) {
  const dialogRef = useRef(null)
  const titleId = useId()
  const descriptionId = useId()

  useEffect(() => {
    const dialog = dialogRef.current
    dialog.showModal()
    return () => dialog.close()
  }, [])

  return <dialog ref={dialogRef} className="notification-alert" role="alertdialog"
    aria-labelledby={titleId} aria-describedby={descriptionId}
    onCancel={event => { event.preventDefault(); onClose() }}>
    <span className="notification-check" aria-hidden="true">✓</span>
    <h2 id={titleId}>{title}</h2>
    <p id={descriptionId}>{children}</p>
    <button type="button" className="primary" autoFocus onClick={onClose}>확인</button>
  </dialog>
}
