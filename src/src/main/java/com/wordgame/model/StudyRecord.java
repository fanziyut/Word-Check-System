package com.wordgame.model;

import java.util.Date;

/** 背诵记录实体：对应 study_record 表 */
public class StudyRecord {
    private Integer rid;
    private Integer uid;
    private Date studyDate;
    private Integer totalNum;
    private Integer rightNum;
    private Integer maxCombo;
    private Integer score;

    public StudyRecord() {}

    public StudyRecord(Integer uid, Date studyDate, Integer totalNum,
                       Integer rightNum, Integer maxCombo, Integer score) {
        this.uid = uid;
        this.studyDate = studyDate;
        this.totalNum = totalNum;
        this.rightNum = rightNum;
        this.maxCombo = maxCombo;
        this.score = score;
    }

    public Integer getRid() { return rid; }
    public void setRid(Integer rid) { this.rid = rid; }
    public Integer getUid() { return uid; }
    public void setUid(Integer uid) { this.uid = uid; }
    public Date getStudyDate() { return studyDate; }
    public void setStudyDate(Date studyDate) { this.studyDate = studyDate; }
    public Integer getTotalNum() { return totalNum; }
    public void setTotalNum(Integer totalNum) { this.totalNum = totalNum; }
    public Integer getRightNum() { return rightNum; }
    public void setRightNum(Integer rightNum) { this.rightNum = rightNum; }
    public Integer getMaxCombo() { return maxCombo; }
    public void setMaxCombo(Integer maxCombo) { this.maxCombo = maxCombo; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
}
