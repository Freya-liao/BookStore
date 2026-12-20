package com.gdou.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Address {
    private Long id;

    private Integer userId;

    private String receiverName;

    private String receiverPhone;

    private String detailAddress;

    /** 是否默认：1 是，0 否 */
    private Integer isDefault;

    private LocalDateTime createTime;
}
