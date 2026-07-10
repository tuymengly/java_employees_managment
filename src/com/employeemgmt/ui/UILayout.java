package com.employeemgmt.ui;

import javax.swing.*;
import java.awt.*;

public final class UILayout {
    private UILayout() {
    }

    public static void constrainBoxWidth(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension pref = component.getPreferredSize();
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, pref.height));
    }

    public static void constrainBoxHeight(JPanel panel) {
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.validate();
        Dimension pref = panel.getPreferredSize();
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, pref.height));
    }

    public static void revalidateTree(JComponent root) {
        Container current = root;
        while (current != null) {
            current.revalidate();
            current = current.getParent();
        }
        root.repaint();
    }
}