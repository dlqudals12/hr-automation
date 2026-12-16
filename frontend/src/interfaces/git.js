export const gitSyncLabels = {
  NOT_CLONED: '복제 전', CLONING: '복제 중', CLONED: '복제 완료', FAILED: '복제 실패'
}

export const emptyGitRepository = {
  repositoryName: '', repositoryUrl: '', devBranch: '', prodBranch: '', description: '', sortOrder: 0
}

export function gitRepositoryPayload(projectId, repository) {
  return {
    ...(repository.id ? { id: repository.id } : {}), projectId,
    repositoryName: repository.repositoryName.trim(), repositoryUrl: repository.repositoryUrl.trim(),
    devBranch: repository.devBranch.trim() || null, prodBranch: repository.prodBranch.trim(),
    description: repository.description.trim() || null, sortOrder: Number(repository.sortOrder) || 0
  }
}
