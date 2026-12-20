package com.gdou.mapper;

import com.gdou.entity.Address;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AddressMapper {
    int insert(Address address);
    Address selectById(@Param("id") Long id);

    int updateById(Address address);

    int deleteById(@Param("id") Long id);
    List<Address> selectByUserId(@Param("userId") Integer userId);
    Address selectDefault(@Param("userId") Integer userId);
    Address selectLatest(@Param("userId") Integer userId);
    int clearDefault(@Param("userId") Integer userId);
}
