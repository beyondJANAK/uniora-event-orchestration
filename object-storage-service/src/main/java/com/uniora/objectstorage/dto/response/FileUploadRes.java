package com.uniora.objectstorage.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FileUploadRes {
    private Long id;
    private String originalName;
    private String objectName;
    private String extension;
    private Long sizeBytes;
    private String mimeType;
}
