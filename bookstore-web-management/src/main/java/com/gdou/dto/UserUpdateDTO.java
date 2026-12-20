package com.gdou.dto;

import lombok.Data;

@Data
public class UserUpdateDTO {
    private String nickname;

    /** 头像 URL（由文件上传接口返回） */
    private String image;
}
