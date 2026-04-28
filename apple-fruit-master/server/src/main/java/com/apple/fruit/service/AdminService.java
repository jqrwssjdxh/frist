package com.apple.fruit.service;

import com.apple.fruit.dto.AdminQueryDTO;
import com.apple.fruit.entity.Admin;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

public interface AdminService extends IService<Admin> {

    Map<String, Object> login(String username, String password);

    Map<String, Object> getUserInfo(String accessToken);

    IPage<Admin> getList(AdminQueryDTO queryDTO);

    boolean addAdmin(Admin admin);

    boolean updateAdmin(Admin admin);

    boolean deleteAdmin(Long id);

    boolean updateStatus(Long id, Integer status);
}
