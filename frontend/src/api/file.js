export function fileDownloadUrl(fileId) {
  return `/api/v1/files/${encodeURIComponent(fileId)}`
}
