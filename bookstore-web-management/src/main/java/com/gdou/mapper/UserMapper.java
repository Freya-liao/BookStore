package com.gdou.mapper;

import com.gdou.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {
    int insert(User user);
    int updateById(User user);
    int deleteById(@Param("id") Integer id);
    User selectById(@Param("id") Integer id);
    User selectByUsername(@Param("username") String username);
    Long countByUsername(@Param("username") String username);
    List<User> selectUserList();
    Long countUserList();
}


