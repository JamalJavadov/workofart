package org.example.attproject.service;

import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.attproject.exception.FileNotFoundException;
import org.example.attproject.exception.UserNotFoundException;
import org.example.attproject.model.dto.userFileDto.UserFileCreateDto;
import org.example.attproject.model.dto.userFileDto.UserFileResponseDto;
import org.example.attproject.model.dto.userFileDto.UserFileUpdateDto;
import org.example.attproject.model.entity.AttUser;
import org.example.attproject.model.entity.Department;
import org.example.attproject.model.entity.Role;
// UserFileService.java  (YENİ İMPORTLAR ƏLAVƏ ET)
import org.example.attproject.model.mapper.UserFileMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;

import org.example.attproject.model.entity.UserFile;
import org.example.attproject.repository.AttUserRepository;
import org.example.attproject.repository.DepartmentRepository;
import org.example.attproject.repository.UserFileRepository;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserFileService {

    private static final long MAX_FILE_SIZE = 100 * 1024 * 1024; // 100MB
    // UserFileService.java  (SİNİFİN İÇİNDƏ SAHƏ YAXUD KONSTANT ƏLAVƏ ET)
    private static final int DEFAULT_THUMB_MAX_EDGE = 384;      // px
    private static final int DEFAULT_THUMB_MAX_BYTES = 200_000;  // ~80KB limit

    private final AttUserRepository userRepo;
    private final UserFileRepository fileRepo;
    private final LocalStorageService storage;
    private final UserFileMapper mapper;
    private final DepartmentRepository departmentRepo;

    @Transactional
    public UserFile uploadByUserId(UserFileCreateDto dto, MultipartFile mf, @Nullable MultipartFile image) {
        validateFile(mf);
        if (image != null && !image.isEmpty()) validateImage(image);

        var departments = departmentRepo.findAllById(dto.getDepartmentIds());
        try {
            var stored = storage.store(mf);

            var uf = new UserFile();
            uf.setFileName(dto.getFileName());
            uf.setDescription(dto.getDescription());
            uf.setDepartments(departments);
            uf.setOriginalName(sanitizeFilename(mf.getOriginalFilename()));
            uf.setStoredName(stored.storedName());
            uf.setContentType(determineContentType(mf));
            uf.setSizeBytes(mf.getSize());
            uf.setStoragePath(stored.storagePath());

            if (image != null && !image.isEmpty()) {
                var img = storage.store(image);
                uf.setImageOriginalName(sanitizeFilename(image.getOriginalFilename()));
                uf.setImageStoredName(img.storedName());
                uf.setImageContentType(determineImageContentType(image));
                uf.setImageSizeBytes(image.getSize());
                uf.setImageStoragePath(img.storagePath());
            }

            return fileRepo.save(uf);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store file(s)", ex);
        }
    }

    @Transactional(readOnly = true)
    public DownloadResource downloadAsResourceByIdForEmail(Long fileId, String email) throws IOException {
        var uf = findAndAuthorize(fileId, email); // departament uyğunluğu BURADA YOXLANIR
        var path = storage.resolve(uf.getStoredName());
        if (!Files.exists(path)) throw new RuntimeException("Physical file not found");
        var resource = new FileSystemResource(path);
        return new DownloadResource(resource, uf.getOriginalName(), uf.getContentType());
    }

    // UserFileService.java  (YENİ METOD ƏLAVƏ ET)
    @Transactional(readOnly = true)
    public List<UserFileResponseDto> listDtosByEmail(String email) {
        var files = listByEmail(email); // mövcud metod: filtrləmə + icazə

        return files.stream().map(uf -> {
            String imageUrl = null;
            String imageEtag = null;
            String thumbB64 = null;

            // Şəkil varsa – URL, ETag və default thumbnail hazırla
            if (uf.getImageStoredName() != null && !uf.getImageStoredName().isBlank()) {
                imageUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path("/api/v1/files/")
                        .path(String.valueOf(uf.getId()))
                        .path("/image")
                        .toUriString();

                try {
                    var p = storage.resolve(uf.getImageStoredName());
                    if (Files.exists(p)) {
                        imageEtag = Files.size(p) + "-" + Files.getLastModifiedTime(p).toMillis();
                        thumbB64 = buildInlineImageDataUri(p, uf.getImageContentType());
                    }
                } catch (IOException ignore) { /* optional: debug log */ }
            }

            var dto = mapper.toDto(uf);
            dto.setImageUrl(imageUrl);
            dto.setImageEtag(imageEtag);
            dto.setThumbnailBase64(thumbB64);
            return dto;
        }).toList();
    }


    @Transactional(readOnly = true)
    public Page<UserFileResponseDto> listDtosByEmailPaged(String email, Pageable pageable) {
        AttUser owner = userRepo.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found by email: " + email));

        boolean isAdmin = owner.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getRole()));

        Page<UserFile> page;
        if (isAdmin) {
            page = fileRepo.findAll(pageable);
        } else {
            Department userDept = owner.getDepartment();
            if (userDept == null) {
                // Boş department → boş nəticə qaytarırıq (security baxımından daha təhlükəsiz)
                return Page.empty(pageable);
            }
            page = fileRepo.findByDepartment(userDept, pageable);
        }

        // Map page -> page DTO (thumbnail, imageUrl, imageEtag doldururuq)
        List<UserFileResponseDto> content = page.getContent().stream().map(uf -> {
            String imageUrl = null;
            String imageEtag = null;
            String thumbB64 = null;

            if (uf.getImageStoredName() != null && !uf.getImageStoredName().isBlank()) {
                imageUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path("/api/v1/files/")
                        .path(String.valueOf(uf.getId()))
                        .path("/image")
                        .toUriString();

                try {
                    var p = storage.resolve(uf.getImageStoredName());
                    if (Files.exists(p)) {
                        imageEtag = Files.size(p) + "-" + Files.getLastModifiedTime(p).toMillis();
                        thumbB64 = buildInlineImageDataUri(p, uf.getImageContentType());
                    }
                } catch (IOException ignore) { /* optional: debug log */ }
            }

            var dto = mapper.toDto(uf);
            dto.setImageUrl(imageUrl);
            dto.setImageEtag(imageEtag);
            dto.setThumbnailBase64(thumbB64);
            return dto;
        }).toList();

        return new PageImpl<>(content, pageable, page.getTotalElements());
    }

    private String buildThumbnailDataUri(Path path, String contentType,
                                         int maxEdge, int maxBytes) throws IOException {
        if (path == null || maxEdge <= 0 || maxBytes <= 0) return null;

        ImageIO.setUseCache(false);

        // 1) Şəkli oxu (böyük piksel limiti ilə təhlükəsizlik)
        BufferedImage src = ImageIO.read(path.toFile());
        if (src == null) return null;
        long pixels = (long) src.getWidth() * src.getHeight();
        if (pixels > 100_000_000L) return null; // 100MP sərhəd (tənzimlənə bilər)

        // 2) Ölçüləri hesabla
        int w = src.getWidth(), h = src.getHeight();
        double scale = Math.min(1.0, (double) maxEdge / Math.max(w, h));
        int tw = Math.max(1, (int) Math.round(w * scale));
        int th = Math.max(1, (int) Math.round(h * scale));

        // 3) Alpha varsa saxla; yoxdursa RGB
        boolean hasAlpha = src.getColorModel() != null && src.getColorModel().hasAlpha();
        boolean requestPng = contentType != null && contentType.toLowerCase().contains("png");
        String format = (hasAlpha || requestPng) ? "png" : "jpeg";

        int outType = hasAlpha ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        BufferedImage out = new BufferedImage(tw, th, outType);

        // 4) Yüksək keyfiyyətli miqyaslama
        Graphics2D g = out.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.drawImage(src, 0, 0, tw, th, null);
        } finally {
            g.dispose();
        }

        // 5) Yaz və ölçü limitinə uyğunlaşdır
        byte[] bytes;
        if ("jpeg".equals(format)) {
            // JPEG üçün kompressiyanı mərhələli azalt
            bytes = writeJpegWithTargetSize(out, maxBytes);
            if (bytes == null) return null;
        } else {
            // PNG: sığmırsa və alpha yoxdursa, JPEG-ə fallback edə bilərik
            bytes = toBytes(out, "png");
            if (bytes.length > maxBytes && !hasAlpha) {
                byte[] jpegTry = writeJpegWithTargetSize(out, maxBytes);
                if (jpegTry == null) return null;
                format = "jpeg";
                bytes = jpegTry;
            }
            if (bytes.length > maxBytes) return null;
        }

        String ct = "image/" + format;
        String b64 = Base64.getEncoder().encodeToString(bytes);
        return "data:" + ct + ";base64," + b64;
    }

    // Yardımçı: JPEG kompressiyasını hədəf ölçüyə endirir
    private static byte[] writeJpegWithTargetSize(BufferedImage img, int maxBytes) throws IOException {
        float q = 0.9f;
        final float minQ = 0.4f; // daha aşağı keyfiyyət istəmirsinizsə limit
        byte[] best = null;

        do {
            byte[] attempt = writeJpeg(img, q);
            if (attempt.length <= maxBytes) return attempt;
            best = attempt;
            q -= 0.1f;
        } while (q >= minQ);

        // sığmadısa (və yenə də çoxdursa) null qaytar
        return (best != null && best.length <= maxBytes) ? best : null;
    }

    private static byte[] writeJpeg(BufferedImage img, float quality) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
        ImageWriteParam param = writer.getDefaultWriteParam();
        if (param.canWriteCompressed()) {
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(quality);
        }
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(baos)) {
            writer.setOutput(ios);
            writer.write(null, new IIOImage(img, null, null), param);
        } finally {
            writer.dispose();
        }
        return baos.toByteArray();
    }

    private static byte[] toBytes(BufferedImage img, String format) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(img, format, baos);
            return baos.toByteArray();
        }
    }


    @Transactional(readOnly = true)
    public DownloadResource imageAsResourceByIdForEmail(Long fileId, String email) throws IOException {
        var uf = findAndAuthorize(fileId, email);
        if (uf.getImageStoredName() == null) throw new FileNotFoundException("No image");
        var path = storage.resolve(uf.getImageStoredName());
        if (!Files.exists(path)) throw new RuntimeException("Image not found");
        var resource = new FileSystemResource(path);
        String etag = String.valueOf(Files.size(path)) + "-" + Files.getLastModifiedTime(path).toMillis();
        return new DownloadResource(resource, uf.getImageOriginalName(), uf.getImageContentType(), etag);
    }

    private void validateImage(MultipartFile img) {
        if (img == null || img.isEmpty()) throw new IllegalArgumentException("Image cannot be empty");
        if (img.getSize() > 5 * 1024 * 1024) throw new IllegalArgumentException("Image exceeds 5MB");
        String ct = Optional.ofNullable(img.getContentType()).orElse("");
        if (!List.of("image/png","image/jpeg","image/webp").contains(ct)) {
            throw new IllegalArgumentException("Unsupported image type");
        }
    }

    private String determineImageContentType(MultipartFile img) {
        String ct = img.getContentType();
        if (ct != null && !ct.isBlank()) return ct;
        try {
            String fn = img.getOriginalFilename();
            if (fn != null) {
                String probed = Files.probeContentType(Path.of(fn));
                if (probed != null) return probed;
            }
        } catch (IOException ignore) { }
        return "image/jpeg";
    }

    private UserFile findAndAuthorize(Long fileId, String email) {
        var owner = userRepo.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + email));

        var uf = fileRepo.findById(fileId)
                .orElseThrow(() -> new FileNotFoundException("File not found"));
        for (Role r : owner.getRoles()) {
            if (r.getRole().equals("ADMIN")){
                return uf;
            }
        }
        boolean lamp = false;
        for (Department d : uf.getDepartments()){
            if (owner.getDepartment().equals(d)){
                lamp = true;
                return uf;
            }
        }
        throw new UserNotFoundException("User not found: " + email);

        // departament uyğunluğu (listByEmail-dəkini eyni qaydada tətbiq et)
//        Department userDept = owner.getDepartment();
//        if (userDept == null) throw new RuntimeException("Unauthorized");
//        Set<Long> allowedDeptIds = new HashSet<>();
//        for (Department d = userDept; d != null; d = d.getParentDepartment()) {
//            if (d.getId() != null) allowedDeptIds.add(d.getId());
//        }
//        boolean allowed = uf.getDepartments() != null &&
//                uf.getDepartments().stream()
//                        .map(Department::getId)
//                        .filter(Objects::nonNull)
//                        .anyMatch(allowedDeptIds::contains);
//        if (!allowed) throw new RuntimeException("Forbidden");
//        return uf;
    }

    public record DownloadResource(Resource resource, String originalName, String contentType, String... extra) {
        public String etag() { return extra.length > 0 ? extra[0] : null; }
    }


    @Transactional(readOnly = true)
    public List<UserFile> listByEmail(String email) {
        log.debug("Fetching file list for email: {}", email);

        AttUser owner = userRepo.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found by email: " + email));
        for (Role r : owner.getRoles()) {
            if (r.getRole().equals("ADMIN")){
                return fileRepo.findAll();
            }
        }
        return fileRepo.findAll().stream()
                .filter(userFile -> {
                    for (Department d : userFile.getDepartments()){
                        if (owner.getDepartment().equals(d)){
                            return true;
                        }
                    }
                    return false;
                }).toList();
//        return  fileRepo.findAll().stream()
//                .filter(uf -> {
//                    Department userDept = owner.getDepartment();
//                    if (userDept == null) return false;
//
//                    // user department + bütün ancestor parent-ları topla
//                    Set<Long> allowedDeptIds = new HashSet<>();
//                    for (Department d = userDept; d != null; d = d.getParentDepartment()) {
//                        if (d.getId() != null) allowedDeptIds.add(d.getId());
//                    }
//
//                    // faylın department-lərindən hər hansı biri allowed siyahısındadırsa -> görünür
//                    return uf.getDepartments() != null
//                            && uf.getDepartments().stream()
//                            .map(Department::getId)
//                            .filter(Objects::nonNull)
//                            .anyMatch(allowedDeptIds::contains);
//                })
//                .toList();
    }

    @Transactional
    public UserFile updateById(Long fileId,
                               UserFileUpdateDto dto,
                               @Nullable MultipartFile newFile,
                               @Nullable MultipartFile newImage) {

        // 1) Mövcud faylı tap
        UserFile uf = fileRepo.findById(fileId)
                .orElseThrow(() -> new FileNotFoundException("File not found: " + fileId));

        // 2) Department-ləri yenilə
        var departments = departmentRepo.findAllById(dto.getDepartmentIds());
        if (departments == null || departments.isEmpty()) {
            throw new IllegalArgumentException("At least one valid department must be provided");
        }
        uf.setDepartments(departments);

        // 3) Metadata yenilə
        uf.setFileName(dto.getFileName());
        uf.setDescription(dto.getDescription());

        // 4) Əsas faylı dəyişmək (optional)
        if (newFile != null && !newFile.isEmpty()) {
            validateFile(newFile);

            // Köhnə fiziki faylı sil
            deleteIfExistsQuietly(uf.getStoredName(), fileId, "MAIN");

            try {
                var stored = storage.store(newFile);
                uf.setOriginalName(sanitizeFilename(newFile.getOriginalFilename()));
                uf.setStoredName(stored.storedName());
                uf.setContentType(determineContentType(newFile));
                uf.setSizeBytes(newFile.getSize());
                uf.setStoragePath(stored.storagePath());
            } catch (IOException ex) {
                throw new RuntimeException("Failed to store updated main file", ex);
            }
        }

        // 5) Şəkili silmək/dəyişmək
        boolean removeImage = Boolean.TRUE.equals(dto.getRemoveImage());

        // 5.1) Mövcud şəkili silmək istəyirsə
        if (removeImage) {
            deleteIfExistsQuietly(uf.getImageStoredName(), fileId, "IMAGE");
            uf.setImageOriginalName(null);
            uf.setImageStoredName(null);
            uf.setImageContentType(null);
            uf.setImageSizeBytes(null);
            uf.setImageStoragePath(null);
        }

        // 5.2) Yeni şəkil göndərilibsə
        if (newImage != null && !newImage.isEmpty()) {
            validateImage(newImage);

            // Mövcud şəkil varsa sil
            deleteIfExistsQuietly(uf.getImageStoredName(), fileId, "IMAGE");

            try {
                var imgStored = storage.store(newImage);
                uf.setImageOriginalName(sanitizeFilename(newImage.getOriginalFilename()));
                uf.setImageStoredName(imgStored.storedName());
                uf.setImageContentType(determineImageContentType(newImage));
                uf.setImageSizeBytes(newImage.getSize());
                uf.setImageStoragePath(imgStored.storagePath());
            } catch (IOException ex) {
                throw new RuntimeException("Failed to store updated image file", ex);
            }
        }

        // 6) Save & return
        return fileRepo.save(uf);
    }

    private String buildInlineImageDataUri(Path path, String contentType) throws IOException {
        if (path == null) {
            return null;
        }

        // Content-Type boşdursa diskdən tapmağa çalış
        String ct = contentType;
        if (ct == null || ct.isBlank()) {
            ct = Files.probeContentType(path);
            if (ct == null || ct.isBlank()) {
                ct = "image/jpeg"; // default
            }
        }

        byte[] bytes = Files.readAllBytes(path);
        String b64 = Base64.getEncoder().encodeToString(bytes);

        return "data:" + ct + ";base64," + b64;
    }

    @Transactional(readOnly = true)
    public byte[] downloadByIdForEmail(Long fileId, String email) {
        log.info("Starting file download. FileId: {}, Email: {}", fileId, email);

        var owner = userRepo.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found by email: " + email));
//        List<UserFile> files = listByEmail(email); bu elave yoxlama qati olacaq

        UserFile uf = fileRepo.findById(fileId).orElseThrow(()-> new FileNotFoundException("fayl tapılmadı"));

        try {
            Path filePath = storage.resolve(uf.getStoredName());

            if (!Files.exists(filePath)) {
                throw new RuntimeException("Physical file not found: " + uf.getStoredName());
            }

            long fileSize = Files.size(filePath);
            log.debug("Reading file: {}, Size: {} bytes", filePath, fileSize);

            byte[] content = Files.readAllBytes(filePath);
            log.info("File downloaded successfully. FileId: {}, Size: {} bytes", fileId, content.length);

            return content;
        } catch (IOException e) {
            log.error("Failed to read file. FileId: {}", fileId, e);
            throw new RuntimeException("Failed to read file: " + uf.getOriginalName(), e);
        } catch (OutOfMemoryError e) {
            log.error("Out of memory while reading file. FileId: {}, Size: {} bytes", fileId, uf.getSizeBytes(), e);
            throw new RuntimeException("File too large to process: " + uf.getOriginalName(), e);
        }
    }

//    public InputStream downloadAsStreamByIdForEmail(Long fileId, String email) {
//        log.info("Starting file stream download. FileId: {}, Email: {}", fileId, email);
//
//        var owner = userRepo.findByEmail(email)
//                .orElseThrow(() -> new UserNotFoundException("User not found by email: " + email));
//
//        var uf = fileRepo.findByIdAndOwner(fileId, owner)
//                .orElseThrow(() -> new RuntimeException("File not found or not owned: " + fileId));
//
//        try {
//            Path filePath = storage.resolve(uf.getStoredName());
//
//            if (!Files.exists(filePath)) {
//                log.error("Physical file not found: {}", filePath);
//                throw new RuntimeException("Physical file not found: " + uf.getStoredName());
//            }
//
//            return Files.newInputStream(filePath);
//        } catch (IOException e) {
//            log.error("Failed to open file stream. FileId: {}", fileId, e);
//            throw new RuntimeException("Failed to open file stream: " + uf.getOriginalName(), e);
//        }
//    }

//    @Transactional
//    public UserFile setFlagForEmail(Long fileId, String email, boolean flagged) {
//        log.debug("Setting flag for file. FileId: {}, Email: {}, Flagged: {}", fileId, email, flagged);
//
//        var owner = userRepo.findByEmail(email)
//                .orElseThrow(() -> new UserNotFoundException("User not found by email: " + email));
//
//        var uf = fileRepo.findByIdAndOwner(fileId, owner)
//                .orElseThrow(() -> new RuntimeException("File not found or not owned: " + fileId));
//
//        uf.setFlagged(flagged);
//        return fileRepo.save(uf);
//    }

    @Transactional
    public void softDeleteForEmail(Long fileId) {

        var uf = fileRepo.findById(fileId).orElseThrow(()-> new FileNotFoundException("File tapılmadı"));
        uf.setDeleted(true);
        fileRepo.save(uf);

        log.info("File soft deleted successfully. FileId: {}", fileId);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    String.format("File size exceeds maximum allowed size of %d MB", MAX_FILE_SIZE / (1024 * 1024))
            );
        }

        String filename = file.getOriginalFilename();
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("Filename cannot be empty");
        }

        if (filename.contains("..")) {
            throw new IllegalArgumentException("Filename contains invalid path sequence: " + filename);
        }
    }

    private String sanitizeFilename(String filename) {
        if (filename == null) {
            return "unnamed_file";
        }

        return filename.replaceAll("[^a-zA-Z0-9._-]", "_")
                .replaceAll("_{2,}", "_");
    }

    @Transactional
    public boolean hardDeleteForEmail(Long fileId) {
        // 1) Metadata götürək
        var uf = fileRepo.findById(fileId)
                .orElseThrow(() -> new FileNotFoundException("File tapılmadı"));

        // 2) Fiziki faylları sil: əsas fayl + varsa şəkil
        deleteIfExistsQuietly(uf.getStoredName(), fileId, "MAIN");
        deleteIfExistsQuietly(uf.getImageStoredName(), fileId, "IMAGE");

        // 3) DB-dən sil
        int deleted = fileRepo.deleteUserFileById(fileId);
        return deleted > 0;
    }

    private void deleteIfExistsQuietly(String storedName, Long fileId, String kind) {
        if (storedName == null || storedName.isBlank()) {
            return; // şəkil yoxdursa və ya ad boşdursa, keç
        }
        try {
            var path = storage.resolve(storedName);
            if (Files.deleteIfExists(path)) {
                log.info("{} physical file deleted for fileId={}: {}", kind, fileId, path);
            } else {
                log.warn("{} physical file not found at delete time for fileId={}: {}", kind, fileId, path);
            }
        } catch (IOException ex) {
            // idempotent davranış: davam edirik, DB qeydini yenə də siləcəyik
            log.warn("Failed to delete {} physical file for fileId={}, storedName={}", kind, fileId, storedName, ex);
        }
    }


    private String determineContentType(MultipartFile file) {
        String contentType = file.getContentType();

        if (contentType != null && !contentType.isBlank()) {
            return contentType;
        }

        String filename = file.getOriginalFilename();
        if (filename != null) {
            try {
                Path path = Path.of(filename);
                String probed = Files.probeContentType(path);
                if (probed != null) {
                    return probed;
                }
            } catch (IOException e) {
                log.warn("Failed to probe content type for file: {}", filename, e);
            }
        }

        return "application/octet-stream";
    }
}