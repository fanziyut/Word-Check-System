package com.word;

import com.word.view.LoginFrame;
import com.word.view.UITheme;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** 程序入口 */
public class App {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // 系统外观不可用时保持默认
        }
        UITheme.init();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
