package com.hr.core.data.repository.project;

import com.hr.core.data.model.entity.project.GitHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 저장소별 Git 작업 이력을 최신순으로 조회한다.
 */
public interface GitHistoryRepository extends JpaRepository<GitHistory, Long> {

    List<GitHistory> findByGitRepository_IdOrderByStartedAtDescIdDesc(Long gitRepositoryId);
}
