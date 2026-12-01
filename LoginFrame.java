package login;

import admin.AdminDashboard;
import model.User;
import service.BookingService;
import student.StudentDashboard;
import utils.RoundedButton;
import utils.RoundedPasswordField;
import utils.RoundedTextField;
import utils.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LoginFrame extends JFrame {

    private RoundedTextField txtUsername;
    private RoundedPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private RoundedButton btnLogin;
    private RoundedButton btnRegister;
    private JLabel lblError;
    private BookingService bookingService = new BookingService();

    public LoginFrame() {
        setTitle("SmartPark EDU - Login");
        setSize(700, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Theme.BACKGROUND);

        // Title
        JLabel title = new JLabel("🚗 SmartPark EDU", SwingConstants.CENTER);
        title.setBounds(150, 25, 400, 40);
        title.setForeground(Theme.PRIMARY);
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        panel.add(title);

        // Subtitle
        JLabel subtitle = new JLabel("Smart College Parking Management System", SwingConstants.CENTER);
        subtitle.setBounds(150, 68, 400, 25);
        subtitle.setForeground(Theme.GRAY);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        panel.add(subtitle);

        // Username / ID Label
        JLabel lblUser = new JLabel("Username / Register No / Email");
        lblUser.setBounds(120, 115, 300, 25);
        lblUser.setForeground(Theme.WHITE);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(lblUser);

        // Username Field
        txtUsername = new RoundedTextField();
        txtUsername.setPlaceholder("e.g. student1, 21CS001, or admin");
        txtUsername.setBounds(120, 142, 460, 42);
        panel.add(txtUsername);

        // Password Label
        JLabel lblPass = new JLabel("Password");
        lblPass.setBounds(120, 195, 200, 25);
        lblPass.setForeground(Theme.WHITE);
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(lblPass);

        // Password Field
        txtPassword = new RoundedPasswordField();
        txtPassword.setBounds(120, 222, 460, 42);
        panel.add(txtPassword);

        // Role Selection Label
        JLabel lblRole = new JLabel("Select Role");
        lblRole.setBounds(120, 275, 200, 25);
        lblRole.setForeground(Theme.WHITE);
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(lblRole);

        // Role Combo Box
        String[] roles = {"Student", "Admin", "Faculty"};
        cmbRole = new JComboBox<>(roles);
        cmbRole.setBounds(120, 302, 460, 40);
        cmbRole.setBackground(new Color(0x18, 0x18, 0x22));
        cmbRole.setForeground(Color.WHITE);
        cmbRole.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(cmbRole);

        // Error message label
        lblError = new JLabel("", SwingConstants.CENTER);
        lblError.setBounds(120, 348, 460, 25);
        lblError.setForeground(Theme.DANGER);
        lblError.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lblError);

        // Login & Register Buttons Row
        btnLogin = new RoundedButton("LOGIN", Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.BLACK);
        btnLogin.setBounds(140, 380, 200, 46);
        panel.add(btnLogin);

        btnRegister = new RoundedButton("📝 REGISTER NEW USER", Theme.CARD, Theme.CARD_HOVER, Theme.PRIMARY);
        btnRegister.setBounds(360, 380, 220, 46);
        panel.add(btnRegister);

        // Clickable Register Link below
        JLabel lblRegisterHint = new JLabel("<html><center>New Student or Faculty? Click <b>REGISTER NEW USER</b> to create your account.</center></html>", SwingConstants.CENTER);
        lblRegisterHint.setBounds(100, 440, 500, 30);
        lblRegisterHint.setForeground(Theme.GRAY);
        lblRegisterHint.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(lblRegisterHint);

        // Test Credentials Demo Hint
        JLabel hint = new JLabel("<html><center>Existing Demo Accounts: <b>student1</b> / <b>student123</b> &nbsp;|&nbsp; <b>admin</b> / <b>admin123</b></center></html>", SwingConstants.CENTER);
        hint.setBounds(100, 485, 500, 40);
        hint.setForeground(Theme.GRAY);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(hint);

        // Actions
        btnLogin.addActionListener(e -> performLogin());
        txtPassword.addActionListener(e -> performLogin());

        btnRegister.addActionListener(e -> {
            dispose();
            new RegisterFrame();
        });

        add(panel);
        setVisible(true);
    }

    public void prefillUsername(String username, String role) {
        if (txtUsername != null) {
            txtUsername.setText(username);
        }
        if (cmbRole != null && role != null) {
            for (int i = 0; i < cmbRole.getItemCount(); i++) {
                if (cmbRole.getItemAt(i).equalsIgnoreCase(role)) {
                    cmbRole.setSelectedIndex(i);
                    break;
                }
            }
        }
        if (txtPassword != null) {
            txtPassword.requestFocus();
        }
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = String.valueOf(txtPassword.getPassword()).trim();
        String selectedRole = (String) cmbRole.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Please enter both Username and Password.");
            return;
        }

        lblError.setText("Validating credentials...");

        // Authenticate with MySQL Database
        User user = bookingService.authenticateUser(username, password);

        if (user == null) {
            lblError.setText("Invalid Username or Password.");
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid Username or Password. Please check your credentials or register a new account.",
                    "Authentication Failed",
                    JOptionPane.ERROR_MESSAGE);
            lblError.setText("");
            return;
        }

        // Validate Role Match
        if (!user.getRole().equalsIgnoreCase(selectedRole)) {
            lblError.setText("Account role mismatch! Found: " + user.getRole());
            JOptionPane.showMessageDialog(
                    this,
                    "This account is registered as '" + user.getRole() + "', but you selected '" + selectedRole + "'.",
                    "Role Mismatch",
                    JOptionPane.WARNING_MESSAGE);
            lblError.setText("");
            return;
        }

        lblError.setText("");
        JOptionPane.showMessageDialog(
                this,
                "Welcome back, " + user.getName() + "!\nDepartment: " + user.getDepartment() + "\nRole: " + user.getRole(),
                "Login Successful",
                JOptionPane.INFORMATION_MESSAGE);

        dispose();

        // Navigate based on role
        if ("Admin".equalsIgnoreCase(user.getRole())) {
            new AdminDashboard(user);
        } else {
            // Student or Faculty
            new StudentDashboard(user);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}
