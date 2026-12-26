package com.word.view;

import com.word.common.Session;
import com.word.controller.AuthController;
import com.word.model.User;

import javax.swing.*;
import java.awt.*;

/** 登录 / 注册界面 */
public class LoginFrame extends JFrame {
    private final AuthController auth = new AuthController();
    private JTextField tfUsername;
    private JPasswordField tfPwd;

    public LoginFrame() {
        super("单词打卡 · 登录");
        UITheme.init();
        initUI();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 540);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void initUI() {
        JPanel root = UITheme.backgroundPanel(new BorderLayout());

        // 顶部渐变横幅
        UITheme.HeaderPanel head = UITheme.header(
                new Color(0x37, 0x52, 0xCF), UITheme.PRIMARY_TOP);
        head.setPreferredSize(new Dimension(0, 120));
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.setBorder(BorderFactory.createEmptyBorder(26, 32, 14, 32));

        JLabel title = new JLabel("单词打卡");
        title.setFont(UITheme.font(Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("备考四级 · 科学间隔记忆");
        sub.setFont(UITheme.font(Font.PLAIN, 13));
        sub.setForeground(new Color(225, 232, 255));
        sub.setAlignmentX(LEFT_ALIGNMENT);

        head.add(title);
        head.add(Box.createVerticalStrut(6));
        head.add(sub);

        // 中间表单卡片
        UITheme.CardPanel card = UITheme.card(20, 28);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel welcome = UITheme.titleLabel("欢迎回来", 18);
        welcome.setAlignmentX(LEFT_ALIGNMENT);
        JLabel hint = UITheme.mutedLabel("登录后开启今天的词汇之旅", 12);
        hint.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lbUser = UITheme.mutedLabel("用户名", 13);
        lbUser.setAlignmentX(LEFT_ALIGNMENT);
        tfUsername = UITheme.styleField(new JTextField(18));
        tfUsername.setMaximumSize(new Dimension(Short.MAX_VALUE, 42));
        tfUsername.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lbPwd = UITheme.mutedLabel("密码", 13);
        lbPwd.setAlignmentX(LEFT_ALIGNMENT);
        lbPwd.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        tfPwd = UITheme.styleField(new JPasswordField(18));
        tfPwd.setMaximumSize(new Dimension(Short.MAX_VALUE, 42));
        tfPwd.setAlignmentX(LEFT_ALIGNMENT);

        RoundButton btnLogin = UITheme.primaryButton("登  录");
        RoundButton btnReg = UITheme.outlineButton("注  册");
        btnLogin.setFont(UITheme.font(Font.BOLD, 15));
        btnReg.setFont(UITheme.font(Font.BOLD, 15));
        btnLogin.addActionListener(e -> doLogin());
        btnReg.addActionListener(e -> doRegister());

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(LEFT_ALIGNMENT);
        buttons.setMaximumSize(new Dimension(Short.MAX_VALUE, 44));
        buttons.setBorder(BorderFactory.createEmptyBorder(22, 0, 0, 0));
        buttons.add(btnLogin);
        buttons.add(btnReg);

        JLabel foot = UITheme.mutedLabel("还没有账号？填写用户名和密码后点「注册」", 11);
        foot.setAlignmentX(LEFT_ALIGNMENT);
        foot.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        card.add(welcome);
        card.add(Box.createVerticalStrut(2));
        card.add(hint);
        card.add(Box.createVerticalStrut(18));
        card.add(lbUser);
        card.add(Box.createVerticalStrut(6));
        card.add(tfUsername);
        card.add(lbPwd);
        card.add(Box.createVerticalStrut(6));
        card.add(tfPwd);
        card.add(buttons);
        card.add(foot);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(16, 26, 10, 26));
        center.add(card, BorderLayout.CENTER);

        JLabel footer = UITheme.mutedLabel("每日坚持一点点，词汇量稳步提升", 11);
        footer.setHorizontalAlignment(SwingConstants.CENTER);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        root.add(head, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().setDefaultButton(btnLogin);
    }

    private void doLogin() {
        String username = tfUsername.getText().trim();
        String pwd = new String(tfPwd.getPassword()).trim();
        if (username.isEmpty() || pwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名和密码", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User user = auth.login(username, pwd);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "用户名或密码错误", "登录失败", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Session.setCurrentUser(user);
        new MainFrame().setVisible(true);
        dispose();
    }

    private void doRegister() {
        String username = tfUsername.getText().trim();
        String pwd = new String(tfPwd.getPassword()).trim();
        if (username.isEmpty() || pwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (auth.exists(username)) {
            JOptionPane.showMessageDialog(this, "该用户名已被注册，请换一个", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (auth.register(username, pwd)) {
            JOptionPane.showMessageDialog(this, "注册成功，请登录！", "成功", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "注册失败，请稍后重试", "失败", JOptionPane.ERROR_MESSAGE);
        }
    }
}
