package utils.components;

import utils.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class SidebarPanel extends JPanel {

    public JButton btnDashboard;
    public JButton btnBookParking;
    public JButton btnFindVehicle;
    public JButton btnBookingHistory;
    public JButton btnProfile;
    public JButton btnNotifications;
    public JButton btnReports;
    public JButton btnSettings;
    public JButton btnLogout;

    public SidebarPanel() {
        this("Student");
    }

    public SidebarPanel(String roleTitle) {
        setPreferredSize(new Dimension(240, 700));
        setBackground(Theme.PANEL);
        setLayout(new BorderLayout());

        // Header brand
        JPanel brandPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(25, 20, 20, 20));

        JLabel logo = new JLabel("🚗 SmartPark EDU", SwingConstants.LEFT);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Theme.PRIMARY);

        JLabel subtitle = new JLabel(roleTitle.toUpperCase() + " PORTAL", SwingConstants.LEFT);
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        subtitle.setForeground(Theme.GRAY);

        brandPanel.add(logo);
        brandPanel.add(subtitle);
        add(brandPanel, BorderLayout.NORTH);

        // Menu List
        JPanel menuPanel = new JPanel();
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new GridLayout(9, 1, 0, 8));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 20, 15));

        btnDashboard = createButton("🏠 Dashboard");
        btnBookParking = createButton("🚗 Book Parking");
        btnFindVehicle = createButton("🔍 Find Vehicle");
        btnBookingHistory = createButton("📋 Booking History");
        btnProfile = createButton("👤 Profile");
        btnNotifications = createButton("🔔 Notifications");
        btnReports = createButton("📊 Reports");
        btnSettings = createButton("⚙ Settings");
        btnLogout = createButton("🚪 Logout");

        menuPanel.add(btnDashboard);
        menuPanel.add(btnBookParking);
        menuPanel.add(btnFindVehicle);
        menuPanel.add(btnBookingHistory);
        menuPanel.add(btnProfile);
        menuPanel.add(btnNotifications);
        menuPanel.add(btnReports);
        menuPanel.add(btnSettings);
        menuPanel.add(btnLogout);

        add(menuPanel, BorderLayout.CENTER);

        JLabel footer = new JLabel("SmartPark EDU v2.0", SwingConstants.CENTER);
        footer.setForeground(Theme.GRAY);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 10, 15, 10));

        add(footer, BorderLayout.SOUTH);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(0x25, 0x25, 0x32));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(Theme.CARD_HOVER);
                button.setForeground(Theme.PRIMARY);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(new Color(0x25, 0x25, 0x32));
                button.setForeground(Color.WHITE);
            }
        });

        return button;
    }

    public void onDashboard(ActionListener e) {
        btnDashboard.addActionListener(e);
    }

    public void onBookParking(ActionListener e) {
        btnBookParking.addActionListener(e);
    }

    public void onFindVehicle(ActionListener e) {
        btnFindVehicle.addActionListener(e);
    }

    public void onBookingHistory(ActionListener e) {
        btnBookingHistory.addActionListener(e);
    }

    public void onLogout(ActionListener e) {
        btnLogout.addActionListener(e);
    }
}
