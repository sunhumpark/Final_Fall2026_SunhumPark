package vehicleservice;

import java.time.LocalDate;
import java.sql.SQLException;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class VehicleServiceApp extends Application {

    private TextField customerId = new TextField();
    private TextField customerName = new TextField();
    private TextField phoneNumber = new TextField();
    private TextField vehicleRegistration = new TextField();
    private TextField vehicleModel = new TextField();

    private ComboBox<String> serviceType = new ComboBox<>();
    private DatePicker appointmentDate = new DatePicker();
    private ComboBox<String> appointmentTime = new ComboBox<>();

    private Label statusLabel = new Label("Ready");

    private TableView<ServiceBooking> table = new TableView<>();

    private BookingDAO dao = new BookingDAO();

    @Override
    public void start(Stage stage) {

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        serviceType.getItems().addAll(
            "Oil Change",
            "Tire Service",
            "Brake Inspection",
            "General Maintenance"
        );

        appointmentTime.getItems().addAll(
            "09:00", "10:00", "11:00",
            "12:00", "13:00", "14:00",
            "15:00", "16:00"
        );

        form.addRow(0, new Label("Customer ID:"), customerId);
        form.addRow(1, new Label("Customer Name:"), customerName);
        form.addRow(2, new Label("Phone Number:"), phoneNumber);
        form.addRow(3, new Label("Vehicle Registration:"),
                vehicleRegistration);
        form.addRow(4, new Label("Vehicle Make and Model:"),
                vehicleModel);
        form.addRow(5, new Label("Service Type:"), serviceType);
        form.addRow(6, new Label("Appointment Date:"), appointmentDate);
        form.addRow(7, new Label("Appointment Time:"), appointmentTime);

        Button bookButton = new Button("Book Service");
        Button viewButton = new Button("View Bookings");

        HBox buttons = new HBox(10, bookButton, viewButton);
        form.add(buttons, 1, 8);

        addColumn("Booking ID", "bookingId");
        addColumn("Customer ID", "customerId");
        addColumn("Customer Name", "customerName");
        addColumn("Phone Number", "phoneNumber");
        addColumn("Registration", "vehicleRegistration");
        addColumn("Vehicle Model", "vehicleModel");
        addColumn("Service Type", "serviceType");
        addColumn("Date", "appointmentDate");
        addColumn("Time", "appointmentTime");

        bookButton.setOnAction(e -> bookService());

        viewButton.setOnAction(e -> viewBookings());

        root.setTop(form);
        root.setCenter(table);
        root.setBottom(statusLabel);

        BorderPane.setMargin(statusLabel, new Insets(10));

        Scene scene = new Scene(root, 1100, 650);

        stage.setTitle("Vehicle Service Booking System");
        stage.setScene(scene);
        stage.show();
    }

    private <T> void addColumn(String title, String property) {

        TableColumn<ServiceBooking, T> column =
                new TableColumn<>(title);

        column.setCellValueFactory(
                new PropertyValueFactory<>(property));

        column.setPrefWidth(120);

        table.getColumns().add(column);
    }

    private void bookService() {

        try {

            if (customerId.getText().isBlank()
                    || customerName.getText().isBlank()
                    || phoneNumber.getText().isBlank()
                    || vehicleRegistration.getText().isBlank()
                    || vehicleModel.getText().isBlank()
                    || serviceType.getValue() == null
                    || appointmentDate.getValue() == null
                    || appointmentTime.getValue() == null) {

                statusLabel.setText("Please complete all fields.");
                return;
            }

            if (!phoneNumber.getText().matches("[0-9]{10}")) {

                statusLabel.setText(
                        "Phone number must contain 10 digits.");
                return;
            }

            if (!vehicleRegistration.getText()
                    .matches("[A-Za-z0-9 -]{1,20}")) {

                statusLabel.setText(
                        "Invalid vehicle registration.");
                return;
            }

            if (appointmentDate.getValue()
                    .isBefore(LocalDate.now())) {

                statusLabel.setText(
                        "Appointment date cannot be in the past.");
                return;
            }

            ServiceBooking booking = new ServiceBooking(
                0,
                customerId.getText().trim(),
                customerName.getText().trim(),
                phoneNumber.getText().trim(),
                vehicleRegistration.getText().trim(),
                vehicleModel.getText().trim(),
                serviceType.getValue(),
                appointmentDate.getValue(),
                appointmentTime.getValue()
            );

            dao.insertBooking(booking);

            statusLabel.setText(
                    "Service booked successfully!");

            clearForm();

        } catch (SQLException e) {

            statusLabel.setText(
                    "Database error: " + e.getMessage());

        } catch (RuntimeException e) {

            statusLabel.setText(
                    "Unexpected error: " + e.getMessage());
        }
    }

    private void viewBookings() {

        statusLabel.setText("Loading bookings...");

        BookingTask task =
                new BookingTask(dao, table, statusLabel);

        Thread thread = new Thread(task);

        thread.setDaemon(true);

        thread.start();
    }

    private void clearForm() {

        customerId.clear();
        customerName.clear();
        phoneNumber.clear();
        vehicleRegistration.clear();
        vehicleModel.clear();

        serviceType.setValue(null);
        appointmentDate.setValue(null);
        appointmentTime.setValue(null);
    }

    public static void main(String[] args) {

        launch(args);
    }
}