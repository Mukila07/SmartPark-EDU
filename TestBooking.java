package test;

import model.Booking;
import service.BookingService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class TestBooking {

    public static void main(String[] args) {

        Booking booking = new Booking();

        booking.setBookingId(UUID.randomUUID().toString().substring(0, 8));

        booking.setVehicleNumber("TN67AB1234");
        booking.setVehicleType("Bike");
        booking.setDepartment("CSBS");
        booking.setZone("Zone A");
        booking.setSlot("A01");

        booking.setBookingDate(LocalDate.now().toString());

        booking.setBookingTime(
                LocalTime.now().withNano(0).toString()
        );

        booking.setStatus("Booked");

        BookingService service = new BookingService();

        boolean saved = service.saveBooking(booking);

        if (saved) {
            System.out.println("🎉 Booking inserted into MySQL successfully!");
        } else {
            System.out.println("❌ Booking insertion failed!");
        }
    }
}