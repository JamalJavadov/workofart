package org.example.attproject.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_files")
public class UserFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    @ManyToOne(optional = false, fetch = FetchType.LAZY)
//    @JoinColumn(name = "owner_id", nullable = false)
//    private AttUser owner;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_files_departments",
            joinColumns = @JoinColumn(name = "user_file_id"),
            inverseJoinColumns = @JoinColumn(name = "department_id")
    )
    private List<Department> departments;

    private String fileName;
    private String description;
    // --- yeni sahələr ---
    @Column(name = "image_stored_name")
    private String imageStoredName;

    @Column(name = "image_original_name")
    private String imageOriginalName;

    @Column(name = "image_content_type")
    private String imageContentType;

    @Column(name = "image_size_bytes")
    private Long imageSizeBytes;

    @Column(name = "image_storage_path")
    private String imageStoragePath;

    @Column(nullable = false, length = 255) private String originalName;
    @Column(nullable = false, unique = true, length = 255) private String storedName;
    @Column(nullable = false, length = 120) private String contentType;
    @Column(nullable = false) private long sizeBytes;
    @Column(nullable = false, length = 512) private String storagePath;

    @Column(nullable = false) private boolean flagged = false;
    @Column(nullable = false) private boolean deleted = false;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();
    // getters/setters
}

