package com.wordgame.model;

import java.util.Date;

/** 排行榜条目：用户名 + 单次最高分 */
public class RankItem {
    private String username;
    private Integer score;
    private Integer rightNum;
    private Integer totalNum;
    private Date studyDate;

    public RankItem() {}

    public RankItem(String username, Integer score, Integer rightNum,
                    Integer totalNum, Date studyDate) {
        this.username = username;
        this.score = score;
        this.rightNum = rightNum;
        this.totalNum = totalNum;
        this.studyDate = studyDate;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public Integer getRightNum() { return rightNum; }
    public void setRightNum(Integer rightNum) { this.rightNum = rightNum; }
    public Integer getTotalNum() { return totalNum; }
    public void setTotalNum(Integer totalNum) { this.totalNum = totalNum; }
    public Date getStudyDate() { return studyDate; }
    public void setStudyDate(Date studyDate) { this.studyDate = studyDate; }
}
