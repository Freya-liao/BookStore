package com.gdou.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {

    private Integer id;

    private String username;

    private String password;

    private String nickname;

    private String image;

    /** 角色：user 普通用户 / admin 管理员 */
    private String role;

    private LocalDateTime createTime;

}
