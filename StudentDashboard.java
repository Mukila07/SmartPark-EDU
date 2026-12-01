package student;

import booking.BookParkingFrame;
import booking.BookingHistoryFrame;
import login.LoginFrame;
import model.Booking;
import model.User;
import service.BookingService;
import ui.ProfileFrame;
import utils.RoundedButton;
import utils.Theme;
import utils.components.DashboardCard;
import utils.components.SidebarPanel;
import vehicle.FindVehicleFrame;

import javax.swing.*;
import java.awt.*;

public class StudentDashboard extends JFrame {

    private User currentUser;
    private BookingService bookingService = new BookingService();

    private JLabel lblWelcome;
    private JLabel lblSubtitle;
    private JLabel lblStudentInfo;

    private DashboardCard cardAvailable;
    private DashboardCard cardOccupied;
    private DashboardCard cardTotal;
    private DashboardCard cardToday;

    private JPanel activeBookingPanel;
    private JLabel lblActiveDetails;
    private JButton btnCancelActive;

    public StudentDashboard() {
        this(null);
    }

    public StudentDashboard(User user) {
        if (user == null) {
            // Fallback default student if launched standalone
            this.currentUser = bookingService.getUserById(1);
            if (this.currentUser == null) {
                this.currentUser = new User(1, "Alex Johnson", "student1", "Student", "CSE", "9876543210", "student@smartpark.edu", "student123");
            }
        } else {
            this.currentUser = user;
        }

        setTitle("SmartPark EDU - " + currentUser.getRole() + " Dashboard");
        setSize(1200, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(Theme.BACKGROUND);

        initUI();
        refreshData();

        setVisible(true);
    }

    private void initUI() {
        // ===========================
        // 1. Sidebar
        // ===========================
        SidebarPanel sidebar = new SidebarPanel(currentUser.getRole());
        sidebar.setBounds(0, 0, 240, 720);
        add(sidebar);

        // Sidebar Actions
        sidebar.btnDashboard.addActionListener(e -> refreshData());
        sidebar.btnBookParking.addActionListener(e -> openBookParking());
        sidebar.btnFindVehicle.addActionListener(e -> new FindVehicleFrame());
        sidebar.btnBookingHistory.addActionListener(e -> new BookingHistoryFrame(currentUser, this::refreshData));

        sidebar.btnProfile.addActionListener(e -> new ProfileFrame(currentUser, this::refreshData));

        sidebar.btnNotifications.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "🔔 System Notifications:\n1. Your parking bay is reserved upon booking.\n2. Vehicle check-in requires showing booking ID.",
                    "Notifications",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        sidebar.btnReports.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "Campus Parking Occupancy:\nTotal Slots: " + bookingService.getTotalSlotsCount()
                            + "\nAvailable: " + bookingService.getAvailableSlotsCount()
                            + "\nOccupied: " + bookingService.getOccupiedSlotsCount(),
                    "Occupancy Status",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        sidebar.btnSettings.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "Account Settings:\nChange password via IT Administration.\nTheme: Dark (Active)",
                    "Settings",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        sidebar.btnLogout.addActionListener(e -> performLogout());

        // ===========================
        // 2. Welcome & Student Details
        // ===========================
        lblWelcome = new JLabel("Welcome, " + currentUser.getName() + " 👋");
        lblWelcome.setBounds(270, 20, 500, 36);
        lblWelcome.setForeground(Theme.WHITE);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 26));
        add(lblWelcome);

        lblSubtitle = new JLabel(currentUser.getRole() + " Parking Portal | Register ID: " + currentUser.getRegisterNo());
        lblSubtitle.setBounds(270, 56, 500, 22);
        lblSubtitle.setForeground(Theme.PRIMARY);
        lblSubtitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        add(lblSubtitle);

        lblStudentInfo = new JLabel("Department: " + currentUser.getDepartment() + " | Contact: " + currentUser.getPhone());
        lblStudentInfo.setBounds(270, 78, 500, 20);
        lblStudentInfo.setForeground(Theme.GRAY);
        lblStudentInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        add(lblStudentInfo);

        // Refresh Button top right
        JButton btnRefresh = new JButton("🔄 Refresh");
        btnRefresh.setBounds(1030, 25, 120, 38);
        btnRefresh.setBackground(Theme.CARD);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> refreshData());
        add(btnRefresh);

        // ===========================
        // 3. Four Live Dashboard Cards
        // ===========================
        cardAvailable = new DashboardCard("🟢 Available Slots", "0", Theme.SUCCESS);
        cardAvailable.setBounds(270, 115, 200, 110);
        add(cardAvailable);

        cardOccupied = new DashboardCard("🔴 Occupied Slots", "0", Theme.DANGER);
        cardOccupied.setBounds(490, 115, 200, 110);
        add(cardOccupied);

        cardTotal = new DashboardCard("🅿 Total Slots", "0", Theme.AVAILABLE);
        cardTotal.setBounds(710, 115, 200, 110);
        add(cardTotal);

        cardToday = new DashboardCard("📋 Today's Bookings", "0", Theme.PRIMARY);
        cardToday.setBounds(930, 115, 200, 110);
        add(cardToday);

        // ===========================
        // 4. Active Booking Section
        // ===========================
        JLabel lblActiveTitle = new JLabel("My Active Parking Booking");
        lblActiveTitle.setBounds(270, 245, 300, 28);
        lblActiveTitle.setForeground(Theme.WHITE);
        lblActiveTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblActiveTitle);

        activeBookingPanel = new JPanel();
        activeBookingPanel.setBounds(270, 280, 860, 130);
        activeBookingPanel.setBackground(Theme.PANEL);
        activeBookingPanel.setLayout(null);
        activeBookingPanel.setBorder(BorderFactory.createLineBorder(new Color(0x32, 0x32, 0x42), 1));

        lblActiveDetails = new JLabel("Checking active booking status...", SwingConstants.LEFT);
        lblActiveDetails.setBounds(25, 15, 600, 95);
        lblActiveDetails.setForeground(Theme.WHITE);
        lblActiveDetails.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        activeBookingPanel.add(lblActiveDetails);

        btnCancelActive = new RoundedButton("Cancel Booking", Theme.DANGER, Theme.DANGER.darker(), Color.WHITE);
        btnCancelActive.setBounds(660, 42, 170, 42);
        btnCancelActive.setVisible(false);
        btnCancelActive.addActionListener(e -> cancelActiveBooking());
        activeBookingPanel.add(btnCancelActive);

        add(activeBookingPanel);

        // ===========================
        // 5. Quick Actions Section
        // ===========================
        JLabel quick = new JLabel("Quick Actions");
        quick.setBounds(270, 435, 250, 28);
        quick.setForeground(Theme.WHITE);
        quick.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(quick);

        RoundedButton btnBook = new RoundedButton("🚗 Book Parking", Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.BLACK);
        btnBook.setBounds(270, 475, 200, 48);
        btnBook.addActionListener(e -> openBookParking());
        add(btnBook);

        RoundedButton btnFind = new RoundedButton("🔍 Find Vehicle", new Color(0x25, 0x25, 0x32), Theme.CARD_HOVER, Color.WHITE);
        btnFind.setBounds(490, 475, 200, 48);
        btnFind.addActionListener(e -> new FindVehicleFrame());
        add(btnFind);

        RoundedButton btnHistory = new RoundedButton("📋 My Bookings", new Color(0x25, 0x25, 0x32), Theme.CARD_HOVER, Color.WHITE);
        btnHistory.setBounds(710, 475, 200, 48);
        btnHistory.addActionListener(e -> new BookingHistoryFrame(currentUser, this::refreshData));
        add(btnHistory);
    }

    private void openBookParking() {
        new BookParkingFrame(currentUser, this::refreshData);
    }

    private void cancelActiveBooking() {
        Booking active = bookingService.getActiveBookingForUser(currentUser.getUserId());
        if (active == null) {
            JOptionPane.showMessageDialog(this, "No active booking found to cancel.");
            refreshData();
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel your booking #" + active.getBookingId() + " for Slot " + active.getSlot() + "?\nThe slot will be released immediately.",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            boolean success = bookingService.cancelBooking(active.getBookingId());
            if (success) {
                JOptionPane.showMessageDialog(this, "Booking cancelled successfully. Slot " + active.getSlot() + " is now available.", "Cancellation Successful", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Unable to cancel booking.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refreshData() {
        // Refresh logged-in user details from DB
        User freshUser = bookingService.getUserById(currentUser.getUserId());
        if (freshUser != null) {
            currentUser = freshUser;
            lblWelcome.setText("Welcome, " + currentUser.getName() + " 👋");
            lblSubtitle.setText(currentUser.getRole() + " Parking Portal | Register ID: " + currentUser.getRegisterNo());
            lblStudentInfo.setText("Department: " + currentUser.getDepartment() + " | Contact: " + currentUser.getPhone());
        }

        // Query live database counts
        int totalSlots = bookingService.getTotalSlotsCount();
        int availableSlots = bookingService.getAvailableSlotsCount();
        int occupiedSlots = bookingService.getOccupiedSlotsCount();
        int todayBookings = bookingService.getTodayBookingsCount();

        cardAvailable.setValue(String.valueOf(availableSlots));
        cardOccupied.setValue(String.valueOf(occupiedSlots));
        cardTotal.setValue(String.valueOf(totalSlots));
        cardToday.setValue(String.valueOf(todayBookings));

        // Query student's active booking
        Booking active = bookingService.getActiveBookingForUser(currentUser.getUserId());
        if (active != null) {
            String html = "<html><body style='color:#FFFFFF;'>"
                    + "<p><b style='color:#FFB000; font-size:16px;'>Active Booking Found!</b> &nbsp;&nbsp;[ID: " + active.getBookingId() + "]</p>"
                    + "<p><b>Slot:</b> <span style='color:#22C55E; font-size:16px;'>" + active.getSlot() + "</span> (" + active.getZone() + ")"
                    + " &nbsp;|&nbsp; <b>Vehicle:</b> " + active.getVehicleNumber() + " (" + active.getVehicleType() + ")</p>"
                    + "<p><b>Time:</b> " + active.getBookingDate() + " " + active.getBookingTime()
                    + " &nbsp;|&nbsp; <b>Status:</b> <span style='color:#FFB000;'>" + active.getStatus() + "</span></p>"
                    + "</body></html>";
            lblActiveDetails.setText(html);
            btnCancelActive.setVisible(true);
        } else {
            String html = "<html><body style='color:#A1A1AA;'>"
                    + "<p style='font-size:15px; color:#FFFFFF;'><b>No Active Booking</b></p>"
                    + "<p>You do not currently have any active vehicle parking reservations.</p>"
                    + "<p>Click <b>'Book Parking'</b> below to reserve an available slot.</p>"
                    + "</body></html>";
            lblActiveDetails.setText(html);
            btnCancelActive.setVisible(false);
        }

        repaint();
    }

    private void performLogout() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Do you want to logout from SmartPark EDU?",
                "Logout Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentDashboard());
    }
}
