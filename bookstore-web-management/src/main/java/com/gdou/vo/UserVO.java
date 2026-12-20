package com.gdou.vo;

import lombok.Data;

import java.time.LocalDateTime;
/**前端展示的用户信息（不含密码）*/

@Data
public class UserVO {
    private Integer id;

    private String username;

    private String nickname;

    private String image;

    private String role;

    private LocalDateTime createTime;
}
