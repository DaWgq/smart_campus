package com.smartcampus.common;

import lombok.Data;

@Data
public class PageQuery {
    private long current = 1;
    private long pageSize = 10;
}
