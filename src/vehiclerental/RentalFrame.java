
package vehiclerental;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class RentalFrame extends JFrame {

    private JComboBox<String> customerBox;
    private JComboBox<String> vehicleBox;

    private JTextField rentalDateField;
    private JTextField returnDateField;
    private JTextField rentField;
    private JTextField totalField;

    private JButton rentButton;
    private JButton clearButton;
    private JButton calculateButton;

    private JTable table;
    private DefaultTableModel model;

    private double rentPerDay = 0;

    public RentalFrame() {

        setTitle("Vehicle Rental System - Rental");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(new Color(240, 244, 248));
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // HEADER

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(20, 35, 60));
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("VEHICLE RENTAL");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Vehicle Rental Management System");

        subtitle.setForeground(new Color(190, 205, 225));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);

        titlePanel.add(title);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);

        // FORM

        JPanel form = new JPanel(new GridLayout(0, 2, 15, 15));
        form.setBackground(Color.WHITE);

        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 235)),
                BorderFactory.createEmptyBorder(
                        25, 25, 25, 25)
        ));

        customerBox = new JComboBox<>();
        vehicleBox = new JComboBox<>();

        rentalDateField =
                new JTextField(LocalDate.now().toString());

        returnDateField = new JTextField();
        rentField = new JTextField();
        totalField = new JTextField();

        rentField.setEditable(false);
        totalField.setEditable(false);

        addField(form, "Customer", customerBox);
        addField(form, "Vehicle", vehicleBox);
        addField(form, "Rental Date (YYYY-MM-DD)",
                rentalDateField);
        addField(form, "Expected Return Date (YYYY-MM-DD)",
                returnDateField);
        addField(form, "Rent Per Day (₹)", rentField);
        addField(form, "Total Rent (₹)", totalField);

        // BUTTONS

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10));

        buttons.setBackground(Color.WHITE);

        calculateButton = new JButton("Calculate Rent");
        rentButton = new JButton("Confirm Rental");
        clearButton = new JButton("Clear");

        styleButton(calculateButton, new Color(40, 100, 190));
        styleButton(rentButton, new Color(30, 145, 90));
        styleButton(clearButton, new Color(100, 110, 125));

        buttons.add(calculateButton);
        buttons.add(rentButton);
        buttons.add(clearButton);

        JPanel formCard = new JPanel(new BorderLayout(10, 10));
        formCard.setBackground(Color.WHITE);

        formCard.add(form, BorderLayout.CENTER);
        formCard.add(buttons, BorderLayout.SOUTH);

        // RENTAL TABLE

        model = new DefaultTableModel(
                new String[]{
                        "Rental ID",
                        "Customer Name",
                        "Phone",
                        "Vehicle ID",
                        "Rental Days",
                        "Rent Per Day",
                        "Total Bill",
                        "Rental Date",
                        "Return Date",
                        "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        table.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        table.getTableHeader().setBackground(
                new Color(20, 35, 60));

        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(table);

        JLabel tableTitle = new JLabel("  Rental Records");

        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));

        tableTitle.setBorder(
                BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);

        tableCard.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);

        // CONTENT

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setOpaque(false);

        content.add(formCard, BorderLayout.NORTH);
        content.add(tableCard, BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);

        add(main);

        // EVENTS

        customerBox.addActionListener(e -> loadVehicles());
        vehicleBox.addActionListener(e -> setVehicleRent());

        calculateButton.addActionListener(e -> calculateRent());
        rentButton.addActionListener(e -> confirmRental());
        clearButton.addActionListener(e -> clearFields());

        loadCustomers();
        loadVehicles();
        loadRentals();

        setVisible(true);
    }

    private void addField(JPanel panel, String label, JComponent field) {

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));

        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(200, 35));

        panel.add(lbl);
        panel.add(field);
    }

    private void styleButton(JButton button, Color color) {

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(155, 40));
    }

    // LOAD CUSTOMERS

    private void loadCustomers() {

        customerBox.removeAllItems();

        String sql =
                "SELECT customer_id, customer_name, phone FROM customers";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                customerBox.addItem(
                        rs.getInt("customer_id")
                                + " - "
                                + rs.getString("customer_name")
                                + " - "
                                + rs.getString("phone"));
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this, "Customer Load Error: " + e.getMessage());
        }
    }

    // LOAD AVAILABLE VEHICLES

    private void loadVehicles() {

        vehicleBox.removeAllItems();

        String sql =
                "SELECT vehicle_id, vehicle_no, rent_per_day " +
                "FROM vehicles WHERE status='Available'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                vehicleBox.addItem(
                        rs.getInt("vehicle_id")
                                + " - "
                                + rs.getString("vehicle_no")
                                + " - ₹"
                                + rs.getDouble("rent_per_day"));
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this, "Vehicle Load Error: " + e.getMessage());
        }

        setVehicleRent();
    }

    // SET VEHICLE RENT

    private void setVehicleRent() {

        if (vehicleBox.getSelectedItem() == null) {
            return;
        }

        try {

            int vehicleId = Integer.parseInt(
                    vehicleBox.getSelectedItem().toString()
                            .split(" - ")[0]);

            String sql =
                    "SELECT rent_per_day FROM vehicles WHERE vehicle_id=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, vehicleId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        rentPerDay = rs.getDouble("rent_per_day");

                        rentField.setText(
                                String.format("%.2f", rentPerDay));
                    }
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this, "Rent Error: " + e.getMessage());
        }
    }

    // CALCULATE RENT

    private boolean calculateRent() {

        totalField.setText("");

        try {

            LocalDate rentDate =
                    LocalDate.parse(rentalDateField.getText().trim());

            LocalDate returnDate =
                    LocalDate.parse(returnDateField.getText().trim());

            if (returnDate.isBefore(rentDate)) {

                JOptionPane.showMessageDialog(
                        this, "Return date cannot be before rental date!");

                return false;
            }

            long days = ChronoUnit.DAYS.between(rentDate, returnDate);

            if (days < 1) {
                days = 1;
            }

            double total = days * rentPerDay;

            totalField.setText(String.format("%.2f", total));

            return true;

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this, "Enter valid date format YYYY-MM-DD");

            return false;
        }
    }

    // CONFIRM RENTAL

    private void confirmRental() {

        if (customerBox.getSelectedItem() == null
                || vehicleBox.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(
                    this, "Select Customer and Vehicle!");

            return;
        }

        if (!calculateRent()) {
            return;
        }

        try {

            LocalDate rentDate =
                    LocalDate.parse(rentalDateField.getText().trim());

            LocalDate returnDate =
                    LocalDate.parse(returnDateField.getText().trim());

            long days = ChronoUnit.DAYS.between(rentDate, returnDate);

            if (days < 1) {
                days = 1;
            }

            int customerId = Integer.parseInt(
                    customerBox.getSelectedItem().toString()
                            .split(" - ")[0]);

            int vehicleId = Integer.parseInt(
                    vehicleBox.getSelectedItem().toString()
                            .split(" - ")[0]);

            double total = Double.parseDouble(totalField.getText());

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Confirm Rental?\nTotal Rent: ₹" + total,
                    "Rental Confirmation",
                    JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            try (Connection con = DBConnection.getConnection()) {

                con.setAutoCommit(false);

                try {

                    // GET CUSTOMER DETAILS

                    String customerSql =
                            "SELECT customer_name, phone FROM customers " +
                            "WHERE customer_id=?";

                    String customerName;
                    String phone;

                    try (PreparedStatement cps =
                                 con.prepareStatement(customerSql)) {

                        cps.setInt(1, customerId);

                        try (ResultSet crs = cps.executeQuery()) {

                            if (!crs.next()) {
                                throw new SQLException("Customer not found!");
                            }

                            customerName = crs.getString("customer_name");
                            phone = crs.getString("phone");
                        }
                    }

                    // CHECK VEHICLE

                    String checkSql =
                            "SELECT status FROM vehicles " +
                            "WHERE vehicle_id=? FOR UPDATE";

                    try (PreparedStatement check =
                                 con.prepareStatement(checkSql)) {

                        check.setInt(1, vehicleId);

                        try (ResultSet rs = check.executeQuery()) {

                            if (!rs.next()
                                    || !rs.getString("status")
                                    .equalsIgnoreCase("Available")) {

                                con.rollback();

                                JOptionPane.showMessageDialog(
                                        this, "Vehicle is not available!");

                                return;
                            }
                        }
                    }

                    // INSERT RENTAL USING ACTUAL DATABASE COLUMNS

                    String insertSql =
                            "INSERT INTO rentals " +
                            "(customer_name, phone, vehicle_id, rental_days, " +
                            "rent_per_day, total_bill, rental_date, " +
                            "return_date, rental_status) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Active')";

                    try (PreparedStatement ps =
                                 con.prepareStatement(insertSql)) {

                        ps.setString(1, customerName);
                        ps.setString(2, phone);
                        ps.setInt(3, vehicleId);
                        ps.setInt(4, (int) days);
                        ps.setDouble(5, rentPerDay);
                        ps.setDouble(6, total);
                        ps.setDate(7, Date.valueOf(rentDate));
                        ps.setDate(8, Date.valueOf(returnDate));

                        ps.executeUpdate();
                    }

                    // UPDATE VEHICLE STATUS

                    String updateSql =
                            "UPDATE vehicles SET status='Rented' " +
                            "WHERE vehicle_id=?";

                    try (PreparedStatement ps =
                                 con.prepareStatement(updateSql)) {

                        ps.setInt(1, vehicleId);
                        ps.executeUpdate();
                    }

                    con.commit();

                    JOptionPane.showMessageDialog(
                            this, "Rental Successfully Saved!");

                    loadRentals();
                    loadVehicles();
                    clearFields();

                } catch (Exception e) {

                    con.rollback();

                    JOptionPane.showMessageDialog(
                            this, "Database Error: " + e.getMessage());

                } finally {

                    con.setAutoCommit(true);
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this, "Error: " + e.getMessage());
        }
    }

    // LOAD RENTAL RECORDS USING ACTUAL COLUMNS

    private void loadRentals() {

        model.setRowCount(0);

        String sql =
                "SELECT rental_id, customer_name, phone, vehicle_id, " +
                "rental_days, rent_per_day, total_bill, rental_date, " +
                "return_date, rental_status " +
                "FROM rentals ORDER BY rental_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{

                        rs.getInt("rental_id"),
                        rs.getString("customer_name"),
                        rs.getString("phone"),
                        rs.getInt("vehicle_id"),
                        rs.getInt("rental_days"),
                        rs.getDouble("rent_per_day"),
                        rs.getDouble("total_bill"),
                        rs.getDate("rental_date"),
                        rs.getDate("return_date"),
                        rs.getString("rental_status")

                });
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this, "Records Error: " + e.getMessage());
        }
    }

    // CLEAR

    private void clearFields() {

        rentalDateField.setText(LocalDate.now().toString());
        returnDateField.setText("");
        rentField.setText("");
        totalField.setText("");

        if (customerBox.getItemCount() > 0) {
            customerBox.setSelectedIndex(0);
        }

        if (vehicleBox.getItemCount() > 0) {
            vehicleBox.setSelectedIndex(0);
        }
    }

    // MAIN

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new RentalFrame());
    }
}
