package com.word.view;

import com.word.common.Session;
import com.word.controller.StudyController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** 主菜单：数据概览 + 四个功能入口 */
public class MainFrame extends JFrame {
    private final StudyController ctrl = new StudyController();
    private JLabel welcomeLabel;
    private final JLabel[] statValues = new JLabel[4];
    private JLabel dailyText;
    private JLabel streakText;
    private UITheme.ProgressBar dailyBar;

    public MainFrame() {
        super("单词打卡 · 主菜单");
        UITheme.init();
        initUI();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(680, 660);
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
        JPanel root = UITheme.backgroundPanel(new BorderLayout());

        // 顶部渐变栏 + 用户身份
        UITheme.HeaderPanel head = UITheme.header(
                new Color(0x37, 0x52, 0xCF), UITheme.PRIMARY_TOP);
        head.setPreferredSize(new Dimension(0, 96));
        head.setLayout(new BorderLayout());
        head.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 30));

        JPanel brand = new JPanel(new GridLayout(2, 1, 0, 4));
        brand.setOpaque(false);
        JLabel appName = new JLabel("单词打卡");
        appName.setFont(UITheme.font(Font.BOLD, 24));
        appName.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("每日一词，稳步进阶");
        tagline.setFont(UITheme.font(Font.PLAIN, 12));
        tagline.setForeground(new Color(225, 232, 255));
        brand.add(appName);
        brand.add(tagline);

        JPanel userBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        userBox.setOpaque(false);
        String initial = Session.getCurrentUser() == null ? "U"
                : Session.getCurrentUser().getUsername().substring(0, 1).toUpperCase();
        BadgeLabel avatar = new BadgeLabel(initial, new Color(255, 255, 255, 48), 40);
        welcomeLabel = new JLabel("");
        welcomeLabel.setFont(UITheme.font(Font.BOLD, 14));
        welcomeLabel.setForeground(Color.WHITE);
        RoundButton logoutBtn = new RoundButton("退出", RoundButton.Style.GHOST,
                new Color(255, 255, 255, 42), new Color(255, 255, 255, 68),
                new Color(255, 255, 255, 26), null, Color.WHITE, null, 8);
        logoutBtn.setFont(UITheme.font(Font.PLAIN, 12));
        logoutBtn.setMargin(new Insets(4, 10, 4, 10));
        logoutBtn.addActionListener(e -> {
            Session.logout();
            new LoginFrame().setVisible(true);
            dispose();
        });
        userBox.add(welcomeLabel);
        userBox.add(logoutBtn);
        userBox.add(avatar);

        head.add(brand, BorderLayout.WEST);
        head.add(userBox, BorderLayout.EAST);

        // 主体内容
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 28, 8, 28));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;

        String[] statNames = {"词库总量", "累计打卡", "错题本", "今日待复习"};
        Color[] statColors = {UITheme.PRIMARY, UITheme.TEAL, UITheme.ORANGE, UITheme.DANGER};
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            UITheme.CardPanel tile = UITheme.card(12, 14);
            tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
            statValues[i] = new JLabel("0");
            statValues[i].setFont(UITheme.font(Font.BOLD, 22));
            statValues[i].setForeground(statColors[i]);
            statValues[i].setAlignmentX(LEFT_ALIGNMENT);
            JLabel name = UITheme.mutedLabel(statNames[i], 12);
            name.setAlignmentX(LEFT_ALIGNMENT);
            tile.add(statValues[i]);
            tile.add(Box.createVerticalStrut(2));
            tile.add(name);
            stats.add(tile);
        }

        gc.gridy = 0;
        gc.weighty = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 0, 0, 0);
        body.add(stats, gc);

        // 今日目标 + 连续打卡
        UITheme.CardPanel goalCard = UITheme.card(14, 18);
        goalCard.setLayout(new BorderLayout(18, 0));

        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setOpaque(false);
        JPanel goalHead = new JPanel(new BorderLayout());
        goalHead.setOpaque(false);
        goalHead.add(UITheme.titleLabel("今日目标", 15), BorderLayout.WEST);
        dailyText = UITheme.mutedLabel("", 12);
        dailyText.setHorizontalAlignment(SwingConstants.RIGHT);
        goalHead.add(dailyText, BorderLayout.EAST);
        dailyBar = new UITheme.ProgressBar(UITheme.PRIMARY, ctrl.getDailyGoal(Session.getUid()));
        dailyBar.setPreferredSize(new Dimension(0, 9));
        left.add(goalHead, BorderLayout.NORTH);
        left.add(dailyBar, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        streakText = UITheme.titleLabel("", 13);
        streakText.setForeground(UITheme.ORANGE);
        RoundButton goalBtn = UITheme.ghostButton("调整目标");
        goalBtn.setFont(UITheme.font(Font.PLAIN, 12));
        goalBtn.setMargin(new Insets(6, 10, 6, 10));
        goalBtn.addActionListener(e -> adjustGoal());
        right.add(streakText);
        right.add(goalBtn);

        goalCard.add(left, BorderLayout.CENTER);
        goalCard.add(right, BorderLayout.EAST);

        gc.gridy = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(14, 0, 0, 0);
        body.add(goalCard, gc);

        JLabel section = UITheme.mutedLabel("功能导航", 12);
        gc.gridy = 2;
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.NONE;
        gc.insets = new Insets(14, 2, 8, 2);
        body.add(section, gc);

        JPanel grid = new JPanel(new GridLayout(2, 2, 14, 14));
        grid.setOpaque(false);

        grid.add(featureCard("背", "开始新背诵打卡", "从词库抽题闯关，记录本轮成绩",
                UITheme.PRIMARY, UITheme.PRIMARY_SOFT, this::startStudy));
        grid.add(featureCard("复", "错题复习", "按遗忘曲线巩固到期错题",
                UITheme.ORANGE, UITheme.ORANGE_SOFT, this::startReview));
        grid.add(featureCard("本", "错题本", "按到期 / 待复习 / 已掌握管理错题",
                new Color(0xD9, 0x5B, 0x6C), new Color(0xFD, 0xEC, 0xEF),
                () -> new ErrorBookFrame(Session.getUid()).setVisible(true)));
        grid.add(featureCard("统", "背诵记录 & 成绩统计", "查看历史成绩、打卡趋势与排行榜",
                UITheme.TEAL, UITheme.TEAL_SOFT,
                () -> new StatFrame(Session.getUid()).setVisible(true)));

        gc.gridy = 3;
        gc.weighty = 1;
        gc.anchor = GridBagConstraints.NORTHWEST;
        gc.fill = GridBagConstraints.BOTH;
        gc.insets = new Insets(0, 0, 0, 0);
        body.add(grid, gc);

        JLabel footer = UITheme.mutedLabel("遵循艾宾浩斯遗忘曲线 · 每天坚持，词汇量看得见", 11);
        footer.setHorizontalAlignment(SwingConstants.CENTER);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        root.add(head, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private FeatureCard featureCard(String badge, String title, String desc,
                                    Color accent, Color accentSoft, Runnable action) {
        return new FeatureCard(badge, title, desc, accent, accentSoft, action);
    }

    private void refreshInfo() {
        int[] s = ctrl.summarize(Session.getUid());
        if (Session.getCurrentUser() != null) {
            welcomeLabel.setText("你好，" + Session.getCurrentUser().getUsername());
        }
        statValues[0].setText(String.valueOf(ctrl.wordCount()));
        statValues[1].setText(String.valueOf(s[0]));
        statValues[2].setText(String.valueOf(ctrl.errorCount(Session.getUid())));
        statValues[3].setText(String.valueOf(ctrl.dueCount(Session.getUid())));

        int uid = Session.getUid();
        int goal = ctrl.getDailyGoal(uid);
        int today = ctrl.todayWords(uid);
        int streak = ctrl.streakDays(uid);
        dailyText.setText(String.format("今日 %d / %d 词  ·  %d%%",
                today, goal, Math.min(100, today * 100 / goal)));
        dailyBar.setMax(goal);
        dailyBar.setValue(today);
        dailyBar.setColor(today >= goal ? UITheme.SUCCESS : UITheme.PRIMARY);
        streakText.setText(streak > 0 ? "连续打卡 " + streak + " 天" : "今天开启连续打卡");
    }

    /** 调整每日目标：不改数据库，按用户保存在本地 Preferences */
    private void adjustGoal() {
        int uid = Session.getUid();
        String[] presets = {"20 词 / 天", "30 词 / 天（推荐）", "50 词 / 天", "80 词 / 天", "自定义..."};
        Object choice = JOptionPane.showInputDialog(this,
                "设定每日背诵目标：", "每日目标",
                JOptionPane.QUESTION_MESSAGE, null, presets, presets[1]);
        if (choice == null) return;
        String s = choice.toString();
        int goal;
        if (s.contains("自定义")) {
            String input = JOptionPane.showInputDialog(this,
                    "输入每日目标词数（5 ~ 200）：", String.valueOf(ctrl.getDailyGoal(uid)));
            if (input == null) return;
            try {
                goal = Integer.parseInt(input.trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "请输入 5 ~ 200 之间的整数。",
                        "输入有误", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } else {
            goal = Integer.parseInt(s.substring(0, s.indexOf(' ')));
        }
        if (goal < 5 || goal > 200) {
            JOptionPane.showMessageDialog(this, "目标词数需在 5 ~ 200 之间。",
                    "输入有误", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ctrl.setDailyGoal(uid, goal);
        refreshInfo();
    }

    private void startStudy() {
        Object choice = JOptionPane.showInputDialog(this,
                "选择本轮难度（每关 15 题）：", "单词打卡",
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
            JOptionPane.showMessageDialog(this, "目前没有到期的错题，先去背背吧！",
                    "错题复习", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new ReviewFrame(Session.getUid()).setVisible(true);
    }

    /** 可点击的功能卡片 */
    private static class FeatureCard extends UITheme.CardPanel {
        private final Color accent;
        private boolean hovering;

        FeatureCard(String badge, String title, String desc, Color accent,
                    Color accentSoft, Runnable action) {
            this.accent = accent;
            setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            BadgeLabel icon = new BadgeLabel(badge, accent, 40);
            icon.setAlignmentX(LEFT_ALIGNMENT);

            JLabel t = UITheme.titleLabel(title, 16);
            t.setAlignmentX(LEFT_ALIGNMENT);
            JLabel d = UITheme.mutedLabel(desc, 12);
            d.setAlignmentX(LEFT_ALIGNMENT);

            add(icon);
            add(Box.createVerticalStrut(10));
            add(t);
            add(Box.createVerticalStrut(4));
            add(d);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    action.run();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (hovering) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 14));
                g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 32, 32);
                g2.dispose();
            }
        }
    }

    /** 圆形徽标 */
    private static class BadgeLabel extends JLabel {
        private final Color bg;
        private final int size;

        BadgeLabel(String text, Color bg, int size) {
            super(text, SwingConstants.CENTER);
            this.bg = bg;
            this.size = size;
            setFont(UITheme.font(Font.BOLD, size == 40 ? 20 : 16));
            setForeground(UITheme.CARD);
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(size, size);
        }

        @Override
        public Dimension getMinimumSize() {
            return new Dimension(size, size);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(size, size);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillOval(0, 0, size, size);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
