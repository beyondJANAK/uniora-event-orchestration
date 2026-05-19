package com.uniora.shared_library.utils.annotation.impl;

import com.uniora.shared_library.utils.annotation.ValidEnum;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class EnumValidator implements ConstraintValidator<ValidEnum, Object> {
    private List<String> acceptedValues;
    private boolean nullable = false;

    @Override
    public void initialize(ValidEnum annotation) {
        acceptedValues = Stream.of(annotation.enumClass().getEnumConstants())
                .map(Enum::name)
                .collect(Collectors.toList());
        nullable = annotation.nullable();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return nullable;
        }
        if (value instanceof String stringValue) {
            return acceptedValues.contains(stringValue);
        } else if (value instanceof List<?> listValue) {
            return listValue.stream().allMatch(item -> item instanceof String && acceptedValues.contains(item));
        }

        return false;
    }
}
