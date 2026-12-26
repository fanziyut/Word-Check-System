package com.word.view;

import com.word.controller.StudyController;
import com.word.model.Question;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * 选择题通用框架（模板方法模式）：
 * 闯关模式 StudyFrame 和错题复习 ReviewFrame 共用答题流程，
 * 子类只需实现 loadQuestions() 和 reopen()。
 */
public abstract class QuizFrame extends JFrame {
    protected final StudyController ctrl = new StudyController();
    protected final int uid;
    private final String title;
    private final boolean recordScore;

    protected List<Question> questions;
    private int idx = 0;
    private int right = 0;
    private int combo = 0;
    private int maxCombo = 0;

    private JLabel progressLabel;
    private JLabel comboLabel;
    private UITheme.ProgressBar progressBar;
    private JLabel promptLabel;
    private JLabel tipLabel;
    private JLabel feedbackLabel;
    private RoundButton[] optionBtns;
    private String[] optionTexts;
    private RoundButton nextBtn;

    private static final Color OPT_DEFAULT = Color.WHITE;
    private static final Color OPT_RIGHT   = UITheme.SUCCESS_SOFT;
    private static final Color OPT_WRONG   = UITheme.DANGER_SOFT;
    private static final Color OPT_DIM     = new Color(0xF2, 0xF4, 0xF8);

    protected QuizFrame(int uid, String title, boolean recordScore) {
        super(title);
        this.uid = uid;
        this.title = title;
        this.recordScore = recordScore;
    }

    /** 子类提供题目列表 */
    protected abstract List<Question> loadQuestions();

    /** 结束时“再来一关”由子类决定如何重建窗口 */
    protected abstract void reopen();

    /** 子类构造完自己的字段后调用 */
    protected void startQuiz() {
        UITheme.init();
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
        JPanel root = UITheme.backgroundPanel(new BorderLayout());

        boolean review = title.contains("错题复习");
        Color from = review ? new Color(0xD9, 0x7A, 0x18) : new Color(0x37, 0x52, 0xCF);
        Color to = review ? UITheme.ORANGE_TOP : UITheme.PRIMARY_TOP;

        // 顶部渐变标题栏
        UITheme.HeaderPanel head = UITheme.header(from, to);
        head.setPreferredSize(new Dimension(0, 72));
        head.setLayout(new BorderLayout());
        head.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 28));

        JLabel headTitle = new JLabel(title);
        headTitle.setFont(UITheme.font(Font.BOLD, 18));
        headTitle.setForeground(Color.WHITE);
        comboLabel = new JLabel();
        comboLabel.setFont(UITheme.font(Font.BOLD, 14));
        comboLabel.setForeground(new Color(255, 255, 255, 235));
        comboLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        head.add(headTitle, BorderLayout.WEST);
        head.add(comboLabel, BorderLayout.EAST);

        // 进度条
        JPanel progressStrip = new JPanel(new BorderLayout(14, 0));
        progressStrip.setOpaque(false);
        progressStrip.setBorder(BorderFactory.createEmptyBorder(14, 28, 2, 28));
        progressLabel = new JLabel();
        progressLabel.setFont(UITheme.font(Font.BOLD, 13));
        progressLabel.setForeground(UITheme.TEXT);
        progressBar = new UITheme.ProgressBar(review ? UITheme.ORANGE : UITheme.PRIMARY, questions.size());
        progressBar.setPreferredSize(new Dimension(0, 9));
        progressStrip.add(progressLabel, BorderLayout.WEST);
        progressStrip.add(progressBar, BorderLayout.CENTER);

        // 题干卡片
        UITheme.CardPanel promptCard = UITheme.card(22, 24);
        promptCard.setLayout(new BoxLayout(promptCard, BoxLayout.Y_AXIS));
        tipLabel = new JLabel("", SwingConstants.CENTER);
        tipLabel.setFont(UITheme.font(Font.PLAIN, 12));
        tipLabel.setForeground(UITheme.MUTED);
        tipLabel.setAlignmentX(CENTER_ALIGNMENT);
        promptLabel = new JLabel("", SwingConstants.CENTER);
        promptLabel.setFont(UITheme.font(Font.BOLD, 44));
        promptLabel.setForeground(review ? new Color(0xC2, 0x6A, 0x12) : UITheme.PRIMARY_DARK);
        promptLabel.setAlignmentX(CENTER_ALIGNMENT);
        promptCard.add(tipLabel);
        promptCard.add(Box.createVerticalStrut(8));
        promptCard.add(promptLabel);

        // 四个选项
        JPanel optionPanel = new JPanel(new GridLayout(2, 2, 12, 12));
        optionPanel.setOpaque(false);
        optionPanel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        optionBtns = new RoundButton[4];
        optionTexts = new String[4];
        for (int i = 0; i < 4; i++) {
            optionBtns[i] = UITheme.optionButton("");
            optionBtns[i].setFont(UITheme.font(Font.PLAIN, 15));
            optionBtns[i].setHorizontalAlignment(SwingConstants.LEFT);
            optionBtns[i].setFocusable(false);
            final int choice = i;
            optionBtns[i].addActionListener(e -> checkAnswer(choice));
            optionPanel.add(optionBtns[i]);
        }

        JPanel middle = new JPanel();
        middle.setOpaque(false);
        middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
        middle.setBorder(BorderFactory.createEmptyBorder(16, 28, 6, 28));
        middle.add(promptCard);
        middle.add(optionPanel);

        // 底部反馈 + 下一题
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(BorderFactory.createEmptyBorder(6, 28, 20, 28));

        feedbackLabel = new JLabel(" ", SwingConstants.CENTER);
        feedbackLabel.setFont(UITheme.font(Font.BOLD, 14));
        feedbackLabel.setPreferredSize(new Dimension(0, 26));
        feedbackLabel.setAlignmentX(CENTER_ALIGNMENT);

        nextBtn = UITheme.primaryButton("下一题  →  Enter");
        nextBtn.setFont(UITheme.font(Font.BOLD, 15));
        nextBtn.setAlignmentX(CENTER_ALIGNMENT);
        nextBtn.setMaximumSize(new Dimension(240, 44));
        nextBtn.setFocusable(false);
        nextBtn.setEnabled(false);
        nextBtn.addActionListener(e -> nextQuestion());

        JLabel shortcutLabel = UITheme.mutedLabel(
                "快捷键：1 ~ 4 选择答案   ·   Enter / 空格 下一题   ·   Esc 退出", 11);
        shortcutLabel.setAlignmentX(CENTER_ALIGNMENT);

        bottom.add(feedbackLabel);
        bottom.add(Box.createVerticalStrut(10));
        bottom.add(nextBtn);
        bottom.add(Box.createVerticalStrut(10));
        bottom.add(shortcutLabel);

        installShortcuts();

        JPanel northWrap = new JPanel(new BorderLayout());
        northWrap.setOpaque(false);
        northWrap.add(head, BorderLayout.NORTH);
        northWrap.add(progressStrip, BorderLayout.SOUTH);

        root.add(northWrap, BorderLayout.NORTH);
        root.add(middle, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 620);
    }

    /** 全局快捷键：1-4 选答案，Enter/空格 下一题，Esc 退出 */
    private void installShortcuts() {
        InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getRootPane().getActionMap();
        for (int i = 0; i < 4; i++) {
            final int choice = i;
            String key = "quiz.choice." + i;
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, 0), key);
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD1 + i, 0), key);
            am.put(key, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (optionBtns[choice].isEnabled()) {
                        checkAnswer(choice);
                    }
                }
            });
        }
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "quiz.next");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "quiz.next");
        am.put("quiz.next", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (nextBtn.isEnabled()) {
                    nextQuestion();
                }
            }
        });
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "quiz.quit");
        am.put("quiz.quit", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private void showQuestion() {
        Question q = questions.get(idx);
        progressLabel.setText(String.format("第 %d / %d 题", idx + 1, questions.size()));
        progressBar.setValue(idx + 1);
        updateCombo();
        promptLabel.setText(q.getPrompt());
        tipLabel.setText(q.isReviewMode() ? "请选择对应的英文单词" : "请选择正确的中文释义");
        feedbackLabel.setText(" ");
        feedbackLabel.setForeground(UITheme.MUTED);
        nextBtn.setEnabled(false);
        for (int i = 0; i < 4; i++) {
            optionTexts[i] = (i + 1) + ".  " + q.getOptions().get(i);
            optionBtns[i].applyColors(RoundButton.Style.OUTLINE, OPT_DEFAULT,
                    new Color(0xF8, 0xFA, 0xFF), new Color(0xF0, 0xF4, 0xFF), null,
                    UITheme.TEXT, UITheme.BORDER);
            optionBtns[i].setText(optionTexts[i]);
            optionBtns[i].setFont(UITheme.font(Font.PLAIN, 15));
            optionBtns[i].setDisabledStyle(true);
            optionBtns[i].setEnabled(true);
        }
    }

    private void updateCombo() {
        comboLabel.setText(String.format("连击 %d   |   答对 %d", combo, right));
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
            optionBtns[i].setDisabledStyle(false);
            optionBtns[i].setEnabled(false);
            optionBtns[i].setFont(UITheme.font(Font.PLAIN, 14));
            if (i == q.getCorrectIndex()) {
                optionBtns[i].applyColors(RoundButton.Style.OUTLINE, OPT_RIGHT, OPT_RIGHT, OPT_RIGHT,
                        null, UITheme.SUCCESS, UITheme.SUCCESS);
                optionBtns[i].setText("对  " + q.getOptions().get(i));
            } else if (i == chosen) {
                optionBtns[i].applyColors(RoundButton.Style.OUTLINE, OPT_WRONG, OPT_WRONG, OPT_WRONG,
                        null, UITheme.DANGER, UITheme.DANGER);
                optionBtns[i].setText("错  " + q.getOptions().get(i));
            } else {
                optionBtns[i].applyColors(RoundButton.Style.OUTLINE, OPT_DIM, OPT_DIM, OPT_DIM,
                        null, UITheme.MUTED, UITheme.BORDER);
            }
        }
        feedbackLabel.setText(ok ? "回答正确！继续保持～" : "答错了，已加入错题本，稍后会安排复习。");
        feedbackLabel.setForeground(ok ? UITheme.SUCCESS : UITheme.DANGER);
        updateCombo();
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
                recordScore ? "打卡结束 · 成绩单" : "错题复习完成",
                JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        dispose();
        if (answer == JOptionPane.YES_OPTION) {
            reopen();
        }
    }
}
