package com.wordgame.view;

import com.wordgame.controller.StudyController;
import com.wordgame.model.Question;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * 选择题通用框架（模板方法模式）：
 * 闯关模式 StudyFrame 和错题复习 ReviewFrame 共用答题流程，
 * 子类只需实现 loadQuestions() 和 reopen()。
 */
public abstract class QuizFrame extends JFrame {
    protected final StudyController ctrl = new StudyController();
    protected final int uid;
    private final boolean recordScore;

    protected List<Question> questions;
    private int idx = 0;
    private int right = 0;
    private int combo = 0;
    private int maxCombo = 0;

    private JLabel progressLabel;
    private JLabel comboLabel;
    private JLabel promptLabel;
    private JLabel tipLabel;
    private JLabel feedbackLabel;
    private JButton[] optionBtns;
    private String[] optionTexts;
    private JButton nextBtn;

    private static final Color BTN_DEFAULT = new Color(245, 247, 250);
    private static final Color BTN_RIGHT   = new Color(198, 239, 206);
    private static final Color BTN_WRONG   = new Color(255, 199, 206);

    protected QuizFrame(int uid, String title, boolean recordScore) {
        super(title);
        this.uid = uid;
        this.recordScore = recordScore;
    }

    /** 子类提供题目列表 */
    protected abstract List<Question> loadQuestions();

    /** 结束时“再来一关”由子类决定如何重建窗口 */
    protected abstract void reopen();

    /** 子类构造完自己的字段后调用 */
    protected void startQuiz() {
        questions = loadQuestions();
        if (questions == null || questions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "当前没有可练习的题目，请先完成一轮背诵或检查词库。",
                    "提示", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            return;
        }
        initUI();
        showQuestion();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initUI() {
        // 顶部：进度 + 连击
        JPanel top = new JPanel(new BorderLayout());
        progressLabel = new JLabel();
        progressLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        comboLabel = new JLabel();
        comboLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        top.add(progressLabel, BorderLayout.WEST);
        top.add(comboLabel, BorderLayout.EAST);

        // 题干：英文单词（或中文释义）
        promptLabel = new JLabel("", SwingConstants.CENTER);
        promptLabel.setFont(new Font("SansSerif", Font.BOLD, 48));
        promptLabel.setForeground(new Color(30, 60, 110));
        tipLabel = new JLabel("", SwingConstants.CENTER);
        tipLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tipLabel.setForeground(Color.GRAY);
        JPanel promptPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        promptPanel.add(promptLabel);
        promptPanel.add(tipLabel);

        // 四个选项
        JPanel optionPanel = new JPanel(new GridLayout(2, 2, 12, 12));
        optionBtns = new JButton[4];
        optionTexts = new String[4];
        for (int i = 0; i < 4; i++) {
            optionBtns[i] = new JButton();
            optionBtns[i].setFont(new Font("SansSerif", Font.PLAIN, 16));
            optionBtns[i].setBackground(BTN_DEFAULT);
            optionBtns[i].setOpaque(true);
            optionBtns[i].setFocusPainted(false);
            final int choice = i;
            optionBtns[i].addActionListener(e -> checkAnswer(choice));
            optionPanel.add(optionBtns[i]);
        }

        // 中部：题干 + 选项
        JPanel middle = new JPanel(new BorderLayout(0, 16));
        middle.add(promptPanel, BorderLayout.CENTER);
        middle.add(optionPanel, BorderLayout.SOUTH);

        // 底部：反馈 + 下一题
        feedbackLabel = new JLabel(" ", SwingConstants.CENTER);
        feedbackLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        nextBtn = new JButton("下一题  →");
        nextBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        nextBtn.setEnabled(false);
        nextBtn.addActionListener(e -> nextQuestion());
        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.add(feedbackLabel, BorderLayout.NORTH);
        bottom.add(nextBtn, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        root.add(top, BorderLayout.NORTH);
        root.add(middle, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(720, 520);
    }

    private void showQuestion() {
        Question q = questions.get(idx);
        progressLabel.setText(String.format("第 %d / %d 题", idx + 1, questions.size()));
        comboLabel.setText(String.format("连击 %d   |   答对 %d", combo, right));
        promptLabel.setText(q.getPrompt());
        tipLabel.setText(q.isReviewMode() ? "请选择对应的英文单词" : "请选择正确的中文释义");
        feedbackLabel.setText(" ");
        nextBtn.setEnabled(false);
        for (int i = 0; i < 4; i++) {
            optionTexts[i] = (i + 1) + ".  " + q.getOptions().get(i);
            optionBtns[i].setText(optionTexts[i]);
            optionBtns[i].setBackground(BTN_DEFAULT);
            optionBtns[i].setEnabled(true);
        }
    }

    private void checkAnswer(int chosen) {
        Question q = questions.get(idx);
        boolean ok = chosen == q.getCorrectIndex();
        if (ok) {
            right++;
            combo++;
            maxCombo = Math.max(maxCombo, combo);
            ctrl.onRight(uid, q.getWord());
        } else {
            combo = 0;
            ctrl.onWrong(uid, q.getWord());
        }
        for (int i = 0; i < 4; i++) {
            optionBtns[i].setEnabled(false);
            if (i == q.getCorrectIndex()) {
                optionBtns[i].setBackground(BTN_RIGHT);
                optionBtns[i].setText("✓  " + optionTexts[i]);
            } else if (i == chosen) {
                optionBtns[i].setBackground(BTN_WRONG);
                optionBtns[i].setText("✗  " + optionTexts[i]);
            }
        }
        feedbackLabel.setText(ok ? "回答正确！继续保持～" : "答错了，已加入错题本，稍后会安排复习。");
        comboLabel.setText(String.format("连击 %d   |   答对 %d", combo, right));
        nextBtn.setEnabled(true);
    }

    private void nextQuestion() {
        idx++;
        if (idx >= questions.size()) {
            finish();
        } else {
            showQuestion();
        }
    }

    private void finish() {
        int total = questions.size();
        int score = ctrl.calcScore(total, right, maxCombo);
        if (recordScore) {
            ctrl.finish(uid, total, right, maxCombo);
        }
        String msg = String.format("总题数：%d\n答对：%d\n最高连击：%d\n得分：%d\n\n错题已按遗忘曲线安排下次复习。",
                total, right, maxCombo, score);
        int answer = JOptionPane.showConfirmDialog(this, msg + "\n\n再来一轮？",
                recordScore ? "闯关结束 · 成绩单" : "错题复习完成",
                JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        dispose();
        if (answer == JOptionPane.YES_OPTION) {
            reopen();
        }
    }
}
