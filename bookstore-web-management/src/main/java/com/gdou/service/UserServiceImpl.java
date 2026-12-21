package com.gdou.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.gdou.common.BusinessException;
import com.gdou.common.PageResult;
import com.gdou.common.ResultCode;
import com.gdou.dto.UserLoginDTO;
import com.gdou.dto.UserRegisterDTO;
import com.gdou.dto.UserUpdateDTO;
import com.gdou.entity.User;
import com.gdou.mapper.UserMapper;
import com.gdou.util.JwtUtil;
import com.gdou.vo.UserVO;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class UserServiceImpl implements UserService{
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;
    // 生成JWT token

    /**
     * 注册
     * 流程：查重 -> 密码 MD5 加密 -> 组装 User -> 插入数据库
     */
    @Override
    @Transactional(rollbackFor = Exception.class)   // 出错时回滚，避免脏数据
    public void register(UserRegisterDTO dto) {
        // 1.用户名已存在 → 抛业务异常（code=1001）
        if (userMapper.countByUsername(dto.getUsername()) > 0) {
            throw new BusinessException(ResultCode.USER_EXISTS);
        }

        // 2.组装User对象
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(DigestUtil.md5Hex(dto.getPassword()));  // 密码存MD5，不存明文
        user.setNickname(dto.getNickname() == null || dto.getNickname().isBlank()
                ? "未命名用户" : dto.getNickname());             // 昵称没填就给默认值
        user.setRole("user");  
        user.setCreateTime(LocalDateTime.now());

        // 3.插入数据库（XML里的insert，useGeneratedKeys 会把自增 id 回填到 user.id）
        userMapper.insert(user);
    }

    /**
     * 登录
     * 流程：按用户名查库 → 比对 MD5 密码 → 生成 token 返回
     */
    @Override
    public String login(UserLoginDTO dto) {
        // 1. 查用户
        User user = userMapper.selectByUsername(dto.getUsername());

        // 2. 用户不存在，或"输入密码的 MD5"和"库里的密码"不一致 -> 抛异常（code=1002）
        if (user == null || !DigestUtil.md5Hex(dto.getPassword()).equals(user.getPassword())) {
            throw new BusinessException(ResultCode.LOGIN_ERROR);
        }

        // 3. 校验通过，把 userId 和 role 签进 token 返回给前端
        return jwtUtil.createToken(user.getId(), user.getUsername(),user.getRole());
    }

    /**
      查询个人资料
      Controller传进来的userId来自UserContext(由 JWT 拦截器解析 token 得到）
     */
    @Override
    public UserVO getInfo(Integer userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
            // 用户不存在
        }
        // 把User实体转成UserVO（只暴露该给前端看的字段）
        return BeanUtil.copyProperties(user, UserVO.class);
    }

    /**
     修改昵称 / 头像
     只更新 dto里非空的字段，避免把其他字段覆盖成null
     */
    @Override
    public void updateInfo(Integer userId, UserUpdateDTO dto) {
        User user = new User();
        user.setId(userId);
        // 必须带id，XML的WHERE靠它定位
        if (dto.getNickname() != null) user.setNickname(dto.getNickname());
        if (dto.getImage() != null) user.setImage(dto.getImage());
        userMapper.updateById(user);
    }

    /**
      管理端：分页查询用户列表
      PageHelper.startPage会在之后的第一条查询上自动加LIMIT 分页
     */
    @Override
    public PageResult<UserVO> listUsers(Integer current, Integer size) {
        // 1.开启分页（current=第几页，size=每页几条）
        PageHelper.startPage(current, size);

        // 2.查出来的结果已被PageHelper 包装成 Page 对象（含 total、pages）
        // 3.PageResult.of分页信息再用 map 把 User 转成 UserVO
        return PageResult.of(userMapper.selectUserList())
                .map(user -> BeanUtil.copyProperties(user, UserVO.class));
    }

    /**
      管理端：删除用户
     */
    @Override
    public void deleteUser(Integer userId) {
        userMapper.deleteById(userId);
    }
}
