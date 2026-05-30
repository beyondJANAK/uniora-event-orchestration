package con.uniora.objectstorage.entity;

import con.uniora.objectstorage.enums.ObjectType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@Entity
@Table(name = "stored_object")
@AllArgsConstructor
@NoArgsConstructor
public class StoredObject {

    @Id
    @SequenceGenerator(name = "object_seq_gen", sequenceName = "object_seq", allocationSize = 1)
    @GeneratedValue(generator = "object_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "object_name", nullable = false, unique = true)
    private String objectName;

    @Column(name = "original_file_name", nullable = false)
    private String originalFileName;

    @Column(name = "bucket", nullable = false)
    private String bucket;

    @Column(name = "mime_type")
    private String mimeType;

    @Column(name = "size_bytes")
    private Long sizeBytes;

    @Enumerated(EnumType.STRING)
    @Column(name = "object_type", nullable = false)
    private ObjectType objectType;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "upload_status", nullable = false)
    private UploadStatus uploadStatus = UploadStatus.PENDING;

    @Builder.Default
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum UploadStatus { PENDING, COMPLETE, ERROR }
}
