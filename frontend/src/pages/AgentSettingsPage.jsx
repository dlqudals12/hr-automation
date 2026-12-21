import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { agentSettings, saveDefaultAgent } from '../api/agentSetting.js'
import { PrototypeEmpty, PrototypeTitle } from '../components/PrototypeUi.jsx'
import { agentSupportLabels } from '../interfaces/agentSetting.js'
import { useAuth } from '../state/AuthContext.jsx'

export default function AgentSettingsPage() {
  const { user } = useAuth()
  const queryClient = useQueryClient()
  const queryKey = ['agent-settings', user?.id]
  const [draft, setDraft] = useState(null)
  const settings = useQuery({ queryKey, queryFn: agentSettings })
  const selected = draft ?? settings.data?.agentType ?? ''
  const save = useMutation({
    mutationFn: saveDefaultAgent,
    onSuccess: (_, agentType) => {
      queryClient.setQueryData(queryKey, current => ({ ...current, agentType }))
      setDraft(null)
    }
  })

  function selectAgent(agentType) {
    save.reset()
    setDraft(agentType)
  }

  return <>
    <PrototypeTitle section="AI 관리" parent="Agent 관리" title="AI Agent 설정"
      description="내 문의 분석에 기본으로 사용할 Agent를 선택합니다." />
    <section className="prototype-section">
      <div className="prototype-section-head"><h2>사용 가능한 Agent</h2></div>
      {settings.isPending && <PrototypeEmpty>Agent 설정을 불러오는 중입니다.</PrototypeEmpty>}
      {settings.isError && <p role="alert">{settings.error.message}</p>}
      {settings.data && <form onSubmit={event => {
        event.preventDefault()
        if (selected && !save.isPending && selected !== settings.data.agentType) save.mutate(selected)
      }}>
        <div className="prototype-table-wrap" role="region" aria-label="AI Agent 목록" tabIndex={0}>
          <table>
            <thead><tr><th>Agent</th><th>기본 사용</th><th>상태</th></tr></thead>
            <tbody>{settings.data.agents.map(agent => <tr key={agent.agentType}>
              <td>{agent.description}</td>
              <td><input type="radio" name="agentType" aria-label={`${agent.description} 기본 사용`}
                value={agent.agentType} checked={selected === agent.agentType}
                disabled={!agent.supported || save.isPending} onChange={() => selectAgent(agent.agentType)} /></td>
              <td>{agent.supported ? agentSupportLabels.available : agentSupportLabels.unavailable}</td>
            </tr>)}</tbody>
          </table>
        </div>
        <div className="prototype-inline-actions">
          {save.isError && <span className="prototype-muted" role="alert">{save.error.message}</span>}
          {save.isSuccess && <span className="prototype-muted" role="status">기본 Agent를 저장했습니다.</span>}
          <button type="submit" className="primary"
            disabled={!selected || selected === settings.data.agentType || save.isPending}>
            {save.isPending ? '저장 중' : '저장'}
          </button>
        </div>
      </form>}
    </section>
  </>
}
