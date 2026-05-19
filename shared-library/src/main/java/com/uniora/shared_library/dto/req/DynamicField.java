package com.uniora.shared_library.dto.req;

import com.uniora.shared_library.enums.FieldType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DynamicField {
    private List<String> options;
    private boolean required;
    private String fieldName;
    private FieldType fieldType;
    private String inputType;
    private String labelName;
    private String minLength;
    private String maxLength;
}
