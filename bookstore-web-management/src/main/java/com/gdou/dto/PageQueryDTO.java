package com.gdou.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 通用分页参数
 */
@Data
public class PageQueryDTO {
    @Min(value = 1, message = "页码从 1 开始")
    private Integer current = 1;

    @Min(value = 1, message = "每页条数至少 1")
    private Integer size = 10;
}
