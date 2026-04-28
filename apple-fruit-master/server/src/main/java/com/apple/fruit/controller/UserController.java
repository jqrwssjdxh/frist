package com.apple.fruit.controller;

import com.apple.fruit.common.Result;
import com.apple.fruit.dto.*;
import com.apple.fruit.entity.User;
import com.apple.fruit.service.EmailCodeService;
import com.apple.fruit.service.UserService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private EmailCodeService emailCodeService;

    @Value("${jwt.token-name}")
    private String tokenName;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Validated @RequestBody UserLoginDTO dto) {
        Map<String, Object> data = userService.login(dto.getUsername(), dto.getPassword());
        return Result.success(data);
    }

    @PostMapping("/register")
    public Result<Void> register(@Validated @RequestBody UserRegisterDTO dto) {
        userService.register(dto.getUsername(), dto.getPassword(), dto.getNickname(), dto.getPhone(), dto.getEmail(), dto.getGender());
        return Result.success();
    }

    @PostMapping("/forgotPassword")
    public Result<Void> forgotPassword(@Validated @RequestBody ForgotPasswordDTO dto) {
        userService.forgotPassword(dto.getUsername(), dto.getNewPassword(), dto.getEmail(), dto.getCode());
        return Result.success();
    }

    @PostMapping("/sendCode")
    public Result<Void> sendCode(@Validated @RequestBody SendCodeDTO dto) {
        emailCodeService.sendCode(dto.getEmail());
        return Result.success();
    }

    @PostMapping("/verifyCode")
    public Result<Void> verifyCode(@Validated @RequestBody VerifyCodeDTO dto) {
        boolean valid = emailCodeService.checkCode(dto.getEmail(), dto.getCode());
        if (!valid) {
            return Result.fail("验证码错误或已过期");
        }
        return Result.success();
    }

    @PostMapping("/userInfo")
    public Result<Map<String, Object>> getUserInfo(HttpServletRequest request) {
        String accessToken = request.getHeader(tokenName);
        if (accessToken == null || accessToken.isEmpty()) {
            accessToken = request.getParameter(tokenName);
        }
        if (accessToken == null || accessToken.isEmpty()) {
            return Result.fail(402, "accessToken不能为空");
        }
        Map<String, Object> data = userService.getUserInfo(accessToken);
        return Result.success(data);
    }

    @PostMapping("/changePassword")
    public Result<Void> changePassword(@Validated @RequestBody ChangePasswordDTO dto, HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            return Result.fail(402, "请先登录");
        }
        Long uid = null;
        if (userId instanceof Integer) {
            uid = ((Integer) userId).longValue();
        } else if (userId instanceof Long) {
            uid = (Long) userId;
        }
        userService.changePassword(uid, dto.getOldPassword(), dto.getNewPassword());
        return Result.success();
    }

    @PostMapping("/updateProfile")
    public Result<Void> updateProfile(@RequestBody User user, HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            return Result.fail(402, "请先登录");
        }
        Long uid = null;
        if (userId instanceof Integer) {
            uid = ((Integer) userId).longValue();
        } else if (userId instanceof Long) {
            uid = (Long) userId;
        }
        user.setId(uid);
        user.setPassword(null);
        user.setUsername(null);
        user.setStatus(null);
        userService.updateProfile(user);
        return Result.success();
    }

    @PostMapping("/list")
    public Result<IPage<User>> getList(@RequestBody UserQueryDTO queryDTO) {
        IPage<User> page = userService.getList(queryDTO);
        return Result.success(page);
    }

    @PostMapping("/update")
    public Result<Void> updateUser(@RequestBody User user) {
        userService.updateUser(user);
        return Result.success();
    }

    @PostMapping("/delete")
    public Result<Void> deleteUser(@RequestBody Map<String, Object> body) {
        Object idObj = body.get("id");
        if (idObj == null) {
            return Result.fail("id不能为空");
        }
        userService.deleteUser(Long.valueOf(idObj.toString()));
        return Result.success();
    }

    @PostMapping("/updateStatus")
    public Result<Void> updateStatus(@RequestBody Map<String, Object> body) {
        Object idObj = body.get("id");
        Object statusObj = body.get("status");
        if (idObj == null || statusObj == null) {
            return Result.fail("id和status不能为空");
        }
        Long id = Long.valueOf(idObj.toString());
        Integer status = Integer.valueOf(statusObj.toString());
        userService.updateStatus(id, status);
        return Result.success();
    }
}
