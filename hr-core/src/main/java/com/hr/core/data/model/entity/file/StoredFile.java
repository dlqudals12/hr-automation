package com.hr.core.data.model.entity.file;

import com.hr.core.data.model.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "file")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StoredFile extends BaseEntity {

    @Column(name = "originalName", nullable = false, length = 255)
    private String originalName;

    @Column(name = "storageKey", nullable = false, length = 500)
    private String storageKey;

    @Column(name = "contentType", length = 200)
    private String contentType;

    @Column(name = "fileSize", nullable = false)
    private long fileSize;

    @Column(name = "checksum", length = 128)
    private String checksum;

    @Builder
    public StoredFile(String originalName, String storageKey, String contentType, long fileSize, String checksum) {
        this.originalName = originalName;
        this.storageKey = storageKey;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.checksum = checksum;
    }
}
