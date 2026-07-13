package com.uniora.objectstorage.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.time.LocalDate;

@Getter @RequiredArgsConstructor
public enum ObjectType {
    IMAGE("object/image", true),
    DOCUMENT("object/document", true),
    OTHER("object/other", true);

    private final String basePrefix;
    private final boolean usesDatePrefix;

    public String generatePath(String objectIdWithExt) {
        String path = this.basePrefix;
        if (this.usesDatePrefix) {
            LocalDate now = LocalDate.now();
            path += "/" + now.getYear() + "/" + String.format("%02d", now.getMonthValue());
        }
        return path + "/" + objectIdWithExt;
    }
}
