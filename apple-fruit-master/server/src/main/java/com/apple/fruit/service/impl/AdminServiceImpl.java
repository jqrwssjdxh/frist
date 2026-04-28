package com.apple.fruit.service.impl;

import com.apple.fruit.dto.AdminQueryDTO;
import com.apple.fruit.entity.Admin;
import com.apple.fruit.mapper.AdminMapper;
import com.apple.fruit.service.AdminService;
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
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Map<String, Object> login(String username, String password) {
        Admin admin = this.getOne(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, username));
        if (admin == null) {
            throw new RuntimeException("帐户或密码不正确。");
        }
        if (admin.getStatus() != null && admin.getStatus() == 0) {
            throw new RuntimeException("该账号已被禁用，请联系超级管理员");
        }
        if (!passwordEncoder.matches(password, admin.getPassword())) {
            throw new RuntimeException("帐户或密码不正确。");
        }
        String token = jwtUtil.generateToken(admin.getId(), admin.getUsername(), "admin");
        Map<String, Object> data = new HashMap<>();
        data.put("accessToken", token);
        return data;
    }

    @Override
    public Map<String, Object> getUserInfo(String accessToken) {
        String username = jwtUtil.getUsernameFromToken(accessToken);
        Admin admin = this.getOne(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, username));
        if (admin == null) {
            throw new RuntimeException("用户不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("permissions", Arrays.asList(admin.getPermissions().split(",")));
        data.put("username", admin.getUsername());
        data.put("avatar", admin.getAvatar());
        return data;
    }

    @Override
    public IPage<Admin> getList(AdminQueryDTO queryDTO) {
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(queryDTO.getUsername())) {
            wrapper.like(Admin::getUsername, queryDTO.getUsername());
        }
        if (StringUtils.hasText(queryDTO.getPermissions())) {
            wrapper.like(Admin::getPermissions, queryDTO.getPermissions());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Admin::getStatus, queryDTO.getStatus());
        }
        wrapper.orderByDesc(Admin::getCreateTime);
        return this.page(new Page<>(queryDTO.getPageNo(), queryDTO.getPageSize()), wrapper);
    }

    @Override
    public boolean addAdmin(Admin admin) {
        long count = this.count(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, admin.getUsername()));
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        return this.save(admin);
    }

    @Override
    public boolean updateAdmin(Admin admin) {
        Admin existing = this.getById(admin.getId());
        if (existing == null) {
            throw new RuntimeException("管理员不存在");
        }
        if (StringUtils.hasText(admin.getPassword())) {
            admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        } else {
            admin.setPassword(existing.getPassword());
        }
        return this.updateById(admin);
    }

    @Override
    public boolean deleteAdmin(Long id) {
        return this.removeById(id);
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        Admin admin = this.getById(id);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }
        admin.setStatus(status);
        return this.updateById(admin);
    }
}
