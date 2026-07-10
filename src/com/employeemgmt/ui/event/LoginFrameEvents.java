package com.employeemgmt.ui.event;

import com.employeemgmt.ui.LoginFrame;

import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class LoginFrameEvents {
    private LoginFrameEvents() {
    }

    public static void attach(LoginFrame frame) {
        frame.togglePasswordButton.addActionListener(togglePassword(frame));
        frame.loginButton.addActionListener(login(frame));
        frame.passwordField.addActionListener(login(frame));
        frame.usernameField.getDocument().addDocumentListener(clearErrorOnChange(frame));
        frame.passwordField.getDocument().addDocumentListener(clearErrorOnChange(frame));
        frame.usernameField.addFocusListener(fieldFocus(frame));
        frame.passwordField.addFocusListener(fieldFocus(frame));
        frame.loginButton.addMouseListener(loginButtonHover(frame));
    }

    private static ActionListener login(LoginFrame frame) {
        return e -> frame.attemptLogin();
    }

    private static ActionListener togglePassword(LoginFrame frame) {
        return e -> frame.togglePasswordVisibility();
    }

    private static DocumentListener clearErrorOnChange(LoginFrame frame) {
        return new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                frame.clearError();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                frame.clearError();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                frame.clearError();
            }
        };
    }

    private static FocusAdapter fieldFocus(LoginFrame frame) {
        return new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                frame.setFieldBorder((JTextField) e.getSource(), true);
            }

            @Override
            public void focusLost(FocusEvent e) {
                frame.setFieldBorder((JTextField) e.getSource(), false);
            }
        };
    }

    private static MouseAdapter loginButtonHover(LoginFrame frame) {
        return new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                frame.setLoginButtonHovered(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                frame.setLoginButtonHovered(false);
            }
        };
    }
}