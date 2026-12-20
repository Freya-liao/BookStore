package com.gdou.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Favorite {
    private Integer id;

    private Integer userId;

    /** 注意：原表 book_id 为 INT */
    private Integer bookId;

    private LocalDateTime createTime;


}
