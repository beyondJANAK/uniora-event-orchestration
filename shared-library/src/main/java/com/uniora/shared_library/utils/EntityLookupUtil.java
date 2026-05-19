package com.uniora.shared_library.utils;

import com.uniora.shared_library.base.entity.AuditEntity;
import com.uniora.shared_library.base.repository.GenericRepo;
import com.uniora.shared_library.config.CustomMessageSource;
import com.uniora.shared_library.enums.Message;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.utils.common.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.function.Supplier;

@Component
public class EntityLookupUtil {
    private static CustomMessageSource messageSource;

    public EntityLookupUtil(CustomMessageSource customMessageSource) {
        messageSource = customMessageSource;
    }

    public static <T extends AuditEntity> T findByIdOrThrow(GenericRepo<T, Long> repository, Long id, String message) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.get(Message.NOT_FOUND.getCode(), message)));
    }

    public static <T extends AuditEntity> T findByIdOrNew(GenericRepo<T, Long> repository, Long id, Supplier<T> supplier) {
        return Optional.ofNullable(id)
                        .map(value -> repository.findById(value)
                                .orElseThrow( () -> new ResourceNotFoundException(messageSource.get(Message.NOT_FOUND.getCode(), StringUtils.toTitleSpaced(supplier.get().getClass().getSimpleName())))) )
                .orElseGet(supplier);
    }

    public static <T extends AuditEntity> T findInactiveByIdOrThrow(GenericRepo<T, Long> repository, Long id, String message) {
        return repository.findInActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.get(Message.NOT_FOUND.getCode(), message)));
    }

    public static <T extends AuditEntity> T findByIdOrNull(GenericRepo<T, Long> repository, Long id) {
        return repository.findById(id)
                .orElse(null);
    }

    public static <T extends AuditEntity> void existsByIdOrThrow(GenericRepo<T, Long> repository, Long id, String message) {
        if (id == null || !repository.check(id)) {
            throw new ResourceNotFoundException(messageSource.get(Message.NOT_FOUND.getCode(), message));
        }
    }

    public static <T extends AuditEntity> Boolean deleteById(GenericRepo<T, Long> repository, Long id, String message) {
        AuditEntity entity = findByIdOrThrow(repository, id, message);
        repository.deleteById((Long) entity.getId());
        return true;
    }

}
