package login;

import model.User;
import service.BookingService;
import utils.RoundedButton;
import utils.RoundedPasswordField;
import utils.RoundedTextField;
import utils.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class RegisterFrame extends JFrame {

    private RoundedTextField txtName;
    private RoundedTextField txtRegisterNo;
    private JComboBox<String> cmbDepartment;
    private RoundedTextField txtPhone;
    private RoundedTextField txtEmail;
    private RoundedPasswordField txtPassword;
    private RoundedPasswordField txtConfirmPassword;
    private JComboBox<String> cmbRole;
    private JLabel lblError;
    private RoundedButton btnRegister;
    private JLabel lblBackToLogin;

    private BookingService bookingService = new BookingService();

    public RegisterFrame() {
        setTitle("SmartPark EDU - New User Registration");
        setSize(780, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(Theme.BACKGROUND);

        initUI();

        setVisible(true);
    }

    private void initUI() {
        JPanel root = new JPanel();
        root.setLayout(null);
        root.setBackground(Theme.BACKGROUND);

        // Header Title
        JLabel title = new JLabel("🚗 SmartPark EDU", SwingConstants.CENTER);
        title.setBounds(190, 18, 400, 36);
        title.setForeground(Theme.PRIMARY);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        root.add(title);

        JLabel subtitle = new JLabel("Create Your College Parking Account", SwingConstants.CENTER);
        subtitle.setBounds(190, 56, 400, 22);
        subtitle.setForeground(Theme.GRAY);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        root.add(subtitle);

        // Form Container Card
        JPanel card = new JPanel(new GridLayout(8, 2, 20, 12));
        card.setBackground(Theme.PANEL);
        card.setBounds(60, 95, 660, 480);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x32, 0x32, 0x42), 1),
                new EmptyBorder(20, 25, 20, 25)
        ));

        // 1. Full Name
        card.add(createLabel("Full Name *"));
        txtName = new RoundedTextField();
        txtName.setPlaceholder("e.g. Alex Johnson");
        card.add(txtName);

        // 2. Register No / Student ID
        card.add(createLabel("Register No / ID *"));
        txtRegisterNo = new RoundedTextField();
        txtRegisterNo.setPlaceholder("e.g. 21CS005 or STU101");
        card.add(txtRegisterNo);

        // 3. Department
        card.add(createLabel("Department *"));
        String[] depts = {"CSBS", "CSE", "IT", "ECE", "EEE", "MECH", "CIVIL"};
        cmbDepartment = new JComboBox<>(depts);
        styleCombo(cmbDepartment);
        card.add(cmbDepartment);

        // 4. Role
        card.add(createLabel("Role *"));
        String[] roles = {"Student", "Faculty"};
        cmbRole = new JComboBox<>(roles);
        styleCombo(cmbRole);
        card.add(cmbRole);

        // 5. Phone
        card.add(createLabel("Phone Number *"));
        txtPhone = new RoundedTextField();
        txtPhone.setPlaceholder("e.g. 9876543210");
        card.add(txtPhone);

        // 6. Email
        card.add(createLabel("Email Address *"));
        txtEmail = new RoundedTextField();
        txtEmail.setPlaceholder("e.g. alex@smartpark.edu");
        card.add(txtEmail);

        // 7. Password
        card.add(createLabel("Password *"));
        txtPassword = new RoundedPasswordField();
        card.add(txtPassword);

        // 8. Confirm Password
        card.add(createLabel("Confirm Password *"));
        txtConfirmPassword = new RoundedPasswordField();
        card.add(txtConfirmPassword);

        root.add(card);

        // Error message label
        lblError = new JLabel("", SwingConstants.CENTER);
        lblError.setBounds(60, 585, 660, 24);
        lblError.setForeground(Theme.DANGER);
        lblError.setFont(new Font("Segoe UI", Font.BOLD, 13));
        root.add(lblError);

        // Buttons Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 0));
        btnPanel.setOpaque(false);
        btnPanel.setBounds(60, 615, 660, 50);

        btnRegister = new RoundedButton("REGISTER ACCOUNT", Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.BLACK);
        btnRegister.setPreferredSize(new Dimension(240, 44));
        btnRegister.addActionListener(e -> performRegistration());
        btnPanel.add(btnRegister);

        lblBackToLogin = new JLabel("<html><u>Already have an account? Login here</u></html>");
        lblBackToLogin.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblBackToLogin.setForeground(Theme.PRIMARY);
        lblBackToLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblBackToLogin.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new LoginFrame();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                lblBackToLogin.setForeground(Theme.PRIMARY_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                lblBackToLogin.setForeground(Theme.PRIMARY);
            }
        });
        btnPanel.add(lblBackToLogin);

        root.add(btnPanel);

        add(root);
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l.setForeground(Theme.WHITE);
        return l;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setBackground(new Color(0x18, 0x18, 0x22));
        combo.setForeground(Color.WHITE);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    private void performRegistration() {
        String name = txtName.getText().trim();
        String registerNo = txtRegisterNo.getText().trim();
        String dept = (String) cmbDepartment.getSelectedItem();
        String role = (String) cmbRole.getSelectedItem();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String password = String.valueOf(txtPassword.getPassword()).trim();
        String confirmPassword = String.valueOf(txtConfirmPassword.getPassword()).trim();

        // 1. Validations
        if (name.isEmpty() || registerNo.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
            lblError.setText("Please fill in all required fields.");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            lblError.setText("Please enter a valid email address.");
            return;
        }

        if (password.length() < 4) {
            lblError.setText("Password must be at least 4 characters.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            lblError.setText("Passwords do not match!");
            return;
        }

        lblError.setText("Registering account in database...");

        // 2. Build User Model
        User newUser = new User();
        newUser.setName(name);
        newUser.setRegisterNo(registerNo);
        newUser.setDepartment(dept);
        newUser.setRole(role);
        newUser.setPhone(phone);
        newUser.setEmail(email);
        newUser.setPassword(password);

        // 3. Save into MySQL
        String result = bookingService.registerUser(newUser);

        if ("SUCCESS".equals(result)) {
            lblError.setText("");
            JOptionPane.showMessageDialog(
                    this,
                    "🎉 Registration Successful!\n\nWelcome, " + name + "!\nYour account (" + registerNo + ") has been created.\nYou can now login with your credentials.",
                    "Registration Complete",
                    JOptionPane.INFORMATION_MESSAGE);

            dispose();
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.prefillUsername(registerNo, role);
        } else {
            lblError.setText(result);
            JOptionPane.showMessageDialog(this, result, "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RegisterFrame());
    }
}
