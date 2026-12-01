package booking;

import model.Booking;
import model.User;
import service.BookingService;
import utils.BookingGenerator;
import utils.RoundedButton;
import utils.RoundedTextField;
import utils.Theme;
import utils.components.ParkingGrid;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class BookParkingFrame extends JFrame {

    private User currentUser;
    private Runnable onBookingSuccessCallback;
    private BookingService bookingService = new BookingService();

    private RoundedTextField txtVehicle;
    private JComboBox<String> cmbVehicleType;
    private JComboBox<String> cmbDepartment;
    private JComboBox<String> cmbZone;
    private JLabel lblSelectedSlot;
    private ParkingGrid parkingGrid;
    private String selectedSlotNumber = null;

    public BookParkingFrame() {
        this(null, null);
    }

    public BookParkingFrame(User user, Runnable onSuccess) {
        this.currentUser = user;
        this.onBookingSuccessCallback = onSuccess;

        setTitle("SmartPark EDU - Book Parking Slot");
        setSize(980, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(20, 20));

        initUI();

        setVisible(true);
    }

    private void initUI() {
        // ===========================
        // Top Header
        // ===========================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Theme.PANEL);
        headerPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel title = new JLabel("🚗 Reserve a Parking Slot");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Theme.PRIMARY);

        JLabel subtitle = new JLabel(currentUser != null ? "Booking for: " + currentUser.getName() + " (" + currentUser.getRegisterNo() + ")" : "Student Parking");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Theme.GRAY);

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(subtitle, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ===========================
        // Center: Form (Left) + Parking Grid (Right)
        // ===========================
        JPanel centerPanel = new JPanel(new BorderLayout(20, 20));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(10, 24, 20, 24));

        // Left Form Panel
        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBackground(Theme.PANEL);
        formCard.setPreferredSize(new Dimension(340, 500));
        formCard.setBorder(new EmptyBorder(20, 20, 20, 20));

        // 1. Vehicle Number
        formCard.add(createFieldLabel("Vehicle Number *"));
        txtVehicle = new RoundedTextField();
        txtVehicle.setPlaceholder("e.g. TN67AB1234");
        txtVehicle.setMaximumSize(new Dimension(300, 40));
        txtVehicle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(txtVehicle);
        formCard.add(Box.createVerticalStrut(14));

        // 2. Vehicle Type
        formCard.add(createFieldLabel("Vehicle Type *"));
        String[] vehicleTypes = {"Bike", "Car"};
        cmbVehicleType = new JComboBox<>(vehicleTypes);
        styleCombo(cmbVehicleType);
        cmbVehicleType.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(cmbVehicleType);
        formCard.add(Box.createVerticalStrut(14));

        // 3. Department
        formCard.add(createFieldLabel("Department *"));
        String[] departments = {"CSBS", "CSE", "IT", "ECE", "EEE", "MECH", "CIVIL"};
        cmbDepartment = new JComboBox<>(departments);
        if (currentUser != null && currentUser.getDepartment() != null) {
            for (String dept : departments) {
                if (dept.equalsIgnoreCase(currentUser.getDepartment())) {
                    cmbDepartment.setSelectedItem(dept);
                    break;
                }
            }
        }
        styleCombo(cmbDepartment);
        cmbDepartment.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(cmbDepartment);
        formCard.add(Box.createVerticalStrut(14));

        // 4. Zone
        formCard.add(createFieldLabel("Parking Zone *"));
        String[] zones = {"Zone A", "Zone B", "Zone C"};
        cmbZone = new JComboBox<>(zones);
        styleCombo(cmbZone);
        cmbZone.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbZone.addActionListener(e -> {
            String selectedZone = (String) cmbZone.getSelectedItem();
            selectedSlotNumber = null;
            lblSelectedSlot.setText("Selected Slot: None");
            parkingGrid.loadZoneSlots(selectedZone);
        });
        formCard.add(cmbZone);
        formCard.add(Box.createVerticalStrut(18));

        // 5. Selected Slot Display
        lblSelectedSlot = new JLabel("Selected Slot: None", SwingConstants.CENTER);
        lblSelectedSlot.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSelectedSlot.setForeground(Theme.PRIMARY);
        lblSelectedSlot.setOpaque(true);
        lblSelectedSlot.setBackground(Theme.CARD);
        lblSelectedSlot.setBorder(BorderFactory.createLineBorder(new Color(0x32, 0x32, 0x42), 1));
        lblSelectedSlot.setMaximumSize(new Dimension(300, 45));
        lblSelectedSlot.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(lblSelectedSlot);
        formCard.add(Box.createVerticalStrut(20));

        // 6. Confirm Booking Button
        RoundedButton btnBook = new RoundedButton("CONFIRM BOOKING", Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.BLACK);
        btnBook.setMaximumSize(new Dimension(300, 48));
        btnBook.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnBook.addActionListener(e -> handleBooking());
        formCard.add(btnBook);

        centerPanel.add(formCard, BorderLayout.WEST);

        // Right Parking Grid Panel
        JPanel gridWrapper = new JPanel(new BorderLayout(10, 10));
        gridWrapper.setBackground(Theme.PANEL);
        gridWrapper.setBorder(new EmptyBorder(16, 20, 16, 20));

        // Grid Legend Header
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        legendPanel.setOpaque(false);
        legendPanel.add(createLegendItem("🟢 Available", Theme.SUCCESS));
        legendPanel.add(createLegendItem("🟡 Selected", Theme.PRIMARY));
        legendPanel.add(createLegendItem("🔴 Occupied", Theme.DANGER));

        JLabel gridTitle = new JLabel("Click a Green Slot to Select:");
        gridTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        gridTitle.setForeground(Theme.WHITE);

        JPanel gridHeader = new JPanel(new BorderLayout());
        gridHeader.setOpaque(false);
        gridHeader.add(gridTitle, BorderLayout.WEST);
        gridHeader.add(legendPanel, BorderLayout.EAST);
        gridWrapper.add(gridHeader, BorderLayout.NORTH);

        parkingGrid = new ParkingGrid("Zone A", slot -> {
            selectedSlotNumber = slot;
            if (slot != null) {
                lblSelectedSlot.setText("Selected Slot: " + slot);
            } else {
                lblSelectedSlot.setText("Selected Slot: None");
            }
        });

        gridWrapper.add(parkingGrid, BorderLayout.CENTER);
        centerPanel.add(gridWrapper, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JLabel createFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(Theme.WHITE);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setMaximumSize(new Dimension(300, 40));
        combo.setBackground(new Color(0x18, 0x18, 0x22));
        combo.setForeground(Color.WHITE);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    private JPanel createLegendItem(String text, Color color) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(Theme.GRAY);
        p.add(l);
        return p;
    }

    private void handleBooking() {
        String vehicleNum = txtVehicle.getText().trim();
        String vehicleType = (String) cmbVehicleType.getSelectedItem();
        String department = (String) cmbDepartment.getSelectedItem();
        String zone = (String) cmbZone.getSelectedItem();

        // 1. Validations
        if (vehicleNum.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Vehicle Number.", "Input Required", JOptionPane.WARNING_MESSAGE);
            txtVehicle.requestFocus();
            return;
        }

        if (selectedSlotNumber == null || selectedSlotNumber.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select an available (Green) parking slot from the grid.", "Slot Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Prepare Booking Object
        Booking booking = new Booking();
        booking.setBookingId(BookingGenerator.generateBookingId());
        booking.setVehicleNumber(vehicleNum);
        booking.setVehicleType(vehicleType);
        booking.setDepartment(department);
        booking.setZone(zone);
        booking.setSlot(selectedSlotNumber);
        booking.setBookingDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        booking.setBookingTime(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        booking.setStatus("Booked");

        if (currentUser != null) {
            booking.setUserId(currentUser.getUserId());
            booking.setStudentName(currentUser.getName());
        }

        // 3. Execute Booking via Service (Atomic DB transaction with checks)
        String result = bookingService.bookParking(booking);

        if ("SUCCESS".equals(result)) {
            String msg = "<html><body style='width:320px; font-family: Segoe UI;'>"
                    + "<h2 style='color:#22C55E; margin-bottom:5px;'>🎉 Booking Confirmed!</h2>"
                    + "<p><b>Booking ID:</b> " + booking.getBookingId() + "</p>"
                    + "<p><b>Vehicle:</b> " + booking.getVehicleNumber() + " (" + booking.getVehicleType() + ")</p>"
                    + "<p><b>Zone:</b> " + booking.getZone() + " &nbsp;|&nbsp; <b>Slot:</b> <font color='#FFB000'>" + booking.getSlot() + "</font></p>"
                    + "<p><b>Date & Time:</b> " + booking.getBookingDate() + " " + booking.getBookingTime() + "</p>"
                    + "<hr/>"
                    + "<p style='color:#A1A1AA; font-size:12px;'>The slot is now occupied in MySQL. Please park only in your assigned bay.</p>"
                    + "</body></html>";

            JOptionPane.showMessageDialog(this, msg, "Booking Successful", JOptionPane.INFORMATION_MESSAGE);

            // Notify parent dashboard to refresh
            if (onBookingSuccessCallback != null) {
                onBookingSuccessCallback.run();
            }

            dispose();
        } else {
            JOptionPane.showMessageDialog(this, result, "Booking Denied", JOptionPane.ERROR_MESSAGE);
            // Reload grid slots to show updated occupancy
            parkingGrid.loadZoneSlots(zone);
            selectedSlotNumber = null;
            lblSelectedSlot.setText("Selected Slot: None");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BookParkingFrame());
    }
}
