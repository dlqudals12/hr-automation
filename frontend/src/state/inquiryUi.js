import { create } from 'zustand'

/** 문의 화면의 검색·탭 선택값만 보관한다. 서버 응답은 Query 캐시가 관리한다. */
export const useInquiryUi = create(set => ({
  filters: { keyword: '', inquiryStatus: '', projectId: '' },
  setFilters: filters => set({ filters }),
  tab: '문의 정보',
  setTab: tab => set({ tab }),
  processorId: '',
  setProcessorId: processorId => set({ processorId })
}))
