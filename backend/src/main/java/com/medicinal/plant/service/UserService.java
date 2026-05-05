package com.medicinal.plant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.medicinal.plant.dto.LoginResponse;
import com.medicinal.plant.entity.User;

public interface UserService extends IService<User> {
    LoginResponse login(String username, String password);
    User register(User user);
    User getUserInfo(Long userId);
    void changePassword(Long userId, String oldPassword, String newPassword);
    void updateUserInfo(Long userId, User user);
}
