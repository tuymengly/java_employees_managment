package com.employeemgmt.ui;

import com.employeemgmt.database.DatabaseManager;
import com.employeemgmt.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.function.Consumer;

public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JLabel errorLabel = new JLabel(" ");
    private final Consumer<User> onLoginSuccess;

    public LoginFrame(Consumer<User> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;

        setTitle("Login - Employee Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 520);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);
        root.setBorder(new EmptyBorder(32, 40, 32, 40));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(UITheme.BACKGROUND);
        header.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel logo = new JLabel("EMS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 36));
        logo.setForeground(UITheme.PRIMARY);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Employee Management System");
        title.setFont(UITheme.SUBTITLE_FONT);
        title.setForeground(UITheme.TEXT_SECONDARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to continue");
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        subtitle.setForeground(UITheme.TEXT_PRIMARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(logo);
        header.add(Box.createVerticalStrut(8));
        header.add(title);
        header.add(Box.createVerticalStrut(24));
        header.add(subtitle);

        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBackground(UITheme.CARD);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(24, 24, 24, 24)
        ));

        formCard.add(createFieldGroup("Username", usernameField));
        formCard.add(Box.createVerticalStrut(16));
        formCard.add(createFieldGroup("Password", passwordField));

        errorLabel.setFont(UITheme.SUBTITLE_FONT);
        errorLabel.setForeground(UITheme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton loginButton = new JButton("Login");
        loginButton.setFont(UITheme.BUTTON_FONT);
        loginButton.setForeground(Color.WHITE);
        loginButton.setBackground(UITheme.PRIMARY);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> attemptLogin());

        passwordField.addActionListener(e -> attemptLogin());

        formCard.add(Box.createVerticalStrut(12));
        formCard.add(errorLabel);
        formCard.add(Box.createVerticalStrut(16));
        formCard.add(loginButton);

        JLabel hint = new JLabel("Default: admin / admin123");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(UITheme.TEXT_SECONDARY);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        root.add(header, BorderLayout.NORTH);
        root.add(formCard, BorderLayout.CENTER);
        root.add(hint, BorderLayout.SOUTH);

        add(root);
    }

    private JPanel createFieldGroup(String label, JComponent field) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setBackground(UITheme.CARD);
        group.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.SUBTITLE_FONT);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setFont(UITheme.SUBTITLE_FONT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (field instanceof JTextField textField) {
            textField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.BORDER),
                    new EmptyBorder(8, 10, 8, 10)
            ));
        } else if (field instanceof JPasswordField password) {
            password.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.BORDER),
                    new EmptyBorder(8, 10, 8, 10)
            ));
        }

        group.add(lbl);
        group.add(Box.createVerticalStrut(6));
        group.add(field);
        return group;
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter username and password.");
            return;
        }

        try {
            User user = DatabaseManager.getInstance().authenticate(username, password);
            if (user != null) {
                onLoginSuccess.accept(user);
            } else {
                showError("Invalid username or password.");
                passwordField.setText("");
            }
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }
}