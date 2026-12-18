package com.wordgame.view;

import com.wordgame.common.Session;
import com.wordgame.controller.AuthController;
import com.wordgame.model.User;

import javax.swing.*;
import java.awt.*;

/** 登录 / 注册界面 */
public class LoginFrame extends JFrame {
    private final AuthController auth = new AuthController();
    private JTextField tfUsername;
    private JPasswordField tfPwd;

    public LoginFrame() {
        super("单词闯关 · 登录");
        initUI();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440, 330);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void initUI() {
        JLabel title = new JLabel("单词闯关小游戏", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(new Color(30, 60, 110));

        JLabel sub = new JLabel("备考四级 · 科学间隔记忆", SwingConstants.CENTER);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.setForeground(Color.GRAY);

        JPanel head = new JPanel(new GridLayout(2, 1, 0, 4));
        head.setBorder(BorderFactory.createEmptyBorder(14, 0, 10, 0));
        head.add(title);
        head.add(sub);

        tfUsername = new JTextField(18);
        tfPwd = new JPasswordField(18);
        JPanel form = new JPanel(new GridLayout(2, 2, 10, 12));
        form.setBorder(BorderFactory.createEmptyBorder(6, 34, 6, 34));
        form.add(new JLabel("用户名："));
        form.add(tfUsername);
        form.add(new JLabel("密  码："));
        form.add(tfPwd);

        JButton btnLogin = new JButton("登  录");
        JButton btnReg = new JButton("注  册");
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnReg.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnLogin.addActionListener(e -> doLogin());
        btnReg.addActionListener(e -> doRegister());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 8));
        buttons.add(btnLogin);
        buttons.add(btnReg);

        JPanel root = new JPanel(new BorderLayout());
        root.add(head, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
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
