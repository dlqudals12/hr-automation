package com.hr.file.domain.file.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.file.domain.file.dto.FileDownload;
import com.hr.file.domain.file.dto.response.FileRegistrationResponse;
import com.hr.file.domain.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 업무와 독립적인 파일 등록 및 권한이 있는 원본 다운로드 API다.
 */
@Tag(name = "공통 파일")
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    /**
     * 공통 파일 등록
     */
    @Operation(summary = "공통 파일 등록")
    @ApiResponse(responseCode = "200", description = "등록 성공",
            content = @Content(schema = @Schema(implementation = FileRegistrationResponse.class)))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SuccessResponse<FileRegistrationResponse> register(@RequestPart MultipartFile file,
                                                               Authentication authentication) throws IOException {
        // 파일 본문 스트림과 업로더를 공통 저장 서비스에 전달한다.
        return SuccessResponse.of(FileRegistrationResponse.from(fileService.store(file.getOriginalFilename(),
                file.getContentType(), file.getInputStream(), authentication.getName())));
    }

    /**
     * 공통 파일 다운로드
     */
    @Operation(summary = "공통 파일 다운로드")
    @ApiResponse(responseCode = "200", description = "파일 원본",
            content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                    schema = @Schema(type = "string", format = "binary")))
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/{fileId}")
    public ResponseEntity<FileSystemResource> download(@PathVariable Long fileId, Authentication authentication) {
        // 로그인 사용자가 접근할 수 있는 원본만 첨부 응답으로 내려준다.
        FileDownload file = fileService.download(fileId, authentication.getName());

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(file.getFileSize())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.getOriginalFileName(), StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(file.getResource());
    }
}
