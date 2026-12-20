package com.gdou.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发表评论参数
 */
@Data
public class CommentDTO {
    @NotNull(message = "图书ID不能为空")
    private Integer bookId;

    @NotBlank(message = "评论内容不能为空")
    @Size(max = 500, message = "评论最多 500 字")
    private String content;
}
