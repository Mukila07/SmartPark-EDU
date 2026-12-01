package admin;

import booking.BookingHistoryFrame;
import login.LoginFrame;
import model.Booking;
import model.User;
import service.BookingService;
import ui.ProfileFrame;
import utils.RoundedButton;
import utils.RoundedTextField;
import utils.Theme;
import utils.components.DashboardCard;
import utils.components.SidebarPanel;
import vehicle.FindVehicleFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboard extends JFrame {

    private User currentUser;
    private BookingService bookingService = new BookingService();

    private DashboardCard cardTotalSlots;
    private DashboardCard cardAvailable;
    private DashboardCard cardOccupied;
    private DashboardCard cardTotalBookings;
    private DashboardCard cardActiveBookings;
    private DashboardCard cardTotalStudents;

    private JTable table;
    private DefaultTableModel model;
    private RoundedTextField txtSearch;
    private List<Booking> allBookings = new ArrayList<>();

    public AdminDashboard() {
        this(null);
    }

    public AdminDashboard(User user) {
        if (user == null) {
            this.currentUser = new User(2, "System Administrator", "admin", "Admin", "IT Admin", "9876543211", "admin@smartpark.edu", "admin123");
        } else {
            this.currentUser = user;
        }

        setTitle("SmartPark EDU - Administrator Control Portal");
        setSize(1320, 800);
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
        SidebarPanel sidebar = new SidebarPanel("Admin");
        sidebar.setBounds(0, 0, 240, 800);
        add(sidebar);

        sidebar.btnDashboard.addActionListener(e -> refreshData());
        sidebar.btnBookParking.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Admin override: Opening booking window...", "Admin Book Parking", JOptionPane.INFORMATION_MESSAGE);
            new booking.BookParkingFrame(currentUser, this::refreshData);
        });
        sidebar.btnFindVehicle.addActionListener(e -> new FindVehicleFrame());
        sidebar.btnBookingHistory.addActionListener(e -> new BookingHistoryFrame(currentUser, this::refreshData));
        sidebar.btnProfile.addActionListener(e -> new ProfileFrame(currentUser, this::refreshData));

        sidebar.btnReports.addActionListener(e -> showSystemReportDialog());
        sidebar.btnNotifications.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "System Alert: All parking slots and database connections are operational.", "Admin Notifications", JOptionPane.INFORMATION_MESSAGE);
        });
        sidebar.btnSettings.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "System Configuration:\nDatabase: smartparkedu\nHost: localhost:3306\nStatus: Online", "Settings", JOptionPane.INFORMATION_MESSAGE);
        });
        sidebar.btnLogout.addActionListener(e -> performLogout());

        // ===========================
        // 2. Header
        // ===========================
        JLabel lblTitle = new JLabel("System Administration Dashboard");
        lblTitle.setBounds(270, 20, 500, 32);
        lblTitle.setForeground(Theme.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        add(lblTitle);

        JLabel lblSub = new JLabel("Logged in as: " + currentUser.getName() + " (Full System Privileges)");
        lblSub.setBounds(270, 52, 500, 20);
        lblSub.setForeground(Theme.PRIMARY);
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 13));
        add(lblSub);

        JButton btnRefresh = new JButton("🔄 Refresh Data");
        btnRefresh.setBounds(1140, 22, 140, 38);
        btnRefresh.setBackground(Theme.CARD);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> refreshData());
        add(btnRefresh);

        // ===========================
        // 3. Six Live Metric Cards
        // ===========================
        cardTotalSlots = new DashboardCard("🅿 Total Slots", "0", Theme.AVAILABLE);
        cardTotalSlots.setBounds(270, 85, 160, 95);
        add(cardTotalSlots);

        cardAvailable = new DashboardCard("🟢 Available", "0", Theme.SUCCESS);
        cardAvailable.setBounds(445, 85, 160, 95);
        add(cardAvailable);

        cardOccupied = new DashboardCard("🔴 Occupied", "0", Theme.DANGER);
        cardOccupied.setBounds(620, 85, 160, 95);
        add(cardOccupied);

        cardTotalBookings = new DashboardCard("📋 Total Bookings", "0", Theme.PRIMARY);
        cardTotalBookings.setBounds(795, 85, 160, 95);
        add(cardTotalBookings);

        cardActiveBookings = new DashboardCard("⚡ Active Now", "0", Theme.SUCCESS);
        cardActiveBookings.setBounds(970, 85, 150, 95);
        add(cardActiveBookings);

        cardTotalStudents = new DashboardCard("👥 Students", "0", new Color(0x8B, 0x5C, 0xF6));
        cardTotalStudents.setBounds(1135, 85, 145, 95);
        add(cardTotalStudents);

        // ===========================
        // 4. All Bookings Table
        // ===========================
        JLabel tableTitle = new JLabel("All College Booking Records (Live MySQL)");
        tableTitle.setBounds(270, 195, 400, 25);
        tableTitle.setForeground(Theme.WHITE);
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        add(tableTitle);

        txtSearch = new RoundedTextField(14);
        txtSearch.setPlaceholder("Filter by vehicle, slot, or student...");
        txtSearch.setBounds(860, 190, 260, 36);
        txtSearch.addActionListener(e -> filterTable(txtSearch.getText().trim()));
        add(txtSearch);

        JButton btnFilter = new JButton("Filter");
        btnFilter.setBounds(1130, 190, 85, 36);
        btnFilter.setBackground(Theme.CARD);
        btnFilter.setForeground(Color.WHITE);
        btnFilter.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnFilter.setFocusPainted(false);
        btnFilter.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnFilter.addActionListener(e -> filterTable(txtSearch.getText().trim()));
        add(btnFilter);

        JButton btnClear = new JButton("Clear");
        btnClear.setBounds(1225, 190, 75, 36);
        btnClear.setBackground(Theme.CARD);
        btnClear.setForeground(Color.WHITE);
        btnClear.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnClear.setFocusPainted(false);
        btnClear.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClear.addActionListener(e -> {
            txtSearch.setText("");
            filterTable("");
        });
        add(btnClear);

        String[] columns = {
                "Booking ID",
                "Vehicle No",
                "Type",
                "Student / Owner",
                "Department",
                "Zone",
                "Slot",
                "Date",
                "Time",
                "Status"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(32);
        table.setBackground(Theme.PANEL);
        table.setForeground(Color.WHITE);
        table.setSelectionBackground(Theme.CARD_HOVER);
        table.setSelectionForeground(Theme.PRIMARY);
        table.setShowGrid(false);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.CARD);
        header.setForeground(Theme.PRIMARY);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 36));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(CENTER);

                if (column == 9) { // Status column
                    String status = String.valueOf(value);
                    if ("Booked".equalsIgnoreCase(status) || "Active".equalsIgnoreCase(status)) {
                        c.setForeground(Theme.SUCCESS);
                    } else if ("Cancelled".equalsIgnoreCase(status)) {
                        c.setForeground(Theme.DANGER);
                    } else {
                        c.setForeground(Theme.GRAY);
                    }
                    setFont(new Font("Segoe UI", Font.BOLD, 13));
                } else {
                    c.setForeground(isSelected ? Theme.PRIMARY : Color.WHITE);
                    setFont(new Font("Segoe UI", Font.PLAIN, 13));
                }

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Theme.PANEL : Theme.CARD);
                }
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(270, 235, 1030, 440);
        scrollPane.getViewport().setBackground(Theme.PANEL);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0x32, 0x32, 0x42), 1));
        add(scrollPane);

        // Bottom Admin Actions
        RoundedButton btnAdminCancel = new RoundedButton("❌ ADMIN CANCEL BOOKING", Theme.DANGER, Theme.DANGER.darker(), Color.WHITE);
        btnAdminCancel.setBounds(1040, 690, 260, 42);
        btnAdminCancel.addActionListener(e -> cancelSelectedBooking());
        add(btnAdminCancel);

        RoundedButton btnFindVehicle = new RoundedButton("🔍 LOCATE VEHICLE", Theme.CARD, Theme.CARD_HOVER, Color.WHITE);
        btnFindVehicle.setBounds(760, 690, 260, 42);
        btnFindVehicle.addActionListener(e -> new FindVehicleFrame());
        add(btnFindVehicle);
    }

    public void refreshData() {
        cardTotalSlots.setValue(String.valueOf(bookingService.getTotalSlotsCount()));
        cardAvailable.setValue(String.valueOf(bookingService.getAvailableSlotsCount()));
        cardOccupied.setValue(String.valueOf(bookingService.getOccupiedSlotsCount()));
        cardTotalBookings.setValue(String.valueOf(bookingService.getTotalBookingsCount()));
        cardActiveBookings.setValue(String.valueOf(bookingService.getActiveBookingsCount()));
        cardTotalStudents.setValue(String.valueOf(bookingService.getTotalStudentsCount()));

        allBookings = bookingService.getAllBookings();
        populateTable(allBookings);
    }

    private void populateTable(List<Booking> bookings) {
        model.setRowCount(0);
        for (Booking b : bookings) {
            model.addRow(new Object[]{
                    b.getBookingId(),
                    b.getVehicleNumber(),
                    b.getVehicleType(),
                    b.getStudentName() != null ? b.getStudentName() : "Student ID: " + b.getUserId(),
                    b.getDepartment(),
                    b.getZone(),
                    b.getSlot(),
                    b.getBookingDate(),
                    b.getBookingTime(),
                    b.getStatus()
            });
        }
    }

    private void filterTable(String query) {
        if (query == null || query.trim().isEmpty()) {
            populateTable(allBookings);
            return;
        }

        String q = query.trim().toLowerCase();
        List<Booking> filtered = new ArrayList<>();
        for (Booking b : allBookings) {
            if ((b.getVehicleNumber() != null && b.getVehicleNumber().toLowerCase().contains(q)) ||
                    (b.getSlot() != null && b.getSlot().toLowerCase().contains(q)) ||
                    (b.getBookingId() != null && b.getBookingId().toLowerCase().contains(q)) ||
                    (b.getStudentName() != null && b.getStudentName().toLowerCase().contains(q)) ||
                    (b.getStatus() != null && b.getStatus().toLowerCase().contains(q))) {
                filtered.add(b);
            }
        }
        populateTable(filtered);
    }

    private void cancelSelectedBooking() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String bookingId = (String) model.getValueAt(selectedRow, 0);
        String slotNumber = (String) model.getValueAt(selectedRow, 6);
        String currentStatus = (String) model.getValueAt(selectedRow, 9);

        if ("Cancelled".equalsIgnoreCase(currentStatus) || "Completed".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this, "This booking is already " + currentStatus + ".", "Action Not Allowed", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "ADMIN CONFIRMATION:\nAre you sure you want to cancel booking #" + bookingId + " for Slot " + slotNumber + "?\nThe slot will be set to Available.",
                "Admin Cancel Booking",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            boolean success = bookingService.cancelBooking(bookingId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Booking #" + bookingId + " cancelled. Slot " + slotNumber + " is now Available.", "Cancellation Success", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to cancel booking.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showSystemReportDialog() {
        int total = bookingService.getTotalSlotsCount();
        int avail = bookingService.getAvailableSlotsCount();
        int occ = bookingService.getOccupiedSlotsCount();
        int totalBk = bookingService.getTotalBookingsCount();
        int activeBk = bookingService.getActiveBookingsCount();
        int students = bookingService.getTotalStudentsCount();

        double occupancyRate = total > 0 ? ((double) occ / total) * 100.0 : 0.0;

        String report = "====================================\n"
                + "  SMARTPARK EDU - SYSTEM ANALYTICS REPORT\n"
                + "====================================\n\n"
                + "  Total Parking Slots:      " + total + "\n"
                + "  Available Slots:          " + avail + "\n"
                + "  Occupied Slots:           " + occ + "\n"
                + "  Occupancy Rate:           " + String.format("%.1f%%", occupancyRate) + "\n\n"
                + "  Total Bookings Recorded:  " + totalBk + "\n"
                + "  Active Bookings Currently:" + activeBk + "\n"
                + "  Registered Students:      " + students + "\n"
                + "====================================";

        JOptionPane.showMessageDialog(this, report, "System Analytics Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private void performLogout() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Do you want to logout from Admin Control Portal?",
                "Logout Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboard());
    }
}
