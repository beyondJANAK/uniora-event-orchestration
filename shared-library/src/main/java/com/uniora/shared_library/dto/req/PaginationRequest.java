package com.uniora.shared_library.dto.req;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PaginationRequest extends DateRangeFilter {

    @Min(value = 1, message = "page.notnull")
    private int page = 0;

    @Min(value = 1, message = "row.notnull")
    private int size = 10;

    private Integer offset;
    private Integer limit;
    private Pageable pageable;

    public int getPage() {
        if (page == 0)
            return page;
        return page - 1;
    }

    //intended for mybatis only
    public <T> Page<T> getPagination() {
        return new Page<>(page, size);
    }

    public Integer getOffset() {
        return getPage() * size;
    }

    public Integer getLimit() {
        return size;
    }

    public Pageable getPageable() {
        return PageRequest.of(getPage(), getSize());
    }
}