package com.gdou.service;

import cn.hutool.core.bean.BeanUtil;
import com.gdou.common.BusinessException;
import com.gdou.common.ResultCode;
import com.gdou.dto.AddressDTO;
import com.gdou.entity.Address;
import com.gdou.mapper.AddressMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressServiceImpl implements AddressService {
    @Autowired
    private AddressMapper addressMapper;

    @Override
    public List<Address> listMy(Integer userId) {
        return addressMapper.selectByUserId(userId);
    }

    @Override
    public Address getDefault(Integer userId) {
        Address address = addressMapper.selectDefault(userId);
        return address == null ? addressMapper.selectLatest(userId) : address;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(AddressDTO dto, Integer userId) {
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) clearDefault(userId);
        if (dto.getId() != null) {
            Address exist = addressMapper.selectById(dto.getId());
            if (exist == null || !exist.getUserId().equals(userId)) throw new BusinessException(ResultCode.NOT_FOUND);
            Address address = BeanUtil.copyProperties(dto, Address.class);
            address.setUserId(userId);
            addressMapper.updateById(address);
        } else {
            Address address = BeanUtil.copyProperties(dto, Address.class);
            address.setId(null);
            address.setUserId(userId);
            if (address.getIsDefault() == null) address.setIsDefault(0);
            addressMapper.insert(address);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Integer userId) {
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) throw new BusinessException(ResultCode.NOT_FOUND);
        addressMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long id, Integer userId) {
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) throw new BusinessException(ResultCode.NOT_FOUND);
        clearDefault(userId);
        Address update = new Address();
        update.setId(id);
        update.setIsDefault(1);
        addressMapper.updateById(update);
    }

    private void clearDefault(Integer userId) {
        addressMapper.clearDefault(userId);
    }
}
