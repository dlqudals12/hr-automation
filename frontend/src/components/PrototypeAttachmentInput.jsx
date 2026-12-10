import React, { useEffect, useRef, useState } from 'react'

/** 브라우저 메모리에서만 첨부파일을 미리본다. 파일 내용은 서버로 보내지 않는다. */
export default function PrototypeAttachmentInput({ onChange }) {
  const [items, setItems] = useState([])
  const urls = useRef([])

  useEffect(() => () => urls.current.forEach(url => URL.revokeObjectURL(url)), [])

  function add(files) {
    const next = Array.from(files || []).filter(file => file && file.name).map(file => {
      const preview = file.type.startsWith('image/') ? URL.createObjectURL(file) : ''
      if (preview) urls.current.push(preview)
      return { file, preview }
    })
    if (!next.length) return
    const updated = [...items, ...next]
    setItems(updated)
    onChange(updated.map(item => item.file))
  }

  function remove(index) {
    const updated = items.filter((_, currentIndex) => currentIndex !== index)
    setItems(updated)
    onChange(updated.map(item => item.file))
  }

  return <div className="prototype-attachment" tabIndex={0}
    onDragOver={event => event.preventDefault()}
    onDrop={event => { event.preventDefault(); add(event.dataTransfer.files) }}
    onPaste={event => {
      const files = Array.from(event.clipboardData?.items || []).filter(item => item.kind === 'file').map(item => item.getAsFile()).filter(Boolean)
      if (files.length) { event.preventDefault(); add(files) }
    }}>
    <strong>첨부파일</strong><p>파일을 끌어놓거나, 이 영역을 선택한 뒤 이미지를 붙여넣으세요.</p>
    <label className="prototype-button">파일 선택<input type="file" multiple hidden onChange={event => { add(event.target.files); event.target.value = '' }} /></label>
    {items.length > 0 && <div className="prototype-attachment-list">{items.map((item, index) => <div key={`${item.file.name}-${index}`}>
      {item.preview && <img src={item.preview} alt={`${item.file.name} 미리보기`} />}
      <span><strong>{item.file.name}</strong><small>{item.file.type || '파일'} · {(item.file.size / 1024).toFixed(1)} KB</small></span>
      <button type="button" onClick={() => remove(index)} aria-label={`${item.file.name} 제거`}>×</button></div>)}</div>}</div>
}
