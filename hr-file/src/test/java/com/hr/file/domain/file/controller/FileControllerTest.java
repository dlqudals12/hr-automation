package com.hr.file.domain.file.controller;

import com.hr.file.global.properties.FileProperties;
import com.hr.file.data.repository.file.StoredFileRepository;
import com.hr.file.domain.file.service.FileService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class FileControllerTest {
    @TempDir Path temp;

    /**
     * 경로 구분자가 포함된 파일명은 저장 전에 차단한다.
     */
    @Test void rejectsPathTraversal() {
        StoredFileRepository files = mock(StoredFileRepository.class);
        FileProperties properties = new FileProperties();
        properties.setStorageDir(temp.toString());
        FileService service = new FileService(files, properties);
        var upload = new MockMultipartFile("file", "../secret.txt", "text/plain", "test".getBytes());
        ResponseStatusException failure = assertThrows(ResponseStatusException.class, () -> service.register(upload));
        assertEquals(HttpStatus.BAD_REQUEST, failure.getStatusCode());
        verifyNoInteractions(files);
    }
}
