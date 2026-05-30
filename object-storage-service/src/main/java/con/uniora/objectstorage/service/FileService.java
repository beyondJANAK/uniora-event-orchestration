package con.uniora.objectstorage.service;

import con.uniora.objectstorage.dto.request.FileUploadReq;
import con.uniora.objectstorage.dto.response.FileUploadRes;
import con.uniora.objectstorage.dto.response.FileUrlRes;
import con.uniora.objectstorage.entity.StoredObject;
import con.uniora.objectstorage.enums.ObjectType;
import con.uniora.objectstorage.props.MinioProperties;
import con.uniora.objectstorage.repository.ObjectRepository;
import con.uniora.objectstorage.utils.MinioHelper;
import con.uniora.objectstorage.utils.ObjectUtils;
import io.minio.MinioClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FileService extends MinioHelper {
    private final ObjectRepository objectRepository;
    private final MinioProperties minioProperties;

    public FileService(MinioClient minioClient, ObjectRepository objectRepository, MinioProperties minioProperties) {
        super(minioClient);
        this.objectRepository = objectRepository;
        this.minioProperties = minioProperties;
    }

    // ─── Upload ───
    @Transactional
    public List<FileUploadRes> uploadFiles(FileUploadReq req) {
        if (req.getFiles() == null || req.getFiles().isEmpty()) {
            throw new RuntimeException("Files must not be null or empty");
        }

        ObjectType type = req.getType() != null ? req.getType() : ObjectType.OTHER;

        return req.getFiles().stream().map(file -> {
            String originalName = file.getOriginalFilename();
            String objectName = ObjectUtils.generateObjectName(type, originalName);

            uploadFile(minioProperties.getBucket(), file, objectName);

            StoredObject stored = objectRepository.save(StoredObject.builder()
                    .objectName(objectName)
                    .originalFileName(originalName)
                    .bucket(minioProperties.getBucket())
                    .mimeType(file.getContentType())
                    .sizeBytes(file.getSize())
                    .objectType(type)
                    .uploadStatus(StoredObject.UploadStatus.COMPLETE)
                    .build());

            log.info("Uploaded: {} -> {} ({} bytes)", originalName, objectName, file.getSize());

            return FileUploadRes.builder()
                    .id(stored.getId())
                    .originalName(originalName)
                    .objectName(objectName)
                    .extension(ObjectUtils.extractExt(originalName))
                    .sizeBytes(file.getSize())
                    .mimeType(file.getContentType())
                    .build();
        }).collect(Collectors.toList());
    }

    public FileUrlRes getFileUrl(Long id) {
        StoredObject obj = objectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found with id: " + id));

        String url = getPresignedUrl(obj.getBucket(), obj.getObjectName(),
                minioProperties.getPresignedExpiration());

        return FileUrlRes.builder()
                .id(obj.getId())
                .originalName(obj.getOriginalFileName())
                .presignedUrl(url)
                .expiresInSeconds(minioProperties.getPresignedExpiration())
                .build();
    }

    public Resource getFileAsResource(Long id) {
        StoredObject obj = objectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found with id: " + id));

        try (InputStream is = getObject(obj.getBucket(), obj.getObjectName())) {
            byte[] content = is.readAllBytes();
            return new ByteArrayResource(content) {
                @Override
                public String getFilename() {
                    return obj.getOriginalFileName();
                }
            };
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file from MinIO", e);
        }
    }

    @Transactional
    public boolean deleteFiles(List<Long> fileIds) {
        try {
            List<StoredObject> objects = objectRepository.findAllByIdIn(fileIds);
            List<String> objectNames = objects.stream()
                    .map(StoredObject::getObjectName)
                    .collect(Collectors.toList());

            removeObjects(minioProperties.getBucket(), objectNames);
            objectRepository.deleteAllById(fileIds);

            log.info("Deleted {} files", fileIds.size());
            return true;
        } catch (Exception e) {
            log.error("Failed to delete files: {}", e.getMessage());
            return false;
        }
    }
}
