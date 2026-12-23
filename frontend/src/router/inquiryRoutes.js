export const inquiryDetailPattern = '/inquiries/detail/:inquiryId'

export function inquiryDetailPath(inquiryId) {
  return `/inquiries/detail/${encodeURIComponent(inquiryId)}`
}

export function inquiryListPath(scope) {
  return `/inquiries/${['all', 'my', 'group'].includes(scope) ? scope : 'all'}`
}
