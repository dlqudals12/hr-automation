package com.hr.core.data.repository.project;

import com.hr.core.data.model.entity.project.GitRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 프로젝트별 Git 저장소와 clone 대상 행을 조회한다.
 */
public interface GitRepositoryRepository extends JpaRepository<GitRepository, Long> {

    List<GitRepository> findByProject_IdOrderBySortOrderAscIdAsc(Long projectId);

    Optional<GitRepository> findByIdAndProject_Id(Long id, Long projectId);

    Optional<GitRepository> findFirstByProject_IdOrderBySortOrderAscIdAsc(Long projectId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select repository from GitRepository repository where repository.id = :id")
    Optional<GitRepository> findForUpdateById(@Param("id") Long id);
}
