import React from 'react'

/** 프로토타입 메시지의 제목·목록·코드 블록을 안전하게 표시한다. */
export default function PrototypeMarkdown({ text = '' }) {
  const lines = String(text).split('\n')
  const blocks = []
  let code = []
  let inCode = false

  lines.forEach((line, index) => {
    if (line.startsWith('```')) {
      if (inCode) { blocks.push(<pre className="prototype-code" key={`code-${index}`}><code>{code.join('\n')}</code></pre>); code = [] }
      inCode = !inCode
    } else if (inCode) code.push(line)
    else if (line.startsWith('### ')) blocks.push(<h4 key={index}>{line.slice(4)}</h4>)
    else if (line.startsWith('## ')) blocks.push(<h3 key={index}>{line.slice(3)}</h3>)
    else if (line.startsWith('# ')) blocks.push(<h2 key={index}>{line.slice(2)}</h2>)
    else if (line.startsWith('- ')) blocks.push(<div className="prototype-markdown-list" key={index}>• {line.slice(2)}</div>)
    else if (line.trim()) blocks.push(<p key={index}>{line}</p>)
  })
  if (code.length) blocks.push(<pre className="prototype-code" key="code-last"><code>{code.join('\n')}</code></pre>)
  return <div className="prototype-markdown">{blocks}</div>
}
