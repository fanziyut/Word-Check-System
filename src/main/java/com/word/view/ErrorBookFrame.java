package com.word.view;

import com.word.controller.StudyController;
import com.word.model.ErrorWord;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/** 错题本：按「今日到期 / 待复习 / 已掌握」分组管理错题 */
public class ErrorBookFrame extends JFrame {
    private final StudyController ctrl = new StudyController();
    private final int uid;

    private final JLabel[] countLabels = new JLabel[3];
    private final JLabel countLabel = new JLabel();
    private final RoundButton[] filterBtns = new RoundButton[4];
    private final DefaultTableModel model;
    private final JTable table;
    private final List<ErrorWord> visibleRows = new ArrayList<>();
    private int activeFilter = 0;   // 0=全部 1=今日到期 2=待复习 3=已掌握

    private static final String[] FILTERS = {"全部", "今日到期", "待复习", "已掌握"};
    private static final String[] COLS = {"单词", "中文释义", "级别", "错误次数", "复习阶段", "下次复习", "状态"};
    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

    public ErrorBookFrame(int uid) {
        super("错题本 · 科学间隔复习");
        UITheme.init();
        this.uid = uid;

        model = new DefaultTableModel(COLS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);

        initUI();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(920, 640);
        setLocationRelativeTo(null);
        setFilter(0);   // 默认展示全部错题
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                refresh();
            }
        });
        setVisible(true);
    }

    private void initUI() {
        JPanel root = UITheme.backgroundPanel(new BorderLayout());

        UITheme.HeaderPanel head = UITheme.header(
                new Color(0xD2, 0x4F, 0x64), new Color(0xF0, 0x8B, 0x99));
        head.setPreferredSize(new Dimension(0, 84));
        head.setLayout(new BorderLayout());
        head.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 28));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("错题本");
        title.setFont(UITheme.font(Font.BOLD, 21));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("按遗忘曲线分组管理，逐个击破易错词");
        sub.setFont(UITheme.font(Font.PLAIN, 12));
        sub.setForeground(new Color(255, 235, 240));
        titleBox.add(title);
        titleBox.add(sub);

        RoundButton backBtn = new RoundButton("返回主菜单", RoundButton.Style.GHOST,
                new Color(255, 255, 255, 42), new Color(255, 255, 255, 68),
                new Color(255, 255, 255, 26), null, Color.WHITE, null, 8);
        backBtn.setFont(UITheme.font(Font.PLAIN, 12));
        backBtn.setMargin(new Insets(6, 14, 6, 14));
        backBtn.addActionListener(e -> dispose());

        head.add(titleBox, BorderLayout.WEST);
        head.add(backBtn, BorderLayout.EAST);

        // 顶部汇总卡
        JPanel summary = new JPanel(new GridLayout(1, 3, 14, 0));
        summary.setOpaque(false);
        String[] names = {"今日到期", "待复习", "已掌握"};
        Color[] colors = {UITheme.DANGER, UITheme.ORANGE, UITheme.SUCCESS};
        for (int i = 0; i < 3; i++) {
            UITheme.CardPanel tile = UITheme.card(12, 16);
            tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
            countLabels[i] = new JLabel("0");
            countLabels[i].setFont(UITheme.font(Font.BOLD, 22));
            countLabels[i].setForeground(colors[i]);
            countLabels[i].setAlignmentX(LEFT_ALIGNMENT);
            JLabel name = UITheme.mutedLabel(names[i] + "（词）", 12);
            name.setAlignmentX(LEFT_ALIGNMENT);
            tile.add(countLabels[i]);
            tile.add(Box.createVerticalStrut(2));
            tile.add(name);
            summary.add(tile);
        }

        // 筛选条
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        for (int i = 0; i < FILTERS.length; i++) {
            final int f = i;
            filterBtns[i] = UITheme.ghostButton(FILTERS[i]);
            filterBtns[i].setFont(UITheme.font(Font.PLAIN, 12));
            filterBtns[i].setMargin(new Insets(6, 14, 6, 14));
            filterBtns[i].addActionListener(e -> setFilter(f));
            filters.add(filterBtns[i]);
        }
        countLabel.setFont(UITheme.font(Font.PLAIN, 12));
        countLabel.setForeground(UITheme.MUTED);
        countLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(countLabel, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(summary, BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.SOUTH);

        // 表格
        UITheme.styleTable(table);
        table.setRowHeight(38);
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean selected, boolean focus,
                                                           int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(
                        t, value, selected, focus, row, column);
                c.setHorizontalAlignment(SwingConstants.CENTER);
                c.setFont(UITheme.font(Font.BOLD, 12));
                if (!selected) {
                    c.setBackground(row % 2 == 0 ? UITheme.CARD : new Color(0xF8, 0xFA, 0xFE));
                    String s = String.valueOf(value);
                    c.setForeground("今日到期".equals(s) ? UITheme.DANGER
                            : ("已掌握".equals(s) ? UITheme.SUCCESS : UITheme.ORANGE));
                }
                return c;
            }
        });

        // 底部操作栏
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        RoundButton reviewBtn = UITheme.accentButton("复习到期错题",
                UITheme.ORANGE, UITheme.ORANGE_TOP, new Color(0xE5, 0x88, 0x1E),
                new Color(0xCA, 0x73, 0x14));
        RoundButton masteredBtn = UITheme.outlineButton("标记已掌握");
        RoundButton removeBtn = UITheme.ghostButton("移出错题本");
        RoundButton refreshBtn = UITheme.ghostButton("刷新");

        reviewBtn.addActionListener(e -> startReview());
        masteredBtn.addActionListener(e -> markSelectedMastered());
        removeBtn.addActionListener(e -> removeSelected());
        refreshBtn.addActionListener(e -> refresh());

        actions.add(reviewBtn);
        actions.add(masteredBtn);
        actions.add(removeBtn);
        actions.add(refreshBtn);

        JPanel body = UITheme.backgroundPanel(new BorderLayout(0, 12));
        body.setBorder(BorderFactory.createEmptyBorder(18, 26, 18, 26));
        body.add(top, BorderLayout.NORTH);
        body.add(UITheme.wrapTable(table), BorderLayout.CENTER);
        body.add(actions, BorderLayout.SOUTH);

        root.add(head, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void refresh() {
        List<ErrorWord> all = ctrl.allErrors(uid);
        int[] counts = new int[3];
        for (ErrorWord e : all) {
            String group = StudyController.groupOf(e);
            if ("今日到期".equals(group)) counts[0]++;
            else if ("待复习".equals(group)) counts[1]++;
            else counts[2]++;
        }
        for (int i = 0; i < 3; i++) {
            countLabels[i].setText(String.valueOf(counts[i]));
        }
        populateTable(all);
    }

    private void setFilter(int index) {
        activeFilter = index;
        for (int i = 0; i < filterBtns.length; i++) {
            if (i == index) {
                filterBtns[i].applyColors(RoundButton.Style.FILLED,
                        UITheme.PRIMARY, UITheme.PRIMARY_TOP, UITheme.PRIMARY_DARK,
                        UITheme.PRIMARY_TOP, Color.WHITE, null);
            } else {
                filterBtns[i].applyColors(RoundButton.Style.GHOST,
                        new Color(0xE8, 0xEC, 0xF5), new Color(0xE8, 0xEC, 0xF5),
                        new Color(0xDC, 0xE2, 0xEE), null, UITheme.MUTED, null);
            }
        }
        refresh();
    }

    private void populateTable(List<ErrorWord> all) {
        model.setRowCount(0);
        visibleRows.clear();
        for (ErrorWord e : all) {
            String group = StudyController.groupOf(e);
            if (activeFilter > 0 && !FILTERS[activeFilter].equals(group)) {
                continue;
            }
            visibleRows.add(e);
            model.addRow(new Object[]{
                    e.getWord().getEnglish(),
                    e.getWord().getChinese(),
                    e.getWord().getLevel() == 2 ? "进阶" : "基础",
                    e.getErrCount(),
                    "阶段 " + e.getStage(),
                    SDF.format(e.getNextStudy()),
                    group
            });
        }
        countLabel.setText("当前显示 " + visibleRows.size() + " / " + all.size() + " 个错题");
    }

    private ErrorWord selectedError() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= visibleRows.size()) {
            JOptionPane.showMessageDialog(this, "请先在表格中选中一个错题。",
                    "提示", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return visibleRows.get(row);
    }

    private void markSelectedMastered() {
        ErrorWord e = selectedError();
        if (e == null) return;
        ctrl.markMastered(e.getEid());
        refresh();
    }

    private void removeSelected() {
        ErrorWord e = selectedError();
        if (e == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "确定将「" + e.getWord().getEnglish() + "」移出错题本吗？",
                "移出错题本", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            ctrl.removeError(e.getEid());
            refresh();
        }
    }

    private void startReview() {
        if (ctrl.dueCount(uid) == 0) {
            JOptionPane.showMessageDialog(this, "目前没有到期的错题，先去背背吧！",
                    "错题复习", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new ReviewFrame(uid).setVisible(true);
    }
}
