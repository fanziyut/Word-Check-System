package com.wordgame.common;

import com.wordgame.model.User;

/** 全局会话：保存当前登录用户，各界面共享 */
public final class Session {
    private static User currentUser;

    private Session() {}

    public static User getCurrentUser() { return currentUser; }

    public static void setCurrentUser(User user) { currentUser = user; }

    public static Integer getUid() {
        return currentUser == null ? null : currentUser.getUid();
    }

    public static boolean isLogin() { return currentUser != null; }

    public static void logout() { currentUser = null; }
}
