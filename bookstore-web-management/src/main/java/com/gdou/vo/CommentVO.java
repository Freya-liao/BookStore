package com.gdou.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**评论展示对象*/

@Data
public class CommentVO {
    private Integer id;

    private Integer userId;

    private String nickname;

    private String userImage;

    private Integer bookId;

    private String content;

    private LocalDateTime createTime;
}
