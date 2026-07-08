package com.employeemgmt.ui;

import com.employeemgmt.database.DatabaseManager;
import com.employeemgmt.model.User;
import com.employeemgmt.ui.event.LoginFrameEvents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import java.sql.SQLException;
import java.util.function.Consumer;

public class LoginFrame extends JFrame {
    private static final int CORNER_RADIUS = 10;
    private static final Color INPUT_BACKGROUND = new Color(248, 250, 252);
    private static final Color ERROR_BACKGROUND = new Color(254, 242, 242);

    public final JTextField usernameField = new JTextField();
    public final JPasswordField passwordField = new JPasswordField();
    public final JButton loginButton = new JButton("Sign in");
    public final JButton togglePasswordButton = new JButton("Show");
    private final JPanel errorPanel = new JPanel();
    private final JLabel errorLabel = new JLabel(" ");
    private final Consumer<User> onLoginSuccess;
    private JPanel formCard;
    private boolean passwordVisible;

    public LoginFrame(Consumer<User> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;

        setTitle("Sign In - Employee Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 520);
        setMinimumSize(new Dimension(720, 480));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(createBrandPanel(), BorderLayout.WEST);
        root.add(createFormPanel(), BorderLayout.CENTER);

        add(root);
        LoginFrameEvents.attach(this);
        SwingUtilities.invokeLater(() -> usernameField.requestFocusInWindow());
    }

    private JPanel createBrandPanel() {
        JPanel brand = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillOval(-60, 80, 200, 200);
                g2.fillOval(180, 320, 160, 160);
                g2.fillOval(40, 400, 100, 100);

                g2.dispose();
            }
        };
        brand.setLayout(new BorderLayout());
        brand.setBackground(UITheme.SIDEBAR);
        brand.setPreferredSize(new Dimension(300, 0));
        brand.setBorder(new EmptyBorder(48, 36, 48, 36));

        // Left side content (logo, tagline, description, version)
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("EMS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 52));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("Employee Management");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tagline.setForeground(new Color(148, 163, 184));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel("<html><div style='width:220px;line-height:1.5;'>"
                + "Manage your workforce, track employees, and access insights from one place."
                + "</div></html>");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(new Color(203, 213, 225));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel version = new JLabel("v1.0");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        version.setForeground(new Color(100, 116, 139));
        version.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(logo);
        left.add(Box.createVerticalStrut(8));
        left.add(tagline);
        left.add(Box.createVerticalStrut(28));
        left.add(description);
        left.add(Box.createVerticalGlue());
        left.add(version);

        // Right-side image inside brand panel (to mimic background image on left)
        JPanel imageHolder = new JPanel(new BorderLayout());
        imageHolder.setOpaque(false);
        imageHolder.setBorder(new EmptyBorder(0, 12, 0, 0));
        try {
            URL url = new URL("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRpkV9dYcM-UwYRtjdn_J0JAywrXTDeu_jJ07EIDmv1lw&s=10");
            ImageIcon icon = new ImageIcon(url);
            Image img = icon.getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH);
            JLabel imgLabel = new JLabel(new ImageIcon(img));
            imgLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            imageHolder.add(imgLabel, BorderLayout.CENTER);
        } catch (Exception ignored) {
            // ignore image load failure
        }

        brand.add(left, BorderLayout.CENTER);
        brand.add(imageHolder, BorderLayout.EAST);

        return brand;
    }

    private JPanel createFormPanel() {
        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setBackground(UITheme.BACKGROUND);
        formWrapper.setBorder(new EmptyBorder(40, 48, 40, 48));

        formCard = new RoundedPanel(UITheme.CARD, CORNER_RADIUS);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(36, 36, 36, 36));
        formCard.setMaximumSize(new Dimension(420, Integer.MAX_VALUE));

        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(UITheme.TITLE_FONT);
        welcome.setForeground(UITheme.TEXT_PRIMARY);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to continue to your dashboard");
        subtitle.setFont(UITheme.SUBTITLE_FONT);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        configureTextField(usernameField);
        configureTextField(passwordField);

        JPanel passwordRow = new JPanel(new BorderLayout(8, 0));
        passwordRow.setBackground(UITheme.CARD);
        passwordRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordRow.add(passwordField, BorderLayout.CENTER);
        passwordRow.add(togglePasswordButton, BorderLayout.EAST);

        styleToggleButton(togglePasswordButton);
        configureLoginButton();

        errorPanel.setLayout(new BorderLayout());
        errorPanel.setBackground(ERROR_BACKGROUND);
        errorPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(254, 202, 202)),
                new EmptyBorder(10, 12, 10, 12)
        ));
        errorPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        errorPanel.setVisible(false);

        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        errorLabel.setForeground(UITheme.DANGER);
        errorPanel.add(errorLabel, BorderLayout.CENTER);

        formCard.add(welcome);
        formCard.add(Box.createVerticalStrut(6));
        formCard.add(subtitle);
        formCard.add(Box.createVerticalStrut(28));
        formCard.add(createFieldGroup("Username", usernameField));
        formCard.add(Box.createVerticalStrut(18));
        formCard.add(createFieldGroup("Password", passwordRow));
        formCard.add(Box.createVerticalStrut(16));
        formCard.add(errorPanel);
        formCard.add(Box.createVerticalStrut(16));
        formCard.add(loginButton);

        formCard.validate();
        Dimension cardSize = formCard.getPreferredSize();
        formCard.setMaximumSize(new Dimension(420, cardSize.height));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        formWrapper.add(formCard, gbc);

        return formWrapper;
    }


    private JPanel createFieldGroup(String label, JComponent field) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setBackground(UITheme.CARD);
        group.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        group.add(lbl);
        group.add(Box.createVerticalStrut(8));
        group.add(field);
        UILayout.constrainBoxHeight(group);
        return group;
    }

    private void configureTextField(JTextField field) {
        field.setFont(UITheme.SUBTITLE_FONT);
        field.setBackground(INPUT_BACKGROUND);
        field.setBorder(createFieldBorder(false));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    }

    public void setFieldBorder(JTextField field, boolean focused) {
        field.setBorder(createFieldBorder(focused));
    }

    public void setLoginButtonHovered(boolean hovered) {
        if (loginButton.isEnabled()) {
            loginButton.setBackground(hovered ? UITheme.PRIMARY_DARK : UITheme.PRIMARY);
        }
    }

    private javax.swing.border.Border createFieldBorder(boolean focused) {
        Color borderColor = focused ? UITheme.PRIMARY : UITheme.BORDER;
        int thickness = focused ? 2 : 1;
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, thickness),
                new EmptyBorder(8, 12, 8, 12)
        );
    }

    private void styleToggleButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(UITheme.TEXT_SECONDARY);
        button.setBackground(INPUT_BACKGROUND);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(0, 8, 0, 4));
    }

    private void configureLoginButton() {
        loginButton.setFont(UITheme.BUTTON_FONT);
        loginButton.setForeground(Color.WHITE);
        loginButton.setBackground(UITheme.PRIMARY);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setOpaque(true);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.setBorder(new EmptyBorder(12, 16, 12, 16));
    }

    public void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        char echo = passwordVisible ? 0 : '\u2022';
        passwordField.setEchoChar(echo);
        togglePasswordButton.setText(passwordVisible ? "Hide" : "Show");
    }

    public void attemptLogin() {
        if (loginButton.getText().equals("Signing in...")) {
            return;
        }

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter your username and password.");
            return;
        }

        setFormEnabled(false);
        loginButton.setText("Signing in...");
        clearError();

        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                return DatabaseManager.getInstance().authenticate(username, password);
            }

            @Override
            protected void done() {
                setFormEnabled(true);
                loginButton.setText("Sign in");

                try {
                    User user = get();
                    if (user != null) {
                        onLoginSuccess.accept(user);
                    } else {
                        showError("Invalid username or password. Please try again.");
                        passwordField.setText("");
                        passwordField.requestFocusInWindow();
                    }
                } catch (Exception e) {
                    String message = e.getCause() instanceof SQLException sqlEx
                            ? sqlEx.getMessage()
                            : e.getMessage();
                    showError("Unable to connect. " + message);
                }
            }
        }.execute();
    }

    private void setFormEnabled(boolean enabled) {
        usernameField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        togglePasswordButton.setEnabled(enabled);
        loginButton.setEnabled(enabled);
        if (enabled) {
            loginButton.setBackground(UITheme.PRIMARY);
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorPanel.setVisible(true);
        UILayout.revalidateTree(formCard);
    }

    public void clearError() {
        if (errorPanel.isVisible()) {
            errorLabel.setText(" ");
            errorPanel.setVisible(false);
            UILayout.revalidateTree(formCard);
        }
    }

    private static final class RoundedPanel extends JPanel {
        private final Color fillColor;
        private final int radius;

        private RoundedPanel(Color fillColor, int radius) {
            this.fillColor = fillColor;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(0, 0, 0, 12));
            g2.fill(new RoundRectangle2D.Float(3, 4, getWidth() - 6, getHeight() - 4, radius, radius));

            g2.setColor(fillColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 4, getHeight() - 4, radius, radius));

            g2.dispose();
            super.paintComponent(g);
        }
    }
}