package com.gdou.service;

import com.gdou.dto.AddressDTO;
import com.gdou.entity.Address;

import java.util.List;

public interface AddressService {
    List<Address> listMy(Integer userId);

    /** 取默认地址；没有默认地址时返回最近添加的一条 */
    Address getDefault(Integer userId);

    /** 新增或编辑地址 */
    void save(AddressDTO dto, Integer userId);

    void delete(Long id, Integer userId);

    void setDefault(Long id, Integer userId);
}
