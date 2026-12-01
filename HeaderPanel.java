package utils.components;

import javax.swing.*;
import java.awt.*;

public class HeaderPanel extends JPanel {

    public HeaderPanel(String pageTitle) {

        setPreferredSize(new Dimension(0, 70));
        setBackground(new Color(30, 41, 59));
        setLayout(new BorderLayout());

        JLabel title = new JLabel(pageTitle);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        rightPanel.setOpaque(false);

        JLabel notification = new JLabel("🔔");
        notification.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));

        JLabel user = new JLabel("👤 Mukila");
        user.setForeground(Color.WHITE);
        user.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        rightPanel.add(notification);
        rightPanel.add(user);

        add(title, BorderLayout.WEST);
        add(rightPanel, BorderLayout.EAST);
    }
}