package com.apple.fruit.service.impl;

import com.apple.fruit.dto.UserQueryDTO;
import com.apple.fruit.entity.User;
import com.apple.fruit.mapper.UserMapper;
import com.apple.fruit.service.UserService;
import com.apple.fruit.util.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private com.apple.fruit.service.EmailCodeService emailCodeService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Map<String, Object> login(String username, String password) {
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (user == null) {
            throw new RuntimeException("帐户或密码不正确");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("该账号已被禁用，请联系管理员");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("帐户或密码不正确");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), "user");
        Map<String, Object> data = new HashMap<>();
        data.put("accessToken", token);
        return data;
    }

    @Override
    public Map<String, Object> getUserInfo(String accessToken) {
        String username = jwtUtil.getUsernameFromToken(accessToken);
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("avatar", user.getAvatar());
        data.put("phone", user.getPhone());
        data.put("email", user.getEmail());
        data.put("gender", user.getGender());
        data.put("permissions", Arrays.asList("user"));
        return data;
    }

    @Override
    public boolean register(String username, String password, String nickname, String phone, String email, Integer gender) {
        long count = this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(StringUtils.hasText(nickname) ? nickname : username);
        user.setPhone(phone);
        user.setEmail(email);
        user.setGender(gender != null ? gender : 0);
        user.setStatus(1);
        return this.save(user);
    }

    @Override
    public boolean forgotPassword(String username, String newPassword, String email, String code) {
        if (!emailCodeService.verifyCode(email, code)) {
            throw new RuntimeException("验证码错误或已过期");
        }
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getEmail, email));
        if (user == null) {
            throw new RuntimeException("用户名或邮箱不匹配");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        return this.updateById(user);
    }

    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("旧密码不正确");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        return this.updateById(user);
    }

    @Override
    public boolean updateProfile(User user) {
        User existing = this.getById(user.getId());
        if (existing == null) {
            throw new RuntimeException("用户不存在");
        }
        existing.setNickname(user.getNickname());
        existing.setAvatar(user.getAvatar());
        existing.setPhone(user.getPhone());
        existing.setEmail(user.getEmail());
        existing.setGender(user.getGender());
        return this.updateById(existing);
    }

    @Override
    public IPage<User> getList(UserQueryDTO queryDTO) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(queryDTO.getUsername())) {
            wrapper.like(User::getUsername, queryDTO.getUsername());
        }
        if (StringUtils.hasText(queryDTO.getNickname())) {
            wrapper.like(User::getNickname, queryDTO.getNickname());
        }
        if (StringUtils.hasText(queryDTO.getPhone())) {
            wrapper.like(User::getPhone, queryDTO.getPhone());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(User::getStatus, queryDTO.getStatus());
        }
        wrapper.orderByDesc(User::getCreateTime);
        return this.page(new Page<>(queryDTO.getPageNo(), queryDTO.getPageSize()), wrapper);
    }

    @Override
    public boolean updateUser(User user) {
        User existing = this.getById(user.getId());
        if (existing == null) {
            throw new RuntimeException("用户不存在");
        }
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(existing.getPassword());
        }
        return this.updateById(user);
    }

    @Override
    public boolean deleteUser(Long id) {
        return this.removeById(id);
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        User user = this.getById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(status);
        return this.updateById(user);
    }
}
