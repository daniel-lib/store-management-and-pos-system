package com.example.pos.util;

import com.example.pos.entity.User;
import org.springframework.stereotype.Component;

@Component
public class SecurityContext {
    private static final ThreadLocal<User> currentUser = new ThreadLocal<>();

    public static void setCurrentUser(User user) {
        currentUser.set(user);
    }

    public static User getCurrentUser() {
        return currentUser.get();
    }

    public static boolean hasPrivilege(String privilegeName) {
        User user = getCurrentUser();
        if (user == null) {
            return false;
        }
        return user.getRole().getPrivileges().stream()
            .anyMatch(p -> p.getPrivilegeName().equals(privilegeName));
    }

    public static void clear() {
        currentUser.remove();
    }

    public static boolean isUserLoggedIn() {
        return getCurrentUser() != null;
    }
}
