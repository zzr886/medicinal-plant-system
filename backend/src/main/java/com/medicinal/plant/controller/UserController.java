package com.medicinal.plant.controller;

import com.medicinal.plant.common.Result;
import com.medicinal.plant.dto.ChangePasswordRequest;
import com.medicinal.plant.dto.LoginResponse;
import com.medicinal.plant.entity.User;
import com.medicinal.plant.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody User user) {
        try {
            LoginResponse response = userService.login(user.getUsername(), user.getPassword());
            return Result.success("登录成功", response);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        try {
            User newUser = userService.register(user);
            return Result.success("注册成功", newUser);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/info/{id}")
    public Result<User> getUserInfo(@PathVariable Long id) {
        User user = userService.getUserInfo(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    @GetMapping("/current")
    public Result<User> getCurrentUser() {
        com.medicinal.plant.entity.User currentUser = com.medicinal.plant.common.AuthContext.getUser();
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        User user = userService.getUserInfo(currentUser.getId());
        return Result.success(user);
    }

    @PostMapping("/changePassword")
    public Result<Void> changePassword(@RequestBody ChangePasswordRequest request) {
        try {
            userService.changePassword(request.getUserId(), request.getOldPassword(), request.getNewPassword());
            return Result.success("密码修改成功", null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Void> updateUserInfo(@PathVariable Long id, @RequestBody User user) {
        try {
            userService.updateUserInfo(id, user);
            return Result.success("个人信息修改成功", null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
