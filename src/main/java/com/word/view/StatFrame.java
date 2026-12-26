package com.word.view;

import com.word.controller.StudyController;
import com.word.model.RankItem;
import com.word.model.StudyRecord;
import com.word.util.ForgetCurve;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/** 统计面板：历史记录、近七天柱状图、排行榜 */
public class StatFrame extends JFrame {
    private final StudyController ctrl = new StudyController();
    private final int uid;

    public StatFrame(int uid) {
        super("背诵记录 & 成绩统计");
        UITheme.init();
        this.uid = uid;
        initUI();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initUI() {
        JPanel root = UITheme.backgroundPanel(new BorderLayout());

        UITheme.HeaderPanel head = UITheme.header(
                new Color(0x0D, 0x7D, 0x72), UITheme.TEAL_TOP);
        head.setPreferredSize(new Dimension(0, 76));
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.setBorder(BorderFactory.createEmptyBorder(18, 30, 12, 30));
        JLabel title = new JLabel("背诵记录 & 成绩统计");
        title.setFont(UITheme.font(Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("回顾每一步积累，看见自己的进步");
        sub.setFont(UITheme.font(Font.PLAIN, 12));
        sub.setForeground(new Color(225, 250, 246));
        head.add(title);
        head.add(Box.createVerticalStrut(4));
        head.add(sub);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFocusable(false);
        tabs.setFont(UITheme.font(Font.PLAIN, 14));
        tabs.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        tabs.addTab("历史记录", historyPanel());
        tabs.addTab("近七天打卡", chartPanel());
        tabs.addTab("排行榜", rankPanel());
        for (int i = 0; i < tabs.getTabCount(); i++) {
            tabs.setBackgroundAt(i, UITheme.CARD);
            tabs.setForegroundAt(i, UITheme.MUTED);
        }

        root.add(head, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel historyPanel() {
        JPanel panel = UITheme.backgroundPanel(new BorderLayout(0, 14));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        int[] sum = ctrl.summarize(uid);
        double rate = sum[1] == 0 ? 0 : sum[2] * 100.0 / sum[1];

        JPanel summary = new JPanel(new GridLayout(1, 3, 14, 0));
        summary.setOpaque(false);
        summary.add(UITheme.statTile("累计闯关（次）", String.valueOf(sum[0]), UITheme.PRIMARY));
        summary.add(UITheme.statTile("累计背诵（词）", String.valueOf(sum[1]), UITheme.TEAL));
        summary.add(UITheme.statTile("总正确率", String.format("%.1f%%", rate), UITheme.ORANGE));

        String[] cols = {"日期", "总题数", "答对", "最高连击", "得分"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (StudyRecord r : ctrl.getRecords(uid)) {
            model.addRow(new Object[]{sdf.format(r.getStudyDate()), r.getTotalNum(),
                    r.getRightNum(), r.getMaxCombo(), r.getScore()});
        }
        JTable table = new JTable(model);
        UITheme.styleTable(table);

        panel.add(summary, BorderLayout.NORTH);
        panel.add(UITheme.wrapTable(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel chartPanel() {
        JPanel panel = UITheme.backgroundPanel(new BorderLayout(0, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        UITheme.CardPanel tipCard = UITheme.card(14, 18);
        tipCard.setLayout(new BorderLayout());
        JLabel tip = UITheme.titleLabel("近 7 天每日背诵题数（含今天）", 15);
        JLabel tipSub = UITheme.mutedLabel("保持节奏，连续打卡效果更好", 12);
        tipCard.add(tip, BorderLayout.NORTH);
        tipCard.add(tipSub, BorderLayout.SOUTH);

        UITheme.CardPanel chartCard = UITheme.card(10, 10);
        chartCard.setLayout(new BorderLayout());
        chartCard.add(new BarChartPanel(ctrl.weekCounts(uid)), BorderLayout.CENTER);

        panel.add(tipCard, BorderLayout.NORTH);
        panel.add(chartCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel rankPanel() {
        JPanel panel = UITheme.backgroundPanel(new BorderLayout(0, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        UITheme.CardPanel tipCard = UITheme.card(12, 18);
        JLabel tip = UITheme.titleLabel("单次打卡得分 TOP 20（所有用户）", 15);
        tipCard.add(tip);

        String[] cols = {"排名", "用户名", "得分", "答对/总数", "日期"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        List<RankItem> list = ctrl.ranking(20);
        for (int i = 0; i < list.size(); i++) {
            RankItem r = list.get(i);
            model.addRow(new Object[]{i + 1, r.getUsername(), r.getScore(),
                    r.getRightNum() + "/" + r.getTotalNum(), sdf.format(r.getStudyDate())});
        }
        JTable table = new JTable(model);
        UITheme.styleTable(table);

        panel.add(tipCard, BorderLayout.NORTH);
        panel.add(UITheme.wrapTable(table), BorderLayout.CENTER);
        return panel;
    }

    /** 手写柱状图，无需第三方图表库 */
    private static class BarChartPanel extends JPanel {
        private final int[] data;
        private final String[] labels;

        BarChartPanel(int[] data) {
            this.data = data;
            Date[] days = ForgetCurve.lastDays(7);
            SimpleDateFormat sdf = new SimpleDateFormat("MM-dd");
            labels = new String[days.length];
            for (int i = 0; i < days.length; i++) {
                labels[i] = sdf.format(days[i]);
            }
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int left = 48, right = 22, top = 34, bottom = 48;
            int cw = w - left - right;
            int ch = h - top - bottom;

            int max = 1;
            for (int v : data) max = Math.max(max, v);
            if (max % 5 != 0) max = ((max / 5) + 1) * 5;

            g2.setFont(UITheme.font(Font.PLAIN, 11));
            for (int i = 0; i <= 5; i++) {
                int y = top + ch * i / 5;
                g2.setColor(new Color(0xE8, 0xED, 0xF6));
                g2.drawLine(left, y, left + cw, y);
                g2.setColor(UITheme.MUTED);
                g2.drawString(String.valueOf(max - max * i / 5), 14, y + 4);
            }

            int slot = cw / data.length;
            int bw = Math.min(48, slot * 2 / 3);
            int today = data.length - 1;
            for (int i = 0; i < data.length; i++) {
                int bh = ch * data[i] / max;
                int x = left + slot * i + (slot - bw) / 2;
                int y = top + ch - bh;
                if (bh > 0) {
                    Color topColor = i == today ? UITheme.TEAL_TOP : UITheme.PRIMARY_TOP;
                    Color bottomColor = i == today ? UITheme.TEAL : UITheme.PRIMARY;
                    g2.setPaint(new GradientPaint(x, y, topColor, x, y + bh, bottomColor));
                    g2.fillRoundRect(x, y, bw, bh, 10, 10);
                    g2.setColor(bottomColor);
                    g2.setFont(UITheme.font(Font.BOLD, 12));
                    String val = String.valueOf(data[i]);
                    g2.drawString(val, x + bw / 2 - g2.getFontMetrics().stringWidth(val) / 2, y - 8);
                } else {
                    g2.setColor(new Color(0xE3, 0xE9, 0xF4));
                    g2.fillRoundRect(x, top + ch - 4, bw, 4, 4, 4);
                    g2.setColor(UITheme.MUTED);
                    g2.setFont(UITheme.font(Font.PLAIN, 11));
                    g2.drawString("0", x + bw / 2 - 4, top + ch - 10);
                }
                g2.setColor(i == today ? UITheme.TEAL : UITheme.MUTED);
                g2.setFont(UITheme.font(i == today ? Font.BOLD : Font.PLAIN, 11));
                String label = labels[i];
                g2.drawString(label, x + bw / 2 - g2.getFontMetrics().stringWidth(label) / 2, top + ch + 22);
            }
            g2.setColor(new Color(0xD5, 0xDD, 0xEB));
            g2.drawLine(left, top + ch, left + cw, top + ch);
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(780, 340);
        }
    }
}
