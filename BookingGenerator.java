package utils;

public class BookingGenerator {

    private static int count = 1000;

    public static String generateBookingId() {

        count++;

        return "BK" + count;

    }

}