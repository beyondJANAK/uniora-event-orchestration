package com.uniora.objectstorage.utils;

import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.ObjectWriteResponse;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.http.Method;
import io.minio.messages.DeleteObject;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.LinkedList;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class MinioHelper {

    private final MinioClient minioClient;

    @SneakyThrows
    public ObjectWriteResponse uploadFile(String bucket, MultipartFile file, String objectName) {
        InputStream inputStream = file.getInputStream();
        return minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .contentType(file.getContentType())
                        .stream(inputStream, file.getSize(), -1)
                        .build());
    }

    @SneakyThrows
    public InputStream getObject(String bucket, String objectName) {
        return minioClient.getObject(
                GetObjectArgs.builder().bucket(bucket).object(objectName).build());
    }

    @SneakyThrows
    public String getPresignedUrl(String bucket, String objectName) {
        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .method(Method.GET)
                        .build());
    }

    @SneakyThrows
    public String getPresignedUrl(String bucket, String objectName, int expirySeconds) {
        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .method(Method.GET)
                        .expiry(expirySeconds)
                        .build());
    }

    @SneakyThrows
    public void removeObject(String bucket, String objectName) {
        minioClient.removeObject(
                RemoveObjectArgs.builder().bucket(bucket).object(objectName).build());
    }

    public void removeObjects(String bucket, List<String> objectNames) {
        List<DeleteObject> objects = new LinkedList<>();
        objectNames.forEach(name -> {
            objects.add(new DeleteObject(name));
            try {
                removeObject(bucket, name);
            } catch (Exception e) {
                log.error("Failed to remove object {}: {}", name, e.getMessage());
            }
        });
    }

    @SneakyThrows
    public boolean objectExists(String bucket, String objectName) {
        try {
            minioClient.statObject(StatObjectArgs.builder().bucket(bucket).object(objectName).build());
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
