import { WorkTitle } from './WorkUi.jsx'

export default function PageHeader({ section = '사용자 관리', title, description, action }) {
  return <WorkTitle section={section} title={title} description={description} actions={action} />
}
