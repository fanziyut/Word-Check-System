package com.wordgame.view;

import com.wordgame.common.Session;
import com.wordgame.controller.StudyController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** 主菜单：四个功能入口 */
public class MainFrame extends JFrame {
    private final StudyController ctrl = new StudyController();
    private JLabel welcomeLabel;

    public MainFrame() {
        super("单词闯关 · 主菜单");
        initUI();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 430);
        setResizable(false);
        setLocationRelativeTo(null);
        refreshInfo();
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                refreshInfo();
            }
        });
    }

    private void initUI() {
        welcomeLabel = new JLabel("", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(18, 10, 18, 10));

        JButton btnStudy = bigButton("开始新背诵闯关", new Color(64, 112, 184));
        JButton btnReview = bigButton("错题复习", new Color(200, 118, 48));
        JButton btnStat = bigButton("背诵记录 & 成绩统计", new Color(56, 142, 122));
        JButton btnExit = bigButton("退出登录", new Color(120, 124, 132));

        btnStudy.addActionListener(e -> startStudy());
        btnReview.addActionListener(e -> startReview());
        btnStat.addActionListener(e -> new StatFrame(Session.getUid()).setVisible(true));
        btnExit.addActionListener(e -> {
            Session.logout();
            new LoginFrame().setVisible(true);
            dispose();
        });

        JPanel grid = new JPanel(new GridLayout(2, 2, 14, 14));
        grid.setBorder(BorderFactory.createEmptyBorder(0, 30, 20, 30));
        grid.add(btnStudy);
        grid.add(btnReview);
        grid.add(btnStat);
        grid.add(btnExit);

        JPanel root = new JPanel(new BorderLayout());
        root.add(welcomeLabel, BorderLayout.NORTH);
        root.add(grid, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JButton bigButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 15));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        return b;
    }

    private void refreshInfo() {
        int[] s = ctrl.summarize(Session.getUid());
        welcomeLabel.setText(String.format(
                "<html>你好，<b>%s</b>！欢迎回来<br>"
                        + "<font color='#666666' size='3'>词库 %d 词 · 已闯关 %d 次 · 错题 %d 个 · 今日待复习 %d 个</font></html>",
                Session.getCurrentUser().getUsername(), ctrl.wordCount(), s[0], ctrl.errorCount(Session.getUid()),
                ctrl.dueCount(Session.getUid())));
    }

    private void startStudy() {
        Object choice = JOptionPane.showInputDialog(this,
                "选择本轮难度（每关 15 题）：", "单词闯关",
                JOptionPane.QUESTION_MESSAGE, null,
                new String[]{"全部词汇（推荐）", "四级基础", "高频进阶"}, "全部词汇（推荐）");
        if (choice == null) return;
        int level = 0;
        String s = choice.toString();
        if (s.contains("基础")) level = 1;
        else if (s.contains("进阶")) level = 2;
        new StudyFrame(Session.getUid(), level, 15).setVisible(true);
    }

    private void startReview() {
        int due = ctrl.dueCount(Session.getUid());
        if (due == 0) {
            JOptionPane.showMessageDialog(this, "目前没有到期的错题，先去闯几关吧！",
                    "错题复习", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new ReviewFrame(Session.getUid()).setVisible(true);
    }
}
