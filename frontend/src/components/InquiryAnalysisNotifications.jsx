import {useEffect, useState} from 'react'
import {useQueryClient} from '@tanstack/react-query'
import {Link, matchPath, useLocation} from 'react-router'
import {toast, ToastContainer} from 'react-toastify'
import {sseEventType} from '../interfaces/sse.js'
import {inquiryDetailPattern} from '../router/inquiryRoutes.js'
import AlertDialog from './AlertDialog.jsx'

const completedTitle = '분석이 완료되었습니다'

export default function InquiryAnalysisNotifications({ userId, dark }) {
  const { pathname } = useLocation()
  const queryClient = useQueryClient()
  const [alert, setAlert] = useState(null)

  useEffect(() => {
    const currentInquiry = matchPath(inquiryDetailPattern, pathname)?.params.inquiryId

    function onEvent(event) {
      const { type, uri, contents } = event.detail
      if (type !== sseEventType.INQUIRY_ANALYSIS_COMPLETED || !contents?.inquiryId || !contents.processorId) return

      const { inquiryId, processorId, executionId, title } = contents
      const sameInquiry = currentInquiry === inquiryId
      const refetchType = sameInquiry ? 'active' : 'none'
      queryClient.invalidateQueries({ queryKey: ['processor-work-nos', userId, inquiryId], refetchType })
      queryClient.invalidateQueries({ queryKey: ['processor-analysis', userId, processorId], refetchType })

      if (sameInquiry) {
        setAlert({ pathname })
        return
      }

      toast(({ closeToast }) => <div className="analysis-toast-content">
        <span className="notification-check" aria-hidden="true">✓</span>
        <div><strong>{completedTitle}</strong>
          <p>{title}</p>
          <Link to={uri} state={{ inquiryListScope: 'my' }} onClick={() => closeToast()}>분석 결과 보기 →</Link>
        </div>
      </div>, { toastId: executionId, autoClose: 8000, role: 'status' })
    }

    window.addEventListener('hr:sse', onEvent)
    return () => window.removeEventListener('hr:sse', onEvent)
  }, [pathname, queryClient, userId])

  useEffect(() => { setAlert(null) }, [pathname])

  return <>
    <ToastContainer position="bottom-right" theme={dark ? 'dark' : 'light'}
      toastClassName="analysis-toast-card" aria-label="문의 분석 알림" />
    {alert?.pathname === pathname && <AlertDialog title={completedTitle} onClose={() => setAlert(null)}>
      최신 분석 결과를 확인할 수 있습니다.
    </AlertDialog>}
  </>
}
