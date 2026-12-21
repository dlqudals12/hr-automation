package com.hr.core.data.repository.file;

import com.hr.core.data.model.entity.file.StoredFile;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 공통 파일 메타데이터를 저장하고 파일 ID로 조회한다.
 */
public interface StoredFileRepository extends JpaRepository<StoredFile, Long> {
}
