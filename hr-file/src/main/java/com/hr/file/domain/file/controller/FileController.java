package com.hr.file.domain.file.controller;

import com.hr.file.domain.file.dto.response.FileResponse;
import com.hr.file.domain.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Tag(name = "파일", description = "파일 API")
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService files;

    /**
     * 업로드 요청을 파일 서비스에 전달한다.
     */
    @Operation(summary = "업로드 요청을 파일 서비스에 전달한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FileResponse register(@RequestParam("file") MultipartFile upload) throws IOException {
        return files.register(upload);
    }

    /**
     * 로그인 사용자의 파일 메타데이터를 조회한다.
     */
    @Operation(summary = "로그인 사용자의 파일 메타데이터를 조회한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping("/{id}")
    public FileResponse file(@PathVariable Long id, Authentication authentication) {
        return files.file(id, authentication);
    }

    /**
     * 권한을 확인한 파일을 내려받는다.
     */
    @Operation(summary = "권한을 확인한 파일을 내려받는다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping("/{id}/download")
    public ResponseEntity<FileSystemResource> download(@PathVariable Long id, Authentication authentication) {
        return files.download(id, authentication);
    }
}
