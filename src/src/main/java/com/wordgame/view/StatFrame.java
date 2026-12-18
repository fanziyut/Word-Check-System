package com.wordgame.view;

import com.wordgame.controller.StudyController;
import com.wordgame.model.RankItem;
import com.wordgame.model.StudyRecord;
import com.wordgame.util.ForgetCurve;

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
        this.uid = uid;
        initUI();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 560);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initUI() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tabs.addTab("历史记录", historyPanel());
        tabs.addTab("近七天打卡", chartPanel());
        tabs.addTab("排行榜", rankPanel());
        setContentPane(tabs);
    }

    private JPanel historyPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        int[] sum = ctrl.summarize(uid);
        double rate = sum[1] == 0 ? 0 : sum[2] * 100.0 / sum[1];
        JLabel info = new JLabel(String.format("累计闯关 %d 次 ｜ 累计背诵 %d 词 ｜ 总正确率 %.1f%%",
                sum[0], sum[1], rate));
        info.setFont(new Font("SansSerif", Font.BOLD, 15));
        info.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        String[] cols = {"日期", "总题数", "答对", "最高连击", "得分"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (StudyRecord r : ctrl.getRecords(uid)) {
            model.addRow(new Object[]{sdf.format(r.getStudyDate()), r.getTotalNum(),
                    r.getRightNum(), r.getMaxCombo(), r.getScore()});
        }
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));

        panel.add(info, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel chartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JLabel tip = new JLabel("近 7 天每日背诵题数（含今天）", SwingConstants.CENTER);
        tip.setFont(new Font("SansSerif", Font.BOLD, 15));
        panel.add(tip, BorderLayout.NORTH);
        panel.add(new BarChartPanel(ctrl.weekCounts(uid)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel rankPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JLabel tip = new JLabel("单次闯关得分 TOP 20（所有用户）", SwingConstants.CENTER);
        tip.setFont(new Font("SansSerif", Font.BOLD, 15));

        String[] cols = {"排名", "用户名", "得分", "答对/总数", "日期"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        List<RankItem> list = ctrl.ranking(20);
        for (int i = 0; i < list.size(); i++) {
            RankItem r = list.get(i);
            model.addRow(new Object[]{i + 1, r.getUsername(), r.getScore(),
                    r.getRightNum() + "/" + r.getTotalNum(), sdf.format(r.getStudyDate())});
        }
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));

        panel.add(tip, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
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
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int left = 46, right = 18, top = 26, bottom = 48;
            int cw = w - left - right;
            int ch = h - top - bottom;

            int max = 1;
            for (int v : data) max = Math.max(max, v);
            if (max % 5 != 0) max = ((max / 5) + 1) * 5;

            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2.setColor(new Color(210, 214, 220));
            for (int i = 0; i <= 5; i++) {
                int y = top + ch * i / 5;
                g2.drawLine(left, y, left + cw, y);
                g2.setColor(Color.GRAY);
                g2.drawString(String.valueOf(max - max * i / 5), 12, y + 4);
                g2.setColor(new Color(210, 214, 220));
            }

            int slot = cw / data.length;
            int bw = Math.min(46, slot * 2 / 3);
            for (int i = 0; i < data.length; i++) {
                int bh = ch * data[i] / max;
                int x = left + slot * i + (slot - bw) / 2;
                int y = top + ch - bh;
                if (bh > 0) {
                    GradientPaint gp = new GradientPaint(x, y, new Color(90, 155, 220),
                            x, y + bh, new Color(40, 95, 170));
                    g2.setPaint(gp);
                    g2.fillRoundRect(x, y, bw, bh, 6, 6);
                    g2.setColor(new Color(30, 60, 110));
                    g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                    g2.drawString(String.valueOf(data[i]), x + bw / 2 - 8, y - 6);
                }
                g2.setColor(Color.GRAY);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g2.drawString(labels[i], x + bw / 2 - 18, top + ch + 20);
            }
            g2.setColor(Color.GRAY);
            g2.drawLine(left, top + ch, left + cw, top + ch);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(760, 360);
        }
    }
}
