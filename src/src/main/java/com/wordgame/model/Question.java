package com.wordgame.model;

import java.util.List;

/**
 * 一道选择题（界面与业务之间传递的对象）。
 * 背诵模式：题干 = 英文，选项 = 中文释义；
 * 复习模式：题干 = 中文，选项 = 英文单词。
 */
public class Question {
    private Word word;
    private String prompt;        // 题干
    private List<String> options; // 4 个选项
    private int correctIndex;     // 正确选项下标（0~3）
    private boolean reviewMode;   // true = 错题复习模式

    public Question() {}

    public Word getWord() { return word; }
    public void setWord(Word word) { this.word = word; }
    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }
    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }
    public int getCorrectIndex() { return correctIndex; }
    public void setCorrectIndex(int correctIndex) { this.correctIndex = correctIndex; }
    public boolean isReviewMode() { return reviewMode; }
    public void setReviewMode(boolean reviewMode) { this.reviewMode = reviewMode; }
}
