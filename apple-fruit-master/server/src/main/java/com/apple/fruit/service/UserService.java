package com.apple.fruit.service;

import com.apple.fruit.dto.UserQueryDTO;
import com.apple.fruit.entity.User;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

public interface UserService extends IService<User> {

    Map<String, Object> login(String username, String password);

    Map<String, Object> getUserInfo(String accessToken);

    boolean register(String username, String password, String nickname, String phone, String email, Integer gender);

    boolean forgotPassword(String username, String newPassword, String email, String code);

    boolean changePassword(Long userId, String oldPassword, String newPassword);

    boolean updateProfile(User user);

    IPage<User> getList(UserQueryDTO queryDTO);

    boolean updateUser(User user);

    boolean deleteUser(Long id);

    boolean updateStatus(Long id, Integer status);
}
