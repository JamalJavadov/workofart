package org.example.attproject.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.userFileDto.UserFileCreateDto;
import org.example.attproject.model.dto.userFileDto.UserFileResponseDto;
import org.example.attproject.model.dto.userFileDto.UserFileUpdateDto;
import org.example.attproject.model.mapper.UserFileMapper;
import org.example.attproject.service.UserFileService;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/files")
public class UserFileController {

    private final UserFileService service;
    private final UserFileMapper mapper;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(path = "/upload",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserFileResponseDto upload(
            @RequestPart("data") @Valid UserFileCreateDto userFileCreateDto,
            @RequestPart("file") MultipartFile file,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) throws IOException {
        var saved = service.uploadByUserId(userFileCreateDto, file, image);
        return mapper.toDto(saved);
    }

    /** 2) Bütün fayllar: yalnız authentication gəlir → email token-dən oxunur */
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/get-files")
    public org.springframework.data.domain.Page<UserFileResponseDto> list(
            Authentication authentication,
            @org.springframework.data.web.PageableDefault(
                    size = 12,              // default 12
                    sort = "id",            // default sort field
                    direction = org.springframework.data.domain.Sort.Direction.DESC
            ) org.springframework.data.domain.Pageable pageable
    ) {
        return service.listDtosByEmailPaged(authentication.getName(), pageable);
    }

    /** 3) Xüsusi faylın yüklənməsi (download): id + authentication (email) */
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id, Authentication auth) throws IOException {
        var dr = service.downloadAsResourceByIdForEmail(id, auth.getName()); // icazə + resource
        String encoded = URLEncoder.encode(dr.originalName(), StandardCharsets.UTF_8).replace("+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(dr.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encoded)
                .body(dr.resource());
    }

    /** Optional: flag dəyişmək: id + authentication (email) + ?value=true|false */
//    @PatchMapping("/{id}/flag")
//    @PreAuthorize("hasRole('USER')")
//    public UserFileResponseDto setFlag(@PathVariable Long id,
//                               @RequestParam boolean value,
//                               Authentication authentication) {
//        var updated = service.setFlagForEmail(id, authentication.getName(), value);
//        return mapper.toDto(updated);
//    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{fileId}/delete")
    public ResponseEntity<Void> deleteFileStrict(
            @PathVariable Long fileId
    ) {
        service.hardDeleteForEmail(fileId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(path = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserFileResponseDto update(
            @PathVariable Long id,
            @RequestPart("data") @Valid UserFileUpdateDto userFileUpdateDto,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        var updated = service.updateById(id, userFileUpdateDto, file, image);
        return mapper.toDto(updated);
    }
//    @PreAuthorize("hasRole('USER')")
//    @GetMapping("/{id}/image")
//    public ResponseEntity<Resource> image(@PathVariable Long id, Authentication auth) throws IOException {
//        var ir = service.imageAsResourceByIdForEmail(id, auth.getName());
//        return ResponseEntity.ok()
//                .contentType(MediaType.parseMediaType(ir.contentType()))
//                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic())
//                .eTag(ir.etag())
//                .body(ir.resource());
//    }

}

