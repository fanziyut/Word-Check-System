package com.wordgame.view;

import com.wordgame.model.Question;

import java.util.List;

/** 新背诵闯关：从词库随机抽题，记录成绩 */
public class StudyFrame extends QuizFrame {
    private final int level;
    private final int count;

    public StudyFrame(int uid, int level, int count) {
        super(uid, "单词闯关 · Level " + levelName(level), true);
        this.level = level;
        this.count = count;
        startQuiz();
    }

    @Override
    protected List<Question> loadQuestions() {
        return ctrl.buildStudyQuestions(count, level);
    }

    @Override
    protected void reopen() {
        new StudyFrame(uid, level, count).setVisible(true);
    }

    private static String levelName(int level) {
        switch (level) {
            case 1: return "四级基础";
            case 2: return "高频进阶";
            default: return "混合";
        }
    }
}
