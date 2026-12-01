package test;

import model.Booking;
import model.User;
import service.BookingService;

import java.util.List;

/**
 * System Integration Test validating all 6 core features against MySQL
 */
public class SystemIntegrationTest {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   SMARTPARK EDU - SYSTEM INTEGRATION TEST SUITE  ");
        System.out.println("==================================================");

        BookingService service = new BookingService();
        int passed = 0;
        int failed = 0;

        // TEST 0: User Registration & Subsequent Login Flow
        System.out.print("[TEST 0] Registration & Subsequent Login Flow: ");
        String testRegNo = "REG" + (System.currentTimeMillis() % 10000);
        String testEmail = "test" + (System.currentTimeMillis() % 10000) + "@smartpark.edu";
        User newUser = new User();
        newUser.setName("New Registered Student");
        newUser.setRegisterNo(testRegNo);
        newUser.setDepartment("IT");
        newUser.setRole("Student");
        newUser.setPhone("9988776655");
        newUser.setEmail(testEmail);
        newUser.setPassword("pass123");

        String regResult = service.registerUser(newUser);
        if ("SUCCESS".equals(regResult)) {
            User loggedIn = service.authenticateUser(testRegNo, "pass123");
            if (loggedIn != null && testRegNo.equals(loggedIn.getRegisterNo()) && "New Registered Student".equals(loggedIn.getName())) {
                System.out.println("PASSED (Registered " + testRegNo + " -> Logged In Successfully)");
                passed++;
            } else {
                System.out.println("FAILED (Login failed after registration)");
                failed++;
            }
        } else {
            System.out.println("FAILED (Registration error: " + regResult + ")");
            failed++;
        }

        // TEST 1: Login with valid student credentials
        System.out.print("[TEST 1] Valid Student Authentication: ");
        User student = service.authenticateUser("student1", "student123");
        if (student != null && "Student".equalsIgnoreCase(student.getRole()) && "Alex Johnson".equals(student.getName())) {
            System.out.println("PASSED (User ID: " + student.getUserId() + ", Name: " + student.getName() + ")");
            passed++;
        } else {
            System.out.println("FAILED");
            failed++;
        }

        // TEST 2: Login with invalid credentials
        System.out.print("[TEST 2] Invalid Credentials Rejection: ");
        User invalid = service.authenticateUser("student1", "wrongpassword");
        if (invalid == null) {
            System.out.println("PASSED (Correctly Rejected)");
            passed++;
        } else {
            System.out.println("FAILED");
            failed++;
        }

        // Cancel any active bookings for student1 to prepare clean state
        Booking activeBk;
        while ((activeBk = service.getActiveBookingForUser(student.getUserId())) != null) {
            service.cancelBooking(activeBk.getBookingId());
        }

        // TEST 3: Student Dashboard Metrics
        System.out.print("[TEST 3] Student Dashboard Live Metrics: ");
        int totalSlots = service.getTotalSlotsCount();
        int availSlots = service.getAvailableSlotsCount();
        int occSlots = service.getOccupiedSlotsCount();
        if (totalSlots == (availSlots + occSlots) && totalSlots > 0) {
            System.out.println("PASSED (Total: " + totalSlots + " | Available: " + availSlots + " | Occupied: " + occSlots + ")");
            passed++;
        } else {
            System.out.println("FAILED (Total: " + totalSlots + ", Avail: " + availSlots + ", Occ: " + occSlots + ")");
            failed++;
        }

        // TEST 4 & 5: Book an available slot & Verify it becomes occupied
        System.out.print("[TEST 4 & 5] Book Parking Slot & Verify Occupancy: ");
        List<String> availList = service.getAvailableSlots("Zone C", "Car");
        if (availList.isEmpty()) {
            System.out.println("FAILED (No available slots in Zone C)");
            failed++;
        } else {
            String testSlot = availList.get(0);
            String testVeh = "TN67TEST" + (System.currentTimeMillis() % 1000);
            String testBookingId = "BK" + (System.currentTimeMillis() % 100000);

            Booking b = new Booking();
            b.setBookingId(testBookingId);
            b.setVehicleNumber(testVeh);
            b.setVehicleType("Car");
            b.setDepartment("CSE");
            b.setZone("Zone C");
            b.setSlot(testSlot);
            b.setBookingDate("2026-11-30");
            b.setBookingTime("10:00:00");
            b.setUserId(student.getUserId());
            b.setStudentName(student.getName());

            String bookResult = service.bookParking(b);
            if ("SUCCESS".equals(bookResult)) {
                System.out.println("PASSED (Booked " + testSlot + " for " + testVeh + ")");
                passed++;

                // TEST 6: Attempt to book the same occupied slot -> must prevent
                System.out.print("[TEST 6] Prevent Double-Booking of Occupied Slot: ");
                Booking doubleBooking = new Booking();
                doubleBooking.setBookingId("BK" + (System.currentTimeMillis() % 100000 + 1));
                doubleBooking.setVehicleNumber("TN67DIFF99");
                doubleBooking.setVehicleType("Car");
                doubleBooking.setDepartment("IT");
                doubleBooking.setZone("Zone C");
                doubleBooking.setSlot(testSlot);
                doubleBooking.setBookingDate("2026-11-30");
                doubleBooking.setBookingTime("10:05:00");
                doubleBooking.setUserId(2); // different user
                doubleBooking.setStudentName("Test User");

                String doubleResult = service.bookParking(doubleBooking);
                if (!"SUCCESS".equals(doubleResult) && doubleResult.toLowerCase().contains("occupied")) {
                    System.out.println("PASSED (System Prevented: " + doubleResult + ")");
                    passed++;
                } else {
                    System.out.println("FAILED (Expected rejection, got: " + doubleResult + ")");
                    failed++;
                }

                // TEST 7 & 8: Search for the booked vehicle & verify details
                System.out.print("[TEST 7 & 8] Find Vehicle by Plate Number: ");
                Booking found = service.findVehicle(testVeh.toLowerCase()); // test case insensitivity
                if (found != null && testSlot.equals(found.getSlot()) && testVeh.equals(found.getVehicleNumber())) {
                    System.out.println("PASSED (Found Slot: " + found.getSlot() + ", Owner: " + found.getStudentName() + ", Status: " + found.getStatus() + ")");
                    passed++;
                } else {
                    System.out.println("FAILED");
                    failed++;
                }

                // TEST 9: Booking History contains this record
                System.out.print("[TEST 9] Booking History Retrieval: ");
                List<Booking> userHistory = service.getBookingsByStudent(student.getUserId());
                boolean inHistory = userHistory.stream().anyMatch(bk -> testBookingId.equals(bk.getBookingId()));
                if (inHistory) {
                    System.out.println("PASSED (Found in student's history, total records: " + userHistory.size() + ")");
                    passed++;
                } else {
                    System.out.println("FAILED");
                    failed++;
                }

                // TEST 10 & 11: Cancel the booking and verify slot is Available again
                System.out.print("[TEST 10 & 11] Cancel Booking & Restore Slot: ");
                boolean cancelSuccess = service.cancelBooking(testBookingId);
                List<String> availAfterCancel = service.getAvailableSlots("Zone C", "Car");
                if (cancelSuccess && availAfterCancel.contains(testSlot)) {
                    System.out.println("PASSED (Cancelled " + testBookingId + ", Slot " + testSlot + " is Available again)");
                    passed++;
                } else {
                    System.out.println("FAILED");
                    failed++;
                }

            } else {
                System.out.println("FAILED (Booking error: " + bookResult + ")");
                failed += 5;
            }
        }

        // TEST 12: Admin Login
        System.out.print("[TEST 12] Admin Authentication: ");
        User admin = service.authenticateUser("admin", "admin123");
        if (admin != null && "Admin".equalsIgnoreCase(admin.getRole())) {
            System.out.println("PASSED (Admin User: " + admin.getName() + ")");
            passed++;
        } else {
            System.out.println("FAILED");
            failed++;
        }

        // TEST 13 & 14: Admin Statistics & Global Records
        System.out.print("[TEST 13 & 14] Admin Statistics & Global Records: ");
        List<Booking> allRecords = service.getAllBookings();
        int totalBkCount = service.getTotalBookingsCount();
        int studentCount = service.getTotalStudentsCount();
        if (allRecords.size() == totalBkCount && studentCount > 0) {
            System.out.println("PASSED (Total Bookings in DB: " + totalBkCount + ", Registered Students: " + studentCount + ")");
            passed++;
        } else {
            System.out.println("FAILED");
            failed++;
        }

        // TEST 15: Find Vehicle for non-existent plate returns null
        System.out.print("[TEST 15] Non-Existent Vehicle Search: ");
        Booking missing = service.findVehicle("NONEXISTENT999");
        if (missing == null) {
            System.out.println("PASSED (Correctly Returned Null)");
            passed++;
        } else {
            System.out.println("FAILED");
            failed++;
        }

        System.out.println("==================================================");
        System.out.println("FINAL RESULTS: " + passed + " PASSED, " + failed + " FAILED");
        System.out.println("==================================================");
    }
}
