package com.uniora.objectstorage.utils;

import com.uniora.objectstorage.enums.ObjectType;

import java.util.UUID;

public class ObjectUtils {

    public static String generateObjectName(ObjectType type, String originalFilename) {
        String fileId = UUID.randomUUID() + extractExt(originalFilename);
        return type.generatePath(fileId);
    }

    public static String extractExt(String fileName) {
        if (fileName == null) return "";
        int dot = fileName.lastIndexOf('.');
        return (dot == -1) ? "" : fileName.substring(dot);
    }
}
