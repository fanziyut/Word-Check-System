package com.wordgame.model;

import java.util.Date;

/** 用户实体：对应 user 表 */
public class User {
    private Integer uid;
    private String username;
    private String pwd;
    private Date regTime;

    public User() {}

    public User(String username, String pwd) {
        this.username = username;
        this.pwd = pwd;
    }

    public User(Integer uid, String username, String pwd, Date regTime) {
        this.uid = uid;
        this.username = username;
        this.pwd = pwd;
        this.regTime = regTime;
    }

    public Integer getUid() { return uid; }
    public void setUid(Integer uid) { this.uid = uid; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPwd() { return pwd; }
    public void setPwd(String pwd) { this.pwd = pwd; }
    public Date getRegTime() { return regTime; }
    public void setRegTime(Date regTime) { this.regTime = regTime; }

    @Override
    public String toString() {
        return "User{uid=" + uid + ", username='" + username + "'}";
    }
}
