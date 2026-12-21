package com.hr.file.domain.file.service;

import com.hr.core.data.model.entity.file.StoredFile;
import com.hr.core.data.repository.file.StoredFileRepository;
import com.hr.core.global.contract.FileDownloadAccess;
import com.hr.core.global.exception.DataNotFoundException;
import com.hr.file.config.FileStorageProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FileServiceTest {

    @TempDir
    private Path storageDir;

    private final StoredFileRepository storedFileRepository = mock(StoredFileRepository.class);
    private final FileDownloadAccess fileDownloadAccess = mock(FileDownloadAccess.class);

    @BeforeEach
    void beginTransactionSynchronization() {
        // 트랜잭션 완료 전후의 디스크 상태를 각각 검증한다.
        TransactionSynchronizationManager.initSynchronization();
        when(storedFileRepository.save(any(StoredFile.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @AfterEach
    void clearTransactionSynchronization() {
        TransactionSynchronizationManager.clearSynchronization();
    }

    @Test
    void committedFileCanBeDownloadedByUploader() throws Exception {
        FileService fileService = new FileService(new FileStorageProperties(storageDir), storedFileRepository,
                List.of(fileDownloadAccess));
        byte[] original = {1, 2, 3};
        StoredFile file = fileService.store("test.txt", "text/plain", new ByteArrayInputStream(original), "writer");
        when(storedFileRepository.findById(1L)).thenReturn(Optional.of(file));

        // 커밋된 원본은 바이트와 크기를 그대로 유지한다.
        finish(TransactionSynchronization.STATUS_COMMITTED);
        assertThat(file.getFileSize()).isEqualTo(3L);
        assertThat(Path.of(file.getStoragePath()).getFileName().toString()).matches("[0-9a-f]{32}");
        assertThat(Files.readAllBytes(fileService.download(1L, "writer").getResource().getFile().toPath()))
                .containsExactly(original);

        // 독립 파일은 업로더와 다른 사용자에게 노출하지 않는다.
        assertThatThrownBy(() -> fileService.download(1L, "other")).isInstanceOf(DataNotFoundException.class);
    }

    @Test
    void transactionRollbackRemovesFilesFromTheSameRequest() {
        FileService fileService = new FileService(new FileStorageProperties(storageDir), storedFileRepository,
                List.of(fileDownloadAccess));
        byte[] original = {1};
        StoredFile first = fileService.store("first.txt", null, new ByteArrayInputStream(original), "writer");
        StoredFile second = fileService.store("second.txt", null, new ByteArrayInputStream(original), "writer");

        // 업무 데이터 저장이 실패하면 앞서 쓴 첨부를 모두 정리한다.
        finish(TransactionSynchronization.STATUS_ROLLED_BACK);
        assertThat(storageDir.resolve(first.getStoragePath())).doesNotExist();
        assertThat(storageDir.resolve(second.getStoragePath())).doesNotExist();
    }

    @Test
    void attachedFileRequiresBusinessAccessEvenForUploader() {
        FileService fileService = new FileService(new FileStorageProperties(storageDir), storedFileRepository,
                List.of(fileDownloadAccess));
        StoredFile file = fileService.store("attached.txt", null, new ByteArrayInputStream(new byte[] {1}), "writer");
        when(storedFileRepository.findById(1L)).thenReturn(Optional.of(file));
        when(fileDownloadAccess.isAttached(1L)).thenReturn(true);
        when(fileDownloadAccess.canDownload(1L, "colleague")).thenReturn(true);

        // 문의 접근을 잃은 업로더는 다운로드할 수 없고 현재 담당자는 받을 수 있다.
        assertThatThrownBy(() -> fileService.download(1L, "writer")).isInstanceOf(DataNotFoundException.class);
        assertThat(fileService.download(1L, "colleague").getOriginalFileName()).isEqualTo("attached.txt");
    }

    private void finish(int status) {
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(synchronization -> synchronization.afterCompletion(status));
    }
}
