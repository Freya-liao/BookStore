package com.gdou.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddressDTO {
    /** 编辑时传入地址 ID，新增时不传 */
    private Long id;

    @NotBlank(message = "收货人姓名不能为空")
    private String receiverName;

    @NotBlank(message = "收货人电话不能为空")
    private String receiverPhone;

    @NotBlank(message = "详细地址不能为空")
    private String detailAddress;

    /** 是否默认：1 是 / 0 否 */
    private Integer isDefault = 0;

}
