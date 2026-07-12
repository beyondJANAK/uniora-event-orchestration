package com.uniora.shared_library.utils.handler;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.google.gson.Gson;
import com.uniora.shared_library.dto.res.PaginatedRes;
import org.springframework.data.domain.Page;

public class PaginatedResHandler {
    private static final Gson GSON = new Gson();

    public static <T> PaginatedRes<T> getPaginatedDataV1(Page<T> page) {
        return PaginatedRes.<T>builder()
                .content(page.getContent())
                .page(page.getNumber() + 1)
                .size(page.getNumberOfElements())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    public static <T> PaginatedRes<T> getPaginatedData(IPage<T> page) {
        return PaginatedRes.<T>builder()
                .content(page.getRecords())
                .page((int) page.getCurrent())
                .size((int) page.getSize())
                .totalElements(page.getTotal())
                .totalPages((int) page.getPages())
                .build();
    }

    public static <T> PaginatedRes<T> getPaginatedData(Page<String> page, Class<T> clazz) {
        return PaginatedRes.<T>builder()
                .content(page.getContent().stream()
                        .map(record -> GSON.fromJson(record, clazz))
                        .toList())
                .page(page.getNumber() + 1)
                .size(page.getNumberOfElements())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    public static <T> PaginatedRes<T> getPaginatedData(IPage<String> page, Class<T> clazz) {
        return PaginatedRes.<T>builder()
                .content(page.getRecords().stream()
                        .map(record -> GSON.fromJson(record, clazz))
                        .toList())
                .page((int) page.getCurrent())
                .size((int) page.getSize())
                .totalElements(page.getTotal())
                .totalPages((int) page.getPages())
                .build();
    }
}
