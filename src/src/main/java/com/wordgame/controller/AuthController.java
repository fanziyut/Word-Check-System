package com.wordgame.controller;

import com.wordgame.dao.UserDao;
import com.wordgame.model.User;

/** 登录注册业务 */
public class AuthController {
    private final UserDao userDao = new UserDao();

    public boolean exists(String username) {
        return userDao.existsByUsername(username);
    }

    /** 注册：用户名非空、不重复时写入数据库 */
    public boolean register(String username, String pwd) {
        if (username == null || username.trim().isEmpty()
                || pwd == null || pwd.trim().isEmpty()) {
            return false;
        }
        username = username.trim();
        if (exists(username)) {
            return false;
        }
        return userDao.register(new User(username, pwd.trim()));
    }

    /** 登录成功返回 User，失败返回 null */
    public User login(String username, String pwd) {
        if (username == null || pwd == null) {
            return null;
        }
        return userDao.login(username.trim(), pwd.trim());
    }
}
