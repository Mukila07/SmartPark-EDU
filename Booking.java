package model;

public class Booking {

    private String bookingId;
    private String vehicleNumber;
    private String vehicleType;
    private String department;
    private String zone;
    private String slot;
    private String bookingDate;
    private String bookingTime;
    private String status;
    private int userId;
    private String studentName;

    public Booking() {
    }

    public Booking(String bookingId,
                   String vehicleNumber,
                   String vehicleType,
                   String department,
                   String zone,
                   String slot,
                   String bookingDate,
                   String bookingTime,
                   String status) {
        this.bookingId = bookingId;
        this.vehicleNumber = vehicleNumber;
        this.vehicleType = vehicleType;
        this.department = department;
        this.zone = zone;
        this.slot = slot;
        this.bookingDate = bookingDate;
        this.bookingTime = bookingTime;
        this.status = status;
    }

    public Booking(String bookingId,
                   String vehicleNumber,
                   String vehicleType,
                   String department,
                   String zone,
                   String slot,
                   String bookingDate,
                   String bookingTime,
                   String status,
                   int userId,
                   String studentName) {
        this(bookingId, vehicleNumber, vehicleType, department, zone, slot, bookingDate, bookingTime, status);
        this.userId = userId;
        this.studentName = studentName;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public String getSlot() {
        return slot;
    }

    public void setSlot(String slot) {
        this.slot = slot;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getBookingTime() {
        return bookingTime;
    }

    public void setBookingTime(String bookingTime) {
        this.bookingTime = bookingTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
}
