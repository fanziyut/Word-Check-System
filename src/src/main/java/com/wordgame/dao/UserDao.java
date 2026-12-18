package com.wordgame.dao;

import com.wordgame.model.User;
import com.wordgame.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;

/** 用户表数据访问：注册、登录、查重 */
public class UserDao {

    /** 注册，返回是否成功 */
    public boolean register(User user) {
        String sql = "INSERT INTO `user`(username, pwd) VALUES(?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPwd());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("注册失败：" + e.getMessage(), e);
        }
    }

    /** 按用户名查询（登录、查重复用） */
    public User findByUsername(String username) {
        String sql = "SELECT uid, username, pwd, reg_time FROM `user` WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询用户失败：" + e.getMessage(), e);
        }
        return null;
    }

    public boolean existsByUsername(String username) {
        return findByUsername(username) != null;
    }

    /** 登录校验，成功返回 User，失败返回 null */
    public User login(String username, String pwd) {
        User u = findByUsername(username);
        if (u != null && u.getPwd().equals(pwd)) {
            return u;
        }
        return null;
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUid(rs.getInt("uid"));
        u.setUsername(rs.getString("username"));
        u.setPwd(rs.getString("pwd"));
        Timestamp ts = rs.getTimestamp("reg_time");
        u.setRegTime(ts == null ? null : new Date(ts.getTime()));
        return u;
    }
}
