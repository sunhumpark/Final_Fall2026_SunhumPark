package vehicleservice;

import java.sql.SQLException;
import java.util.List;

import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

public class BookingTask implements Runnable {

    private BookingDAO dao;
    private TableView<ServiceBooking> table;
    private Label statusLabel;

    public BookingTask(BookingDAO dao,
            TableView<ServiceBooking> table,
            Label statusLabel) {

        this.dao = dao;
        this.table = table;
        this.statusLabel = statusLabel;
    }

    @Override
    public void run() {

        try {

            List<ServiceBooking> bookings =
                    dao.getAllBookings();

            Platform.runLater(() -> {

                table.getItems().setAll(bookings);

                statusLabel.setText(
                    "Bookings loaded successfully!"
                );
            });

        } catch (SQLException e) {

            Platform.runLater(() -> {
                statusLabel.setText(
                    "Database error: " + e.getMessage()
                );
            });

        } catch (RuntimeException e) {

            Platform.runLater(() -> {
                statusLabel.setText(
                    "Unexpected error: " + e.getMessage()
                );
            });
        }
    }
}