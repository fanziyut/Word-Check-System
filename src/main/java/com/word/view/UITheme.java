package com.word.view;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/** 全局视觉主题与通用组件工厂 */
public final class UITheme {

    public static final Color BG           = new Color(0xF4, 0xF6, 0xFB);
    public static final Color CARD         = Color.WHITE;
    public static final Color BORDER       = new Color(0xE2, 0xE8, 0xF2);
    public static final Color TEXT         = new Color(0x1F, 0x29, 0x37);
    public static final Color MUTED        = new Color(0x6B, 0x72, 0x80);

    public static final Color PRIMARY      = new Color(0x4F, 0x6E, 0xF7);
    public static final Color PRIMARY_TOP  = new Color(0x6B, 0x89, 0xFA);
    public static final Color PRIMARY_DARK = new Color(0x3A, 0x56, 0xD4);
    public static final Color PRIMARY_SOFT = new Color(0xEE, 0xF2, 0xFF);

    public static final Color ORANGE       = new Color(0xF2, 0x96, 0x2B);
    public static final Color ORANGE_TOP   = new Color(0xF8, 0xB0, 0x4E);
    public static final Color ORANGE_SOFT  = new Color(0xFF, 0xF5, 0xE6);

    public static final Color TEAL         = new Color(0x11, 0x9A, 0x8A);
    public static final Color TEAL_TOP     = new Color(0x2B, 0xB5, 0xA4);
    public static final Color TEAL_SOFT    = new Color(0xE6, 0xF8, 0xF5);

    public static final Color SUCCESS      = new Color(0x16, 0xA3, 0x4A);
    public static final Color SUCCESS_SOFT = new Color(0xDC, 0xFC, 0xE7);
    public static final Color DANGER       = new Color(0xDC, 0x3B, 0x4B);
    public static final Color DANGER_SOFT  = new Color(0xFE, 0xE6, 0xE8);

    private UITheme() {}

    public static Font font(int style, int size) {
        return new Font("Microsoft YaHei", style, size);
    }

    /** 在创建任何界面组件之前调用，统一 Swing 全局默认样式 */
    public static void init() {
        UIManager.put("Label.font", font(Font.PLAIN, 14));
        UIManager.put("Button.font", font(Font.PLAIN, 14));
        UIManager.put("TextField.font", font(Font.PLAIN, 14));
        UIManager.put("PasswordField.font", font(Font.PLAIN, 14));
        UIManager.put("Table.font", font(Font.PLAIN, 14));
        UIManager.put("TableHeader.font", font(Font.BOLD, 14));
        UIManager.put("TabbedPane.font", font(Font.PLAIN, 14));
        UIManager.put("ProgressBar.font", font(Font.BOLD, 12));
        UIManager.put("OptionPane.font", font(Font.PLAIN, 14));
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", font(Font.PLAIN, 14));

        UIManager.put("TextField.background", CARD);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", PRIMARY);
        UIManager.put("PasswordField.background", CARD);
        UIManager.put("PasswordField.foreground", TEXT);
        UIManager.put("PasswordField.caretForeground", PRIMARY);

        UIManager.put("Table.background", CARD);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.gridColor", new Color(0xED, 0xF1, 0xF7));
        UIManager.put("Table.selectionBackground", PRIMARY_SOFT);
        UIManager.put("Table.selectionForeground", PRIMARY_DARK);
        UIManager.put("TableHeader.background", PRIMARY_SOFT);
        UIManager.put("TableHeader.foreground", PRIMARY_DARK);
        UIManager.put("TabbedPane.background", BG);
        UIManager.put("ScrollPane.background", BG);
        UIManager.put("ProgressBar.background", new Color(0xE6, 0xEB, 0xF6));
        UIManager.put("ProgressBar.foreground", PRIMARY);
    }

    /** 通用浅灰蓝背景容器 */
    public static JPanel backgroundPanel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(BG);
        return p;
    }

    /** 白色圆角阴影卡片 */
    public static CardPanel card(int padV, int padH) {
        CardPanel c = new CardPanel();
        c.setBorder(BorderFactory.createEmptyBorder(padV, padH, padV, padH));
        return c;
    }

    /** 渐变顶栏（可带装饰光斑） */
    public static HeaderPanel header(Color from, Color to) {
        return new HeaderPanel(from, to);
    }

    public static RoundButton primaryButton(String text) {
        return new RoundButton(text, RoundButton.Style.FILLED,
                PRIMARY, PRIMARY_DARK, new Color(0x32, 0x4C, 0xC2), PRIMARY_TOP,
                Color.WHITE, null, 12);
    }

    public static RoundButton accentButton(String text, Color base, Color top, Color hover, Color pressed) {
        return new RoundButton(text, RoundButton.Style.FILLED,
                base, hover, pressed, top, Color.WHITE, null, 12);
    }

    public static RoundButton outlineButton(String text) {
        return new RoundButton(text, RoundButton.Style.OUTLINE,
                CARD, PRIMARY_SOFT, new Color(0xDE, 0xE6, 0xFF), null,
                PRIMARY_DARK, new Color(0xC9, 0xD6, 0xFF), 12);
    }

    public static RoundButton ghostButton(String text) {
        return new RoundButton(text, RoundButton.Style.GHOST,
                new Color(0xE8, 0xEC, 0xF5), new Color(0xE8, 0xEC, 0xF5),
                new Color(0xDC, 0xE2, 0xEE), null, MUTED, null, 10);
    }

    public static RoundButton optionButton(String text) {
        return new RoundButton(text, RoundButton.Style.OUTLINE,
                CARD, new Color(0xF8, 0xFA, 0xFF), new Color(0xF0, 0xF4, 0xFF), null,
                TEXT, BORDER, 12);
    }

    /** 统一输入框样式 */
    public static <T extends JTextField> T styleField(T field) {
        field.setFont(font(Font.PLAIN, 14));
        field.setBackground(CARD);
        field.setForeground(TEXT);
        field.setCaretColor(PRIMARY);
        field.setOpaque(true);
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(BORDER, 10),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        return field;
    }

    public static JLabel titleLabel(String text, int size) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, size));
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel mutedLabel(String text, int size) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.PLAIN, size));
        l.setForeground(MUTED);
        return l;
    }

    /** 统一表格样式：斑马纹、居中、柔和表头 */
    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(font(Font.PLAIN, 14));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 2));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setFont(font(Font.BOLD, 13));
        header.setBackground(PRIMARY_SOFT);
        header.setForeground(PRIMARY_DARK);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xD8, 0xE0, 0xF5)));
        header.setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean selected, boolean focus,
                                                           int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                c.setHorizontalAlignment(SwingConstants.CENTER);
                c.setFont(font(Font.PLAIN, 13));
                c.setBackground(selected ? PRIMARY_SOFT
                        : (row % 2 == 0 ? CARD : new Color(0xF8, 0xFA, 0xFE)));
                c.setForeground(selected ? PRIMARY_DARK : TEXT);
                c.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

    public static JScrollPane wrapTable(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new RoundBorder(BORDER, 12));
        sp.setBackground(CARD);
        sp.getViewport().setBackground(CARD);
        return sp;
    }

    /** 统计指标小卡片 */
    public static CardPanel statTile(String label, String value, Color accent) {
        CardPanel tile = card(12, 14);
        tile.setLayout(new BorderLayout(0, 6));
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(font(Font.BOLD, 22));
        valueLabel.setForeground(accent);
        JLabel nameLabel = new JLabel(label);
        nameLabel.setFont(font(Font.PLAIN, 12));
        nameLabel.setForeground(MUTED);
        tile.add(valueLabel, BorderLayout.CENTER);
        tile.add(nameLabel, BorderLayout.SOUTH);
        return tile;
    }

    /** 圆角描边 */
    public static Border roundBorder(Color color, int radius) {
        return new RoundBorder(color, radius);
    }

    /** 简易圆角边框实现 */
    public static class RoundBorder implements Border {
        private final Color color;
        private final int radius;

        public RoundBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, width - 1, height - 1, radius * 2, radius * 2);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(4, 4, 4, 4);
        }

        @Override
        public boolean isBorderOpaque() {
            return true;
        }
    }

    /** 白底圆角卡片，带轻微投影 */
    public static class CardPanel extends JPanel {
        private final int radius = 16;

        public CardPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int d = radius * 2;
            g2.setColor(new Color(0x1E, 0x29, 0x3B, 12));
            g2.fillRoundRect(2, 4, Math.max(0, w - 4), Math.max(0, h - 4), d, d);
            g2.setColor(CARD);
            g2.fillRoundRect(0, 0, Math.max(0, w - 2), Math.max(0, h - 2), d, d);
            g2.setColor(BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, Math.max(0, w - 2), Math.max(0, h - 2), d, d);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** 渐变顶栏，绘制半透明圆形装饰 */
    public static class HeaderPanel extends JPanel {
        private final Color from;
        private final Color to;

        public HeaderPanel(Color from, Color to) {
            this.from = from;
            this.to = to;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, from, w, h, to));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(255, 255, 255, 22));
            g2.fillOval(w - 130, -60, 190, 190);
            g2.setColor(new Color(255, 255, 255, 14));
            g2.fillOval(w - 40, h - 70, 130, 130);
            g2.fillOval(20, h - 35, 80, 80);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** 圆角渐变进度条（答题进度 / 每日目标共用） */
    public static class ProgressBar extends JPanel {
        private Color color;
        private int max;
        private int value;

        public ProgressBar(Color color, int max) {
            this.color = color;
            this.max = Math.max(1, max);
            setOpaque(false);
        }

        public void setColor(Color color) {
            this.color = color;
            repaint();
        }

        public void setMax(int max) {
            this.max = Math.max(1, max);
            repaint();
        }

        public void setValue(int v) {
            this.value = v;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(0xE3, 0xE9, 0xF5));
            g2.fillRoundRect(0, 0, w, h, h, h);
            int fw = (int) (w * Math.min(1.0, (double) value / max));
            if (fw > 0) {
                g2.setPaint(new GradientPaint(0, 0, color.brighter(), 0, h, color));
                g2.fillRoundRect(0, 0, Math.max(h, fw), h, h, h);
            }
            g2.dispose();
        }
    }
}
