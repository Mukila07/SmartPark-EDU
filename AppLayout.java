package ui;

import javax.swing.*;
import java.awt.*;

public class AppLayout extends JFrame {

    protected JPanel headerPanel;
    protected JPanel sidebarPanel;
    protected JPanel contentPanel;

    public AppLayout(String title) {

        setTitle(title);

        setSize(1400, 800);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        getContentPane().setBackground(new Color(15, 23, 42));

        headerPanel = new JPanel();
        headerPanel.setPreferredSize(new Dimension(0, 70));
        headerPanel.setBackground(new Color(30, 41, 59));

        sidebarPanel = new JPanel();
        sidebarPanel.setPreferredSize(new Dimension(240, 0));
        sidebarPanel.setBackground(new Color(30, 41, 59));

        contentPanel = new JPanel();
        contentPanel.setBackground(new Color(15, 23, 42));
        contentPanel.setLayout(new BorderLayout());

        add(headerPanel, BorderLayout.NORTH);
        add(sidebarPanel, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }
}