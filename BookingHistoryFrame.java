package booking;

import model.Booking;
import model.User;
import service.BookingService;
import utils.RoundedButton;
import utils.RoundedTextField;
import utils.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BookingHistoryFrame extends JFrame {

    private User currentUser;
    private Runnable onDataChangedCallback;
    private BookingService bookingService = new BookingService();

    private JTable table;
    private DefaultTableModel model;
    private RoundedTextField txtSearch;
    private JButton btnRefresh;
    private RoundedButton btnCancelBooking;
    private List<Booking> currentBookingList = new ArrayList<>();

    public BookingHistoryFrame() {
        this(null, null);
    }

    public BookingHistoryFrame(User user, Runnable onDataChanged) {
        this.currentUser = user;
        this.onDataChangedCallback = onDataChanged;

        setTitle("SmartPark EDU - Booking History");
        setSize(1100, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(15, 15));

        initUI();
        loadBookings();

        setVisible(true);
    }

    private void initUI() {
        // ===========================
        // Top Toolbar Header
        // ===========================
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Theme.PANEL);
        topPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel title = new JLabel(currentUser != null && !"Admin".equalsIgnoreCase(currentUser.getRole())
                ? "📋 My Parking Bookings"
                : "📋 All College Parking Records");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Theme.PRIMARY);

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightTools.setOpaque(false);

        txtSearch = new RoundedTextField(14);
        txtSearch.setPlaceholder("Filter by vehicle or slot...");
        txtSearch.setPreferredSize(new Dimension(220, 38));

        JButton btnSearch = new JButton("Search");
        btnSearch.setBackground(Theme.CARD);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSearch.setFocusPainted(false);
        btnSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSearch.addActionListener(e -> filterTable(txtSearch.getText().trim()));
        txtSearch.addActionListener(e -> filterTable(txtSearch.getText().trim()));

        btnRefresh = new JButton("🔄 Refresh");
        btnRefresh.setBackground(Theme.CARD);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadBookings();
        });

        rightTools.add(txtSearch);
        rightTools.add(btnSearch);
        rightTools.add(btnRefresh);

        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(rightTools, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // ===========================
        // Center: Dark Table
        // ===========================
        String[] columns = {
                "Booking ID",
                "Vehicle No",
                "Vehicle Type",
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
        table.setRowHeight(34);
        table.setBackground(Theme.PANEL);
        table.setForeground(Color.WHITE);
        table.setSelectionBackground(Theme.CARD_HOVER);
        table.setSelectionForeground(Theme.PRIMARY);
        table.setShowGrid(false);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.CARD);
        header.setForeground(Theme.PRIMARY);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setPreferredSize(new Dimension(header.getWidth(), 38));

        // Center Align Table Cells and Color Status
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(CENTER);

                if (column == 8) { // Status column
                    String status = String.valueOf(value);
                    if ("Booked".equalsIgnoreCase(status) || "Active".equalsIgnoreCase(status)) {
                        c.setForeground(Theme.SUCCESS);
                    } else if ("Cancelled".equalsIgnoreCase(status)) {
                        c.setForeground(Theme.DANGER);
                    } else {
                        c.setForeground(Theme.GRAY);
                    }
                    setFont(new Font("Segoe UI", Font.BOLD, 14));
                } else {
                    c.setForeground(isSelected ? Theme.PRIMARY : Color.WHITE);
                    setFont(new Font("Segoe UI", Font.PLAIN, 14));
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
        scrollPane.getViewport().setBackground(Theme.PANEL);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0x32, 0x32, 0x42), 1));

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setOpaque(false);
        tableWrapper.setBorder(new EmptyBorder(0, 24, 0, 24));
        tableWrapper.add(scrollPane, BorderLayout.CENTER);

        add(tableWrapper, BorderLayout.CENTER);

        // ===========================
        // Bottom Action Bar (Cancel Booking)
        // ===========================
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        bottomBar.setBackground(Theme.PANEL);
        bottomBar.setBorder(new EmptyBorder(4, 24, 8, 24));

        btnCancelBooking = new RoundedButton("❌ CANCEL SELECTED BOOKING", Theme.DANGER, Theme.DANGER.darker(), Color.WHITE);
        btnCancelBooking.setPreferredSize(new Dimension(240, 42));
        btnCancelBooking.addActionListener(e -> cancelSelectedBooking());
        bottomBar.add(btnCancelBooking);

        add(bottomBar, BorderLayout.SOUTH);
    }

    private void loadBookings() {
        if (currentUser != null && !"Admin".equalsIgnoreCase(currentUser.getRole())) {
            // Student sees only their private bookings
            currentBookingList = bookingService.getBookingsByStudent(currentUser.getUserId());
        } else {
            // Admin or standalone sees all bookings
            currentBookingList = bookingService.getAllBookings();
        }

        populateTable(currentBookingList);
    }

    private void populateTable(List<Booking> bookings) {
        model.setRowCount(0);
        for (Booking b : bookings) {
            model.addRow(new Object[]{
                    b.getBookingId(),
                    b.getVehicleNumber(),
                    b.getVehicleType(),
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
            populateTable(currentBookingList);
            return;
        }

        String q = query.trim().toLowerCase();
        List<Booking> filtered = new ArrayList<>();
        for (Booking b : currentBookingList) {
            if ((b.getVehicleNumber() != null && b.getVehicleNumber().toLowerCase().contains(q)) ||
                    (b.getSlot() != null && b.getSlot().toLowerCase().contains(q)) ||
                    (b.getBookingId() != null && b.getBookingId().toLowerCase().contains(q)) ||
                    (b.getStatus() != null && b.getStatus().toLowerCase().contains(q))) {
                filtered.add(b);
            }
        }
        populateTable(filtered);
    }

    private void cancelSelectedBooking() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please click on a booking record in the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String bookingId = (String) model.getValueAt(selectedRow, 0);
        String slotNumber = (String) model.getValueAt(selectedRow, 5);
        String currentStatus = (String) model.getValueAt(selectedRow, 8);

        if ("Cancelled".equalsIgnoreCase(currentStatus) || "Completed".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this, "This booking is already marked as " + currentStatus + ".", "Action Not Allowed", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel booking #" + bookingId + " (Slot " + slotNumber + ")?\nThe slot will immediately become Available for others.",
                "Confirm Booking Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            boolean success = bookingService.cancelBooking(bookingId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Booking #" + bookingId + " has been cancelled. Slot " + slotNumber + " is now Available.", "Cancellation Success", JOptionPane.INFORMATION_MESSAGE);
                loadBookings();

                if (onDataChangedCallback != null) {
                    onDataChangedCallback.run();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Failed to cancel booking in database.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BookingHistoryFrame());
    }
}
