package com.uniora.shared_library.dto.req;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SearchFilter extends PaginationRequest {
    private String searchValue;

    public String getSearchValue() {
        return searchValue != null ? searchValue : "";
    }
}