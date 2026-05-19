package com.uniora.shared_library.utils.convertor;

import com.uniora.shared_library.dto.req.DynamicField;
import com.uniora.shared_library.utils.common.StringUtils;

import java.util.List;
import java.util.Objects;

public class DynamicFieldConverter {
    public static DynamicField processDynamicField(DynamicField field) {
        String labelName = field.getLabelName();
        if (labelName != null) {
            labelName = StringUtils.toTitleSpaced(labelName);
            field.setLabelName(labelName);
            field.setFieldName(StringUtils.toCamelCase(labelName.replace(" ", "_")));
        }
        List<String> optionList = field.getOptions();
        if (Objects.nonNull(optionList) && !optionList.isEmpty()) {
            field.setOptions(optionList.stream().map(StringUtils::toTitleSpaced).toList());
        }
        return field;
    }
}
