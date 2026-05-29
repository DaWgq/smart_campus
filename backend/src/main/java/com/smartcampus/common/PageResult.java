package com.smartcampus.common;

import lombok.Data;
import java.util.List;

@Data
public class PageResult<T> {

    private long total;
    private long pageSize;
    private long current;
    private List<T> records;

    public static <T> PageResult<T> of(long total, long pageSize, long current, List<T> records) {
        PageResult<T> r = new PageResult<>();
        r.total = total;
        r.pageSize = pageSize;
        r.current = current;
        r.records = records;
        return r;
    }
}
