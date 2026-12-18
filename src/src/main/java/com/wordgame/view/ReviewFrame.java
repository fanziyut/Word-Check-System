package com.wordgame.view;

import com.wordgame.model.Question;

import java.util.List;

/** 错题复习：自动挑出到期错题，按错误次数降序，不重复计入成绩 */
public class ReviewFrame extends QuizFrame {

    public ReviewFrame(int uid) {
        super(uid, "错题复习 · 科学间隔记忆", false);
        startQuiz();
    }

    @Override
    protected List<Question> loadQuestions() {
        return ctrl.buildReviewQuestions(uid, 30);
    }

    @Override
    protected void reopen() {
        new ReviewFrame(uid).setVisible(true);
    }
}
