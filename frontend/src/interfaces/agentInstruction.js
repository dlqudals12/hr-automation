export const instructionTitles = {
  company: '공통 지침 관리',
  project: '공통 프로젝트 지침 관리'
}

export function instructionDraft(instruction) {
  return {
    title: instruction?.title ?? '',
    content: instruction?.content ?? '',
    useYn: instruction?.useYn ?? true,
    projects: instruction?.projects ?? []
  }
}

export function projectLabel(project) {
  return `${project.customerName} / ${project.projectName}`
}
