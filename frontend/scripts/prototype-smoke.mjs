import React from 'react'
import { renderToString } from 'react-dom/server'
import { MemoryRouter } from 'react-router'
import { createServer } from 'vite'
import { prototypeMenu } from '../src/interfaces/prototypeNavigation.js'

globalThis.localStorage = { getItem: () => null, setItem: () => {}, removeItem: () => {} }

const server = await createServer({ server: { middlewareMode: true }, appType: 'custom' })

try {
  const { default: PrototypePage } = await server.ssrLoadModule('/src/pages/PrototypePage.jsx')
  const paths = ['/prototype', ...prototypeMenu.map(item => `/prototype${item.path}`),
    '/prototype/inquiries/all/1001', '/prototype/catalog/customers/201',
    '/prototype/catalog/projects/301', '/prototype/chat/1001', '/prototype/preferences', '/prototype/login']

  for (const path of paths) {
    const html = renderToString(React.createElement(MemoryRouter,
      { initialEntries: [path] }, React.createElement(PrototypePage)))
    if (!html.trim()) throw new Error(`빈 화면: ${path}`)
  }

  process.stdout.write(`프로토타입 경로 ${paths.length}개 렌더링 통과\n`)
} finally {
  await server.close()
}
