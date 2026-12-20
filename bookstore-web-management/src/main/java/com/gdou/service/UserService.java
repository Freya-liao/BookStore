package com.gdou.service;

import com.gdou.common.PageResult;
import com.gdou.dto.UserLoginDTO;
import com.gdou.dto.UserRegisterDTO;
import com.gdou.dto.UserUpdateDTO;
import com.gdou.vo.UserVO;

import java.util.List;

/** 用户业务接口 */

public interface UserService {
    /** 注册 */
    void register(UserRegisterDTO dto);

    /** 登录：返回 JWT token */
    String login(UserLoginDTO dto);

    /** 个人信息 */
    UserVO getInfo(Integer userId);

    /** 修改昵称 / 头像 */
    void updateInfo(Integer userId, UserUpdateDTO dto);

    /** 管理端：用户列表（可选，没做管理端可删） */
    PageResult<UserVO> listUsers(Integer current, Integer size);

    /** 管理端：删除用户（可选） */
    void deleteUser(Integer userId);
}
