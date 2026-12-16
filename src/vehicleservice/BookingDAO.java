package vehicleservice;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    public void insertBooking(ServiceBooking booking)
            throws SQLException {

        String sql = "INSERT INTO service_booking "
                + "(customer_id, customer_name, phone_number, "
                + "vehicle_registration, vehicle_model, service_type, "
                + "appointment_date, appointment_time) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, booking.getCustomerId());
            pstmt.setString(2, booking.getCustomerName());
            pstmt.setString(3, booking.getPhoneNumber());
            pstmt.setString(4, booking.getVehicleRegistration());
            pstmt.setString(5, booking.getVehicleModel());
            pstmt.setString(6, booking.getServiceType());
            pstmt.setDate(7, Date.valueOf(booking.getAppointmentDate()));
            pstmt.setString(8, booking.getAppointmentTime());

            pstmt.executeUpdate();
        }
    }

    public List<ServiceBooking> getAllBookings()
            throws SQLException {

        List<ServiceBooking> bookings = new ArrayList<>();

        String sql = "SELECT * FROM service_booking";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                ServiceBooking booking = new ServiceBooking(
                    rs.getInt("booking_id"),
                    rs.getString("customer_id"),
                    rs.getString("customer_name"),
                    rs.getString("phone_number"),
                    rs.getString("vehicle_registration"),
                    rs.getString("vehicle_model"),
                    rs.getString("service_type"),
                    rs.getDate("appointment_date").toLocalDate(),
                    rs.getString("appointment_time")
                );

                bookings.add(booking);
            }
        }

        return bookings;
    }
}