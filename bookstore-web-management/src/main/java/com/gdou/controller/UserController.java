package com.gdou.controller;

import com.gdou.common.Result;
import com.gdou.dto.UserLoginDTO;
import com.gdou.dto.UserRegisterDTO;
import com.gdou.dto.UserUpdateDTO;
import com.gdou.service.FileService;
import com.gdou.service.UserService;
import com.gdou.util.UserContext;
import com.gdou.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private FileService fileService;

    /**
     * 注册（公开）
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody UserRegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    /**
     * 登录（公开），返回 JWT 令牌
     */
    @PostMapping("/login")
    public Result<String> login(@Valid @RequestBody UserLoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    /**
     * 个人信息
     */
    @GetMapping("/info")
    public Result<UserVO> info() {
        return Result.success(userService.getInfo(UserContext.getUserId().intValue()));
    }

    /**
     * 修改昵称 / 头像地址
     */
    @PutMapping("/info")
    public Result<Void> updateInfo(@RequestBody UserUpdateDTO dto) {
        userService.updateInfo(UserContext.getUserId().intValue(), dto);
        return Result.success();
    }

    /**
     * 上传头像
     */
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String url = fileService.upload(file);
        UserUpdateDTO dto = new UserUpdateDTO();
        dto.setImage(url);
        userService.updateInfo(UserContext.getUserId().intValue(), dto);
        return Result.success(url);
    }
}
