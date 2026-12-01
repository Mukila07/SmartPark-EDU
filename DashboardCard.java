package utils.components;

import utils.Theme;

import javax.swing.*;
import java.awt.*;

public class DashboardCard extends JPanel {

    private JLabel lblTitle;
    private JLabel lblValue;
    private Color accentColor = Theme.PRIMARY;

    public DashboardCard(String title, String value) {
        this(title, value, Theme.PRIMARY);
    }

    public DashboardCard(String title, String value, Color accent) {
        this.accentColor = accent;
        setLayout(null);
        setBackground(Theme.CARD);
        setBounds(0, 0, 220, 120);

        lblTitle = new JLabel(title);
        lblTitle.setForeground(Theme.GRAY);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setBounds(18, 14, 190, 22);
        add(lblTitle);

        lblValue = new JLabel(value);
        lblValue.setForeground(accentColor);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblValue.setBounds(18, 42, 190, 48);
        add(lblValue);
    }

    public void setValue(String value) {
        lblValue.setText(value);
        repaint();
    }

    public void setAccentColor(Color color) {
        this.accentColor = color;
        lblValue.setForeground(color);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fill card background
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

        // Left accent bar
        g2.setColor(accentColor);
        g2.fillRoundRect(0, 0, 6, getHeight(), 6, 6);

        // Border
        g2.setColor(new Color(0x32, 0x32, 0x42));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);

        super.paintComponent(g);
        g2.dispose();
    }
}
