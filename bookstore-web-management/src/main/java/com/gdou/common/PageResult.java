package com.gdou.common;

import com.github.pagehelper.PageInfo;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.function.Function;

@Data
public class PageResult<T> implements Serializable {
    private Long total;

    private Long pages;

    private Long size;

    private Long current;

    private List<T> records;

    public static <T> PageResult<T> of(List<T> records) {
        PageInfo<T> page = new PageInfo<>(records);
        PageResult<T> result = new PageResult<>();

        result.setTotal(page.getTotal());

        result.setPages((long) page.getPages());

        result.setSize((long) page.getPageSize());

        result.setCurrent((long) page.getPageNum());

        result.setRecords(page.getList());

        return result;
    }
    public <R> PageResult<R> map(Function<T, R> converter) {
        PageResult<R> result = new PageResult<>();
        result.setTotal(total);
        result.setPages(pages);
        result.setSize(size);
        result.setCurrent(current);
        result.setRecords(records.stream().map(converter).toList());
        return result;
    }
}
