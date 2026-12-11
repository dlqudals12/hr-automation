import React from 'react'
import { Link, useNavigate } from 'react-router'
import { usePrototype } from '../../state/PrototypeContext.jsx'
import { PrototypeTitle, PrototypeStatus, PrototypeEmpty } from '../../components/PrototypeUi.jsx'

export default function PrototypeOperations({ feature }) {
  const navigate = useNavigate()
  const { data, setData } = usePrototype()
  const rooms = Object.entries(data.chats || {})
  const isChat = feature === 'chats'

  function newRoom() {
    const id = `general-${Date.now()}`
    setData(current => ({ ...current, chats: { ...current.chats, [id]: {
      title: '새 독립 작업 세션', status: 'IDLE', messages: [], agent: current.preferences?.agent || 'CODEX',
      account: '회사 공통 Codex', environment: 'DEV', references: []
    } } }))
    window.open(`/prototype/chat/${id}`, `hr-chat-${id}`, 'width=1400,height=900,resizable=yes,scrollbars=yes')
  }

  return <><PrototypeTitle section="HR 운영" title={isChat ? 'AI 작업 세션' : '작업 실행 이력'}
    description="문의별 대화와 독립 대화를 확인합니다."
    actions={isChat && <button className="primary" onClick={newRoom}>+ 독립 작업 세션</button>} />
    <section className="prototype-section"><div className="prototype-section-head"><h2>{isChat ? '대화방 목록' : '실행 기록'}</h2><small>{rooms.length}건</small></div>
      {rooms.length ? <div className="prototype-table-wrap"><table><thead><tr><th>작업 세션</th><th>연결 문의</th><th>Agent</th><th>실행 상태</th><th>메시지</th><th>관리</th></tr></thead><tbody>
        {rooms.map(([id, room]) => <tr key={id}><td>{room.title || id}</td><td>{id.startsWith('general') ? '-' : <Link to={`/prototype/inquiries/all/${id}`}>#{id}</Link>}</td>
          <td>{room.agent || 'CODEX'}</td><td><PrototypeStatus value={room.status} type="ai" /></td><td>{room.messages?.length || 0}</td>
          <td><button onClick={() => window.open(`/prototype/chat/${id}`, `hr-chat-${id}`, 'width=1400,height=900,resizable=yes,scrollbars=yes')}>작업 세션 열기 ↗</button></td></tr>)}</tbody></table></div> :
        <PrototypeEmpty>아직 작업 세션이 없습니다. 문의 상세에서 AI 작업 세션을 열거나 독립 작업 세션을 만드세요.</PrototypeEmpty>}
    </section>
    {isChat && <section className="prototype-section"><h2>문의에서 시작</h2><div className="prototype-table-wrap"><table><thead><tr><th>문의</th><th>고객사</th><th>프로젝트</th><th>작업</th></tr></thead><tbody>
      {(data.inquiries || []).map(item => <tr key={item.id}><td>#{item.id} {item.title}</td><td>{item.customer}</td><td>{item.project}</td>
        <td><button onClick={() => window.open(`/prototype/chat/${item.id}`, `hr-chat-${item.id}`, 'width=1400,height=900,resizable=yes,scrollbars=yes')}>작업 세션 열기 ↗</button>
          <button onClick={() => navigate(`/prototype/inquiries/all/${item.id}`)}>문의 상세</button></td></tr>)}</tbody></table></div></section>}
  </>
}
