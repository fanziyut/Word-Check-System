package com.wordgame.model;

/** 单词实体：对应 word 表 */
public class Word {
    private Integer wid;
    private String english;
    private String chinese;
    private Integer level;

    public Word() {}

    public Word(Integer wid, String english, String chinese, Integer level) {
        this.wid = wid;
        this.english = english;
        this.chinese = chinese;
        this.level = level;
    }

    public Integer getWid() { return wid; }
    public void setWid(Integer wid) { this.wid = wid; }
    public String getEnglish() { return english; }
    public void setEnglish(String english) { this.english = english; }
    public String getChinese() { return chinese; }
    public void setChinese(String chinese) { this.chinese = chinese; }
    public Integer getLevel() { return level; }
    public void setLevel(Integer level) { this.level = level; }

    @Override
    public String toString() {
        return english + " / " + chinese;
    }
}
