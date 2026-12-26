package com.word.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 圆角按钮：支持渐变填充、描边、幽灵三种风格，以及悬停 / 按下 / 禁用状态反馈。
 */
public class RoundButton extends JButton {

    public enum Style { FILLED, OUTLINE, GHOST }

    private Style style;
    private Color bg;
    private Color hoverBg;
    private Color pressedBg;
    private Color gradientTop;
    private Color fg;
    private Color borderColor;
    private final int radius;
    private boolean hovering;
    private boolean pressing;
    /** 禁用时是否使用默认灰色；答题反馈等场景可关闭以保留自定义配色 */
    private boolean disabledStyle = true;

    public RoundButton(String text, Style style, Color bg, Color hoverBg, Color pressedBg,
                       Color gradientTop, Color fg, Color borderColor, int radius) {
        super(text);
        this.style = style;
        this.bg = bg;
        this.hoverBg = hoverBg;
        this.pressedBg = pressedBg;
        this.gradientTop = gradientTop;
        this.fg = fg;
        this.borderColor = borderColor;
        this.radius = radius;

        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setMargin(new Insets(10, 18, 10, 18));
        setHorizontalAlignment(SwingConstants.CENTER);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovering = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovering = false;
                pressing = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressing = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressing = false;
                repaint();
            }
        });
    }

    /** 动态切换按钮配色（如答题后标记正确 / 错误选项） */
    public void applyColors(Style style, Color bg, Color hoverBg, Color pressedBg,
                            Color gradientTop, Color fg, Color borderColor) {
        this.style = style;
        this.bg = bg;
        this.hoverBg = hoverBg;
        this.pressedBg = pressedBg;
        this.gradientTop = gradientTop;
        this.fg = fg;
        this.borderColor = borderColor;
        setForeground(fg);
        repaint();
    }

    /** 禁用时是否仍显示默认灰色（false 时沿用 applyColors 设定的配色） */
    public void setDisabledStyle(boolean disabledStyle) {
        this.disabledStyle = disabledStyle;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int d = radius * 2;

        if (!isEnabled() && disabledStyle) {
            g2.setColor(new Color(0xE5, 0xE9, 0xF0));
            g2.fillRoundRect(0, 0, w, h, d, d);
            g2.dispose();
            super.paintComponent(g);
            return;
        }

        Color base = pressing ? pressedBg : (hovering ? hoverBg : bg);
        switch (style) {
            case FILLED -> {
                if (!pressing && gradientTop != null) {
                    g2.setPaint(new GradientPaint(0, 0, gradientTop, 0, h, base));
                } else {
                    g2.setColor(base);
                }
                g2.fillRoundRect(0, 0, w, h, d, d);
                if (borderColor != null) {
                    g2.setColor(borderColor);
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(0, 0, w, h, d, d);
                }
            }
            case OUTLINE -> {
                g2.setColor(base);
                g2.fillRoundRect(0, 0, w, h, d, d);
                g2.setColor(borderColor != null ? borderColor : base);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, w - 2, h - 2, d, d);
            }
            case GHOST -> {
                if (hovering || pressing) {
                    g2.setColor(base);
                    g2.fillRoundRect(0, 0, w, h, d, d);
                }
            }
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
