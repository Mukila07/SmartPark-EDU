package service;

import database.DBConnection;
import model.Booking;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service Layer handling database operations, transactions,
 * statistics calculation, and business rule validations.
 */
public class BookingService {

    // ==========================================
    // 1. AUTHENTICATION
    // ==========================================

    public User authenticateUser(String usernameOrEmail, String password) {
        String sql = "SELECT * FROM users WHERE (register_no = ? OR email = ? OR name = ?) AND password = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usernameOrEmail.trim());
            ps.setString(2, usernameOrEmail.trim());
            ps.setString(3, usernameOrEmail.trim());
            ps.setString(4, password.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setName(rs.getString("name"));
                    user.setRegisterNo(rs.getString("register_no"));
                    user.setRole(rs.getString("role"));
                    user.setDepartment(rs.getString("department"));
                    user.setPhone(rs.getString("phone"));
                    user.setEmail(rs.getString("email"));
                    user.setPassword(rs.getString("password"));
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String registerUser(User user) {
        if (user == null) return "Invalid user data.";
        if (user.getName() == null || user.getName().trim().isEmpty()) return "Please enter your Full Name.";
        if (user.getRegisterNo() == null || user.getRegisterNo().trim().isEmpty()) return "Please enter your Register No / Student ID.";
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) return "Please enter your Email address.";
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) return "Please enter a Password.";

        String checkSql = "SELECT COUNT(*) FROM users WHERE register_no = ? OR email = ?";
        String insertSql = "INSERT INTO users (name, register_no, role, department, phone, email, password) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return "Database connection failed.";

            try (PreparedStatement psCheck = con.prepareStatement(checkSql)) {
                psCheck.setString(1, user.getRegisterNo().trim());
                psCheck.setString(2, user.getEmail().trim());
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return "Register Number or Email is already registered.";
                    }
                }
            }

            try (PreparedStatement psInsert = con.prepareStatement(insertSql)) {
                psInsert.setString(1, user.getName().trim());
                psInsert.setString(2, user.getRegisterNo().trim());
                psInsert.setString(3, user.getRole() != null ? user.getRole() : "Student");
                psInsert.setString(4, user.getDepartment() != null ? user.getDepartment() : "General");
                psInsert.setString(5, user.getPhone() != null ? user.getPhone().trim() : "");
                psInsert.setString(6, user.getEmail().trim());
                psInsert.setString(7, user.getPassword().trim());

                int rows = psInsert.executeUpdate();
                if (rows > 0) {
                    return "SUCCESS";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Registration failed: " + e.getMessage();
        }
        return "Failed to register user.";
    }

    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setName(rs.getString("name"));
                    user.setRegisterNo(rs.getString("register_no"));
                    user.setRole(rs.getString("role"));
                    user.setDepartment(rs.getString("department"));
                    user.setPhone(rs.getString("phone"));
                    user.setEmail(rs.getString("email"));
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String updateUserProfile(User user) {
        if (user == null || user.getUserId() <= 0) return "Invalid user account.";
        if (user.getName() == null || user.getName().trim().isEmpty()) return "Name cannot be empty.";
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) return "Email cannot be empty.";

        String checkEmailSql = "SELECT COUNT(*) FROM users WHERE email = ? AND user_id <> ?";
        String updateSql = "UPDATE users SET name = ?, department = ?, phone = ?, email = ? WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return "Unable to connect to database.";

            try (PreparedStatement psCheck = con.prepareStatement(checkEmailSql)) {
                psCheck.setString(1, user.getEmail().trim());
                psCheck.setInt(2, user.getUserId());
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return "That email address is already used by another account.";
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setString(1, user.getName().trim());
                ps.setString(2, user.getDepartment() != null ? user.getDepartment().trim() : "General");
                ps.setString(3, user.getPhone() != null ? user.getPhone().trim() : "");
                ps.setString(4, user.getEmail().trim());
                ps.setInt(5, user.getUserId());

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    return "SUCCESS";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Profile update failed: " + e.getMessage();
        }
        return "No changes were saved.";
    }

    public String[] getUserVehicleInfo(int userId) {
        String vehSql = "SELECT vehicle_number, vehicle_type FROM vehicles WHERE user_id = ? ORDER BY vehicle_id DESC LIMIT 1";
        String bkSql = "SELECT vehicle_number, vehicle_type FROM bookings WHERE user_id = ? ORDER BY booking_date DESC, booking_time DESC LIMIT 1";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return new String[]{"", "Bike"};

            try (PreparedStatement ps = con.prepareStatement(vehSql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new String[]{rs.getString("vehicle_number"), rs.getString("vehicle_type")};
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(bkSql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new String[]{rs.getString("vehicle_number"), rs.getString("vehicle_type")};
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new String[]{"", "Bike"};
    }

    public void saveUserVehicle(int userId, String vehicleNumber, String vehicleType) {
        if (vehicleNumber == null || vehicleNumber.trim().isEmpty()) return;
        String plate = vehicleNumber.trim().toUpperCase();
        String type = (vehicleType != null && vehicleType.equalsIgnoreCase("Car")) ? "Car" : "Bike";

        String checkSql = "SELECT vehicle_id FROM vehicles WHERE user_id = ? LIMIT 1";
        String updateSql = "UPDATE vehicles SET vehicle_number = ?, vehicle_type = ? WHERE user_id = ?";
        String insertSql = "INSERT INTO vehicles (user_id, vehicle_number, vehicle_type) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE user_id = VALUES(user_id), vehicle_type = VALUES(vehicle_type)";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return;
            boolean exists = false;
            try (PreparedStatement ps = con.prepareStatement(checkSql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    exists = rs.next();
                }
            }
            if (exists) {
                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setString(1, plate);
                    ps.setString(2, type);
                    ps.setInt(3, userId);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                    ps.setInt(1, userId);
                    ps.setString(2, plate);
                    ps.setString(3, type);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==========================================
    // 2. BOOKING TRANSACTIONS & VALIDATIONS
    // ==========================================

    /**
     * Validates business rules and executes atomic transaction to book a slot.
     *
     * @return Result message: "SUCCESS" or error description
     */
    public String bookParking(Booking booking) {
        if (booking == null) return "Invalid booking details.";
        if (booking.getVehicleNumber() == null || booking.getVehicleNumber().trim().isEmpty()) {
            return "Please enter a valid vehicle number.";
        }
        if (booking.getSlot() == null || booking.getSlot().trim().isEmpty()) {
            return "Please select an available parking slot.";
        }

        String vehNum = booking.getVehicleNumber().trim().toUpperCase();
        booking.setVehicleNumber(vehNum);

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            if (con == null) {
                return "Unable to connect to MySQL database.";
            }

            // 1. Check if vehicle currently has an active booking
            String checkVehSql = "SELECT COUNT(*) FROM bookings WHERE UPPER(TRIM(vehicle_number)) = ? AND status IN ('Booked', 'Active')";
            try (PreparedStatement ps = con.prepareStatement(checkVehSql)) {
                ps.setString(1, vehNum);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return "Vehicle " + vehNum + " already has an active booking.";
                    }
                }
            }

            // 2. Check if student already has an active booking
            if (booking.getUserId() > 0) {
                String checkUserSql = "SELECT COUNT(*) FROM bookings WHERE user_id = ? AND status IN ('Booked', 'Active')";
                try (PreparedStatement ps = con.prepareStatement(checkUserSql)) {
                    ps.setInt(1, booking.getUserId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            return "You already have an active parking booking. Please cancel it first before booking another.";
                        }
                    }
                }
            }

            // 3. Begin Transaction
            con.setAutoCommit(false);

            // 4. Lock and verify slot status is Available
            String slotCheckSql = "SELECT status FROM parking_slots WHERE slot_number = ? FOR UPDATE";
            try (PreparedStatement ps = con.prepareStatement(slotCheckSql)) {
                ps.setString(1, booking.getSlot());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        return "Slot " + booking.getSlot() + " does not exist.";
                    }
                    String currentStatus = rs.getString("status");
                    if (!"Available".equalsIgnoreCase(currentStatus)) {
                        con.rollback();
                        return "Slot " + booking.getSlot() + " is already occupied. Please choose another.";
                    }
                }
            }

            // 5. Update slot to Occupied
            String updateSlotSql = "UPDATE parking_slots SET status = 'Occupied' WHERE slot_number = ? AND status = 'Available'";
            try (PreparedStatement ps = con.prepareStatement(updateSlotSql)) {
                ps.setString(1, booking.getSlot());
                int updated = ps.executeUpdate();
                if (updated == 0) {
                    con.rollback();
                    return "Slot " + booking.getSlot() + " is no longer available.";
                }
            }

            // 6. Insert Booking record
            String insertBookingSql = "INSERT INTO bookings "
                    + "(booking_id, vehicle_number, vehicle_type, department, zone, slot, booking_date, booking_time, status, user_id, student_name) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(insertBookingSql)) {
                ps.setString(1, booking.getBookingId());
                ps.setString(2, booking.getVehicleNumber());
                ps.setString(3, booking.getVehicleType());
                ps.setString(4, booking.getDepartment());
                ps.setString(5, booking.getZone());
                ps.setString(6, booking.getSlot());
                ps.setString(7, booking.getBookingDate());
                ps.setString(8, booking.getBookingTime());
                ps.setString(9, "Booked");
                ps.setInt(10, booking.getUserId());
                ps.setString(11, booking.getStudentName());

                ps.executeUpdate();
            }

            con.commit();
            return "SUCCESS";

        } catch (SQLException e) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return "Booking failed due to database error: " + e.getMessage();
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // Preserve original saveBooking method
    public boolean saveBooking(Booking booking) {
        String res = bookParking(booking);
        return "SUCCESS".equals(res);
    }

    // ==========================================
    // 3. CANCELLATION
    // ==========================================

    public boolean cancelBooking(String bookingId) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            if (con == null) return false;

            con.setAutoCommit(false);

            // Find slot number for this booking
            String findSlotSql = "SELECT slot, status FROM bookings WHERE booking_id = ?";
            String slotNumber = null;
            String currentStatus = null;
            try (PreparedStatement ps = con.prepareStatement(findSlotSql)) {
                ps.setString(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        slotNumber = rs.getString("slot");
                        currentStatus = rs.getString("status");
                    }
                }
            }

            if (slotNumber == null || "Cancelled".equalsIgnoreCase(currentStatus)) {
                con.rollback();
                return false;
            }

            // Update booking status to Cancelled
            String updateBookingSql = "UPDATE bookings SET status = 'Cancelled' WHERE booking_id = ?";
            try (PreparedStatement ps = con.prepareStatement(updateBookingSql)) {
                ps.setString(1, bookingId);
                ps.executeUpdate();
            }

            // Reset slot to Available
            String updateSlotSql = "UPDATE parking_slots SET status = 'Available' WHERE slot_number = ?";
            try (PreparedStatement ps = con.prepareStatement(updateSlotSql)) {
                ps.setString(1, slotNumber);
                ps.executeUpdate();
            }

            con.commit();
            return true;

        } catch (SQLException e) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // ==========================================
    // 4. RETRIEVAL & QUERIES
    // ==========================================

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY booking_date DESC, booking_time DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(extractBooking(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Booking> getBookingsByStudent(int userId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE user_id = ? ORDER BY booking_date DESC, booking_time DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractBooking(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Booking getActiveBookingForUser(int userId) {
        String sql = "SELECT * FROM bookings WHERE user_id = ? AND status IN ('Booked', 'Active') ORDER BY booking_date DESC, booking_time DESC LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractBooking(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Booking findVehicle(String vehicleNumber) {
        if (vehicleNumber == null || vehicleNumber.trim().isEmpty()) return null;
        String search = vehicleNumber.trim().toUpperCase();

        String sql = "SELECT b.*, u.name as u_name, u.department as u_dept "
                + "FROM bookings b LEFT JOIN users u ON b.user_id = u.user_id "
                + "WHERE UPPER(REPLACE(b.vehicle_number, ' ', '')) = UPPER(REPLACE(?, ' ', '')) "
                + "ORDER BY CASE WHEN b.status IN ('Booked', 'Active') THEN 0 ELSE 1 END, b.booking_date DESC, b.booking_time DESC LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, search);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Booking b = extractBooking(rs);
                    if (rs.getString("u_name") != null && (b.getStudentName() == null || b.getStudentName().isEmpty())) {
                        b.setStudentName(rs.getString("u_name"));
                    }
                    if (rs.getString("u_dept") != null && (b.getDepartment() == null || b.getDepartment().isEmpty())) {
                        b.setDepartment(rs.getString("u_dept"));
                    }
                    return b;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Map<String, String> getSlotStatusMap(String zone) {
        Map<String, String> map = new HashMap<>();
        String sql = "SELECT slot_number, status FROM parking_slots WHERE zone = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, zone);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("slot_number"), rs.getString("status"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public List<String> getAvailableSlots(String zone, String vehicleType) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT slot_number FROM parking_slots WHERE zone = ? AND vehicle_type = ? AND status = 'Available' ORDER BY slot_number";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, zone);
            ps.setString(2, vehicleType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("slot_number"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ==========================================
    // 5. STATISTICS (LIVE FROM MYSQL)
    // ==========================================

    public int getTotalSlotsCount() {
        return querySingleCount("SELECT COUNT(*) FROM parking_slots");
    }

    public int getAvailableSlotsCount() {
        return querySingleCount("SELECT COUNT(*) FROM parking_slots WHERE status = 'Available'");
    }

    public int getOccupiedSlotsCount() {
        return querySingleCount("SELECT COUNT(*) FROM parking_slots WHERE status = 'Occupied'");
    }

    public int getTodayBookingsCount() {
        return querySingleCount("SELECT COUNT(*) FROM bookings WHERE booking_date = CURDATE()");
    }

    public int getActiveBookingsCount() {
        return querySingleCount("SELECT COUNT(*) FROM bookings WHERE status IN ('Booked', 'Active')");
    }

    public int getTotalStudentsCount() {
        return querySingleCount("SELECT COUNT(*) FROM users WHERE role = 'Student'");
    }

    public int getTotalBookingsCount() {
        return querySingleCount("SELECT COUNT(*) FROM bookings");
    }

    public int getBikeSlotsCount() {
        return querySingleCount("SELECT COUNT(*) FROM parking_slots WHERE vehicle_type = 'Bike'");
    }

    public int getCarSlotsCount() {
        return querySingleCount("SELECT COUNT(*) FROM parking_slots WHERE vehicle_type = 'Car'");
    }

    private int querySingleCount(String sql) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Booking extractBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getString("booking_id"));
        b.setVehicleNumber(rs.getString("vehicle_number"));
        b.setVehicleType(rs.getString("vehicle_type"));
        b.setDepartment(rs.getString("department"));
        b.setZone(rs.getString("zone"));
        b.setSlot(rs.getString("slot"));
        b.setBookingDate(rs.getString("booking_date"));
        b.setBookingTime(rs.getString("booking_time"));
        b.setStatus(rs.getString("status"));

        try {
            b.setUserId(rs.getInt("user_id"));
        } catch (SQLException ignored) {}

        try {
            b.setStudentName(rs.getString("student_name"));
        } catch (SQLException ignored) {}

        return b;
    }
}
