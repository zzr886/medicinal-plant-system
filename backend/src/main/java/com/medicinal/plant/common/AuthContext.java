package com.medicinal.plant.common;

import com.medicinal.plant.entity.User;

public class AuthContext {

    private static final ThreadLocal<User> userHolder = new ThreadLocal<>();

    public static void setUser(User user) {
        userHolder.set(user);
    }

    public static User getUser() {
        return userHolder.get();
    }

    public static Long getUserId() {
        User user = userHolder.get();
        return user != null ? user.getId() : null;
    }

    public static String getUsername() {
        User user = userHolder.get();
        return user != null ? user.getUsername() : null;
    }

    public static String getRole() {
        User user = userHolder.get();
        return user != null ? user.getRole() : null;
    }

    public static boolean isAdmin() {
        return "admin".equals(getRole());
    }

    public static void clear() {
        userHolder.remove();
    }
}
