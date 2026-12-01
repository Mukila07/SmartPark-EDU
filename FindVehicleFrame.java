package vehicle;

import model.Booking;
import service.BookingService;
import utils.RoundedButton;
import utils.RoundedTextField;
import utils.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class FindVehicleFrame extends JFrame {

    private RoundedTextField txtVehicle;
    private RoundedButton btnSearch;

    private JLabel lblOwnerVal;
    private JLabel lblDeptVal;
    private JLabel lblVehicleVal;
    private JLabel lblTypeVal;
    private JLabel lblZoneVal;
    private JLabel lblSlotVal;
    private JLabel lblStatusVal;
    private JLabel lblTimeVal;
    private JPanel resultCard;
    private JLabel lblNotFound;

    private BookingService bookingService = new BookingService();

    public FindVehicleFrame() {
        setTitle("SmartPark EDU - Find My Vehicle");
        setSize(780, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(20, 20));

        initUI();

        setVisible(true);
    }

    private void initUI() {
        // ===========================
        // 1. Header
        // ===========================
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PANEL);
        header.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel title = new JLabel("🔍 Find Parked Vehicle");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Theme.PRIMARY);

        JLabel subtitle = new JLabel("Search by vehicle plate to view real-time parking location");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Theme.GRAY);

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ===========================
        // 2. Center Content
        // ===========================
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(10, 24, 20, 24));

        // Search Bar Box
        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        searchBox.setOpaque(false);

        JLabel lblSearch = new JLabel("Vehicle Plate Number:");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblSearch.setForeground(Theme.WHITE);
        searchBox.add(lblSearch);

        txtVehicle = new RoundedTextField(18);
        txtVehicle.setPlaceholder("e.g. TN67AB1234");
        txtVehicle.setPreferredSize(new Dimension(280, 42));
        searchBox.add(txtVehicle);

        btnSearch = new RoundedButton("SEARCH", Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.BLACK);
        btnSearch.setPreferredSize(new Dimension(140, 42));
        btnSearch.addActionListener(e -> performSearch());
        txtVehicle.addActionListener(e -> performSearch());
        searchBox.add(btnSearch);

        content.add(searchBox);
        content.add(Box.createVerticalStrut(15));

        // Result Card (Hidden until search is performed)
        resultCard = new JPanel(new GridLayout(4, 2, 20, 14));
        resultCard.setBackground(Theme.PANEL);
        resultCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x32, 0x32, 0x42), 1),
                new EmptyBorder(20, 25, 20, 25)
        ));
        resultCard.setPreferredSize(new Dimension(720, 220));
        resultCard.setMaximumSize(new Dimension(720, 220));
        resultCard.setVisible(false);

        lblVehicleVal = createValueLabel("—");
        lblOwnerVal = createValueLabel("—");
        lblTypeVal = createValueLabel("—");
        lblDeptVal = createValueLabel("—");
        lblZoneVal = createValueLabel("—");
        lblSlotVal = createValueLabel("—");
        lblStatusVal = createValueLabel("—");
        lblTimeVal = createValueLabel("—");

        resultCard.add(createDetailItem("Vehicle Number:", lblVehicleVal));
        resultCard.add(createDetailItem("Owner / Student:", lblOwnerVal));
        resultCard.add(createDetailItem("Vehicle Type:", lblTypeVal));
        resultCard.add(createDetailItem("Department:", lblDeptVal));
        resultCard.add(createDetailItem("Parking Zone:", lblZoneVal));
        resultCard.add(createDetailItem("Assigned Slot:", lblSlotVal));
        resultCard.add(createDetailItem("Booking Status:", lblStatusVal));
        resultCard.add(createDetailItem("Booking Date & Time:", lblTimeVal));

        content.add(resultCard);

        // Not Found Label
        lblNotFound = new JLabel("", SwingConstants.CENTER);
        lblNotFound.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblNotFound.setForeground(Theme.DANGER);
        lblNotFound.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(Box.createVerticalStrut(20));
        content.add(lblNotFound);

        add(content, BorderLayout.CENTER);
    }

    private JPanel createDetailItem(String title, JLabel valLabel) {
        JPanel p = new JPanel(new BorderLayout(5, 2));
        p.setOpaque(false);

        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setForeground(Theme.GRAY);

        p.add(t, BorderLayout.NORTH);
        p.add(valLabel, BorderLayout.CENTER);
        return p;
    }

    private JLabel createValueLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 16));
        l.setForeground(Theme.WHITE);
        return l;
    }

    private void performSearch() {
        String query = txtVehicle.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Vehicle Number to search.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        lblNotFound.setText("");
        Booking booking = bookingService.findVehicle(query);

        if (booking != null) {
            lblVehicleVal.setText(booking.getVehicleNumber());
            lblOwnerVal.setText(booking.getStudentName() != null ? booking.getStudentName() : "Registered Student");
            lblTypeVal.setText(booking.getVehicleType());
            lblDeptVal.setText(booking.getDepartment() != null ? booking.getDepartment() : "General");
            lblZoneVal.setText(booking.getZone());

            lblSlotVal.setText(booking.getSlot());
            lblSlotVal.setForeground(Theme.PRIMARY);

            lblStatusVal.setText(booking.getStatus());
            if ("Booked".equalsIgnoreCase(booking.getStatus()) || "Active".equalsIgnoreCase(booking.getStatus())) {
                lblStatusVal.setForeground(Theme.SUCCESS);
            } else {
                lblStatusVal.setForeground(Theme.DANGER);
            }

            lblTimeVal.setText(booking.getBookingDate() + "  " + booking.getBookingTime());

            resultCard.setVisible(true);
            lblNotFound.setText("");
        } else {
            resultCard.setVisible(false);
            lblNotFound.setText("❌ No active or past parking record found for vehicle '" + query.toUpperCase() + "'.");
        }

        revalidate();
        repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FindVehicleFrame());
    }
}
