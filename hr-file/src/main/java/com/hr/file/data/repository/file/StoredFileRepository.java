package com.hr.file.data.repository.file;

import com.hr.core.data.model.entity.file.StoredFile;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 로컬 저장소 파일의 메타데이터와 소유자 감사 필드를 조회한다.
 */
public interface StoredFileRepository extends JpaRepository<StoredFile, Long> { }
