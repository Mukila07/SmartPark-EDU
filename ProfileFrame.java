package ui;

import model.Booking;
import model.User;
import service.BookingService;
import utils.RoundedButton;
import utils.RoundedTextField;
import utils.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Dedicated Modern Dark Profile Page (matching BookParkingFrame style)
 */
public class ProfileFrame extends JFrame {

    private User currentUser;
    private Runnable onProfileUpdatedCallback;
    private BookingService bookingService = new BookingService();

    // Left Summary Card Labels
    private JLabel lblAvatar;
    private JLabel lblSummaryName;
    private JLabel lblSummaryRole;
    private JLabel lblSummaryReg;
    private JLabel lblSummaryDept;
    private JLabel lblSummaryTotalBookings;
    private JLabel lblSummaryActiveSlot;

    // Right Edit Form Fields
    private RoundedTextField txtName;
    private RoundedTextField txtRegisterNo;
    private JComboBox<String> cmbDepartment;
    private RoundedTextField txtEmail;
    private RoundedTextField txtPhone;
    private RoundedTextField txtVehicleNumber;
    private JComboBox<String> cmbVehicleType;

    public ProfileFrame() {
        this(null, null);
    }

    public ProfileFrame(User user, Runnable onProfileUpdated) {
        if (user == null) {
            this.currentUser = bookingService.getUserById(1);
            if (this.currentUser == null) {
                this.currentUser = new User(1, "Alex Johnson", "student1", "Student", "CSE", "9876543210", "student@smartpark.edu", "student123");
            }
        } else {
            this.currentUser = user;
        }
        this.onProfileUpdatedCallback = onProfileUpdated;

        setTitle("SmartPark EDU - My Profile");
        setSize(980, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(20, 20));

        initUI();
        loadUserData();

        setVisible(true);
    }

    private void initUI() {
        // ===========================
        // Top Header (matches BookParkingFrame)
        // ===========================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Theme.PANEL);
        headerPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel title = new JLabel("👤 My Profile & Vehicle Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Theme.PRIMARY);

        JLabel subtitle = new JLabel("Account ID: " + currentUser.getRegisterNo() + "  |  Role: " + currentUser.getRole());
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Theme.GRAY);

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(subtitle, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ===========================
        // Center Container: Left Summary + Right Edit Card
        // ===========================
        JPanel centerPanel = new JPanel(new BorderLayout(20, 20));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(10, 24, 24, 24));

        // 1. Left Card: Profile Summary
        JPanel summaryCard = new JPanel();
        summaryCard.setLayout(new BoxLayout(summaryCard, BoxLayout.Y_AXIS));
        summaryCard.setBackground(Theme.PANEL);
        summaryCard.setPreferredSize(new Dimension(320, 520));
        summaryCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                new EmptyBorder(24, 22, 24, 22)
        ));

        // Avatar Badge
        String initial = (currentUser.getName() != null && !currentUser.getName().isEmpty())
                ? currentUser.getName().substring(0, 1).toUpperCase()
                : "U";
        lblAvatar = new JLabel(initial, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.PRIMARY);
                g2.fillOval(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
                g2.dispose();
            }
        };
        lblAvatar.setFont(new Font("Segoe UI", Font.BOLD, 34));
        lblAvatar.setForeground(Color.BLACK);
        lblAvatar.setPreferredSize(new Dimension(84, 84));
        lblAvatar.setMaximumSize(new Dimension(84, 84));
        lblAvatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        summaryCard.add(lblAvatar);
        summaryCard.add(Box.createVerticalStrut(14));

        lblSummaryName = new JLabel(currentUser.getName(), SwingConstants.CENTER);
        lblSummaryName.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblSummaryName.setForeground(Theme.WHITE);
        lblSummaryName.setAlignmentX(Component.CENTER_ALIGNMENT);
        summaryCard.add(lblSummaryName);
        summaryCard.add(Box.createVerticalStrut(8));

        lblSummaryRole = new JLabel(" " + currentUser.getRole().toUpperCase() + " ", SwingConstants.CENTER);
        lblSummaryRole.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSummaryRole.setOpaque(true);
        lblSummaryRole.setBackground(Theme.CARD);
        lblSummaryRole.setForeground(Theme.PRIMARY);
        lblSummaryRole.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY, 1),
                new EmptyBorder(4, 12, 4, 12)
        ));
        lblSummaryRole.setAlignmentX(Component.CENTER_ALIGNMENT);
        summaryCard.add(lblSummaryRole);
        summaryCard.add(Box.createVerticalStrut(22));

        // Divider
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER);
        sep.setMaximumSize(new Dimension(280, 2));
        summaryCard.add(sep);
        summaryCard.add(Box.createVerticalStrut(18));

        // Summary Rows
        lblSummaryReg = new JLabel(currentUser.getRegisterNo());
        lblSummaryDept = new JLabel(currentUser.getDepartment());
        lblSummaryTotalBookings = new JLabel("0");
        lblSummaryActiveSlot = new JLabel("None");

        summaryCard.add(createSummaryRow("Register No", lblSummaryReg));
        summaryCard.add(Box.createVerticalStrut(12));
        summaryCard.add(createSummaryRow("Department", lblSummaryDept));
        summaryCard.add(Box.createVerticalStrut(12));
        summaryCard.add(createSummaryRow("Total Bookings", lblSummaryTotalBookings));
        summaryCard.add(Box.createVerticalStrut(12));
        summaryCard.add(createSummaryRow("Active Parking", lblSummaryActiveSlot));
        summaryCard.add(Box.createVerticalGlue());

        centerPanel.add(summaryCard, BorderLayout.WEST);

        // 2. Right Card: Editable Details Form
        JPanel formCard = new JPanel(new BorderLayout(0, 16));
        formCard.setBackground(Theme.PANEL);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                new EmptyBorder(22, 26, 22, 26)
        ));

        JLabel formHeading = new JLabel("Account & Registered Vehicle Information");
        formHeading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        formHeading.setForeground(Theme.WHITE);
        formCard.add(formHeading, BorderLayout.NORTH);

        JPanel fieldsGrid = new JPanel(new GridLayout(7, 2, 18, 12));
        fieldsGrid.setOpaque(false);

        fieldsGrid.add(createFieldLabel("Full Name *"));
        txtName = new RoundedTextField();
        txtName.setPlaceholder("Enter full name");
        fieldsGrid.add(txtName);

        fieldsGrid.add(createFieldLabel("Register No / User ID"));
        txtRegisterNo = new RoundedTextField();
        txtRegisterNo.setEditable(false);
        txtRegisterNo.setForeground(Theme.GRAY);
        fieldsGrid.add(txtRegisterNo);

        fieldsGrid.add(createFieldLabel("Department *"));
        String[] departments = {"CSBS", "CSE", "IT", "ECE", "EEE", "MECH", "CIVIL", "IT Admin"};
        cmbDepartment = new JComboBox<>(departments);
        cmbDepartment.setEditable(true);
        styleCombo(cmbDepartment);
        fieldsGrid.add(cmbDepartment);

        fieldsGrid.add(createFieldLabel("Email Address *"));
        txtEmail = new RoundedTextField();
        txtEmail.setPlaceholder("e.g. name@smartpark.edu");
        fieldsGrid.add(txtEmail);

        fieldsGrid.add(createFieldLabel("Phone Number"));
        txtPhone = new RoundedTextField();
        txtPhone.setPlaceholder("e.g. 9876543210");
        fieldsGrid.add(txtPhone);

        fieldsGrid.add(createFieldLabel("Registered Vehicle No"));
        txtVehicleNumber = new RoundedTextField();
        txtVehicleNumber.setPlaceholder("e.g. TN67AB1234");
        fieldsGrid.add(txtVehicleNumber);

        fieldsGrid.add(createFieldLabel("Vehicle Type"));
        String[] vehicleTypes = {"Bike", "Car"};
        cmbVehicleType = new JComboBox<>(vehicleTypes);
        styleCombo(cmbVehicleType);
        fieldsGrid.add(cmbVehicleType);

        formCard.add(fieldsGrid, BorderLayout.CENTER);

        // Bottom Buttons Row
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        btnRow.setOpaque(false);

        RoundedButton btnClose = new RoundedButton("CLOSE", Theme.CARD, Theme.CARD_HOVER, Theme.WHITE);
        btnClose.setPreferredSize(new Dimension(130, 42));
        btnClose.addActionListener(e -> dispose());

        RoundedButton btnSave = new RoundedButton("💾 SAVE CHANGES", Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.BLACK);
        btnSave.setPreferredSize(new Dimension(200, 42));
        btnSave.addActionListener(e -> handleSaveProfile());

        btnRow.add(btnClose);
        btnRow.add(btnSave);
        formCard.add(btnRow, BorderLayout.SOUTH);

        centerPanel.add(formCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createSummaryRow(String key, JLabel valLabel) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(280, 26));

        JLabel k = new JLabel(key);
        k.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        k.setForeground(Theme.GRAY);

        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        valLabel.setForeground(Theme.WHITE);

        row.add(k, BorderLayout.WEST);
        row.add(valLabel, BorderLayout.EAST);
        return row;
    }

    private JLabel createFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l.setForeground(Theme.WHITE);
        return l;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setBackground(Theme.INPUT_BG);
        combo.setForeground(Color.WHITE);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    private void loadUserData() {
        // Reload fresh details from MySQL
        User dbUser = bookingService.getUserById(currentUser.getUserId());
        if (dbUser != null) {
            currentUser = dbUser;
        }

        txtName.setText(currentUser.getName() != null ? currentUser.getName() : "");
        txtRegisterNo.setText(currentUser.getRegisterNo() != null ? currentUser.getRegisterNo() : "");
        if (currentUser.getDepartment() != null) {
            cmbDepartment.setSelectedItem(currentUser.getDepartment());
        }
        txtEmail.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
        txtPhone.setText(currentUser.getPhone() != null ? currentUser.getPhone() : "");

        // Load registered vehicle info
        String[] vehInfo = bookingService.getUserVehicleInfo(currentUser.getUserId());
        txtVehicleNumber.setText(vehInfo[0] != null ? vehInfo[0] : "");
        cmbVehicleType.setSelectedItem(vehInfo[1] != null ? vehInfo[1] : "Bike");

        // Load live booking summary
        List<Booking> userBookings = bookingService.getBookingsByStudent(currentUser.getUserId());
        lblSummaryTotalBookings.setText(String.valueOf(userBookings.size()));

        Booking active = bookingService.getActiveBookingForUser(currentUser.getUserId());
        if (active != null) {
            lblSummaryActiveSlot.setText(active.getSlot() + " (" + active.getZone() + ")");
            lblSummaryActiveSlot.setForeground(Theme.SUCCESS);
        } else {
            lblSummaryActiveSlot.setText("None");
            lblSummaryActiveSlot.setForeground(Theme.GRAY);
        }

        // Refresh summary labels
        if (currentUser.getName() != null && !currentUser.getName().isEmpty()) {
            lblAvatar.setText(currentUser.getName().substring(0, 1).toUpperCase());
        }
        lblSummaryName.setText(currentUser.getName());
        lblSummaryReg.setText(currentUser.getRegisterNo());
        lblSummaryDept.setText(currentUser.getDepartment());
    }

    private void handleSaveProfile() {
        String name = txtName.getText().trim();
        String dept = cmbDepartment.getSelectedItem() != null ? cmbDepartment.getSelectedItem().toString().trim() : "General";
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String vehNum = txtVehicleNumber.getText().trim().toUpperCase();
        String vehType = (String) cmbVehicleType.getSelectedItem();

        if (name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name and Email Address are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Email Address.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        currentUser.setName(name);
        currentUser.setDepartment(dept);
        currentUser.setEmail(email);
        currentUser.setPhone(phone);

        String res = bookingService.updateUserProfile(currentUser);
        if ("SUCCESS".equals(res)) {
            if (!vehNum.isEmpty()) {
                bookingService.saveUserVehicle(currentUser.getUserId(), vehNum, vehType);
            }

            loadUserData();
            if (onProfileUpdatedCallback != null) {
                onProfileUpdatedCallback.run();
            }

            JOptionPane.showMessageDialog(this, "Profile and vehicle details updated in MySQL!", "Profile Saved", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, res, "Update Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ProfileFrame());
    }
}
