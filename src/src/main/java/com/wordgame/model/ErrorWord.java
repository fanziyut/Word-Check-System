package com.wordgame.model;

import java.util.Date;

/** 错题实体：对应 error_word 表，关联 User 与 Word */
public class ErrorWord {
    private Integer eid;
    private Integer uid;
    private Word word;          // 通过 wid 关联查询出来的单词
    private Integer errCount;   // 累计答错次数
    private Integer stage;      // 复习阶段（遗忘曲线用）
    private Date lastStudy;
    private Date nextStudy;

    public ErrorWord() {}

    public Integer getEid() { return eid; }
    public void setEid(Integer eid) { this.eid = eid; }
    public Integer getUid() { return uid; }
    public void setUid(Integer uid) { this.uid = uid; }
    public Word getWord() { return word; }
    public void setWord(Word word) { this.word = word; }
    public Integer getErrCount() { return errCount; }
    public void setErrCount(Integer errCount) { this.errCount = errCount; }
    public Integer getStage() { return stage; }
    public void setStage(Integer stage) { this.stage = stage; }
    public Date getLastStudy() { return lastStudy; }
    public void setLastStudy(Date lastStudy) { this.lastStudy = lastStudy; }
    public Date getNextStudy() { return nextStudy; }
    public void setNextStudy(Date nextStudy) { this.nextStudy = nextStudy; }
}
