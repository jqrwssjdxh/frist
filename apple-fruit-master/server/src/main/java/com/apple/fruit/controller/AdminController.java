package com.apple.fruit.controller;

import com.apple.fruit.common.Result;
import com.apple.fruit.dto.AdminLoginDTO;
import com.apple.fruit.dto.AdminQueryDTO;
import com.apple.fruit.entity.Admin;
import com.apple.fruit.service.AdminService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Value("${jwt.token-name}")
    private String tokenName;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Validated @RequestBody AdminLoginDTO dto) {
        Map<String, Object> data = adminService.login(dto.getUsername(), dto.getPassword());
        return Result.success(data);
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
        Map<String, Object> data = adminService.getUserInfo(accessToken);
        return Result.success(data);
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    @PostMapping("/admin/list")
    public Result<IPage<Admin>> getList(@RequestBody AdminQueryDTO queryDTO) {
        IPage<Admin> page = adminService.getList(queryDTO);
        return Result.success(page);
    }

    @PostMapping("/admin/add")
    public Result<Void> addAdmin(@RequestBody Admin admin) {
        adminService.addAdmin(admin);
        return Result.success();
    }

    @PostMapping("/admin/update")
    public Result<Void> updateAdmin(@RequestBody Admin admin) {
        adminService.updateAdmin(admin);
        return Result.success();
    }

    @PostMapping("/admin/delete")
    public Result<Void> deleteAdmin(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Object idObj = body.get("id");
        if (idObj == null) {
            return Result.fail("id不能为空");
        }
        Long id = Long.valueOf(idObj.toString());
        Object currentUserId = request.getAttribute("userId");
        Long curId = null;
        if (currentUserId instanceof Integer) {
            curId = ((Integer) currentUserId).longValue();
        } else if (currentUserId instanceof Long) {
            curId = (Long) currentUserId;
        }
        if (curId != null && curId.equals(id)) {
            return Result.fail("不能删除自己");
        }
        adminService.deleteAdmin(id);
        return Result.success();
    }

    @PostMapping("/admin/updateStatus")
    public Result<Void> updateStatus(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Object idObj = body.get("id");
        Object statusObj = body.get("status");
        if (idObj == null || statusObj == null) {
            return Result.fail("id和status不能为空");
        }
        Long id = Long.valueOf(idObj.toString());
        Integer status = Integer.valueOf(statusObj.toString());
        Object currentUserId = request.getAttribute("userId");
        Long curId = null;
        if (currentUserId instanceof Integer) {
            curId = ((Integer) currentUserId).longValue();
        } else if (currentUserId instanceof Long) {
            curId = (Long) currentUserId;
        }
        if (curId != null && curId.equals(id) && status == 0) {
            return Result.fail("不能禁用自己");
        }
        adminService.updateStatus(id, status);
        return Result.success();
    }
}
