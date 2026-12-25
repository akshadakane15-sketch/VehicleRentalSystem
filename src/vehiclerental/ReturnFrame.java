
package vehiclerental;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ReturnFrame extends JFrame {

    private JTextField rentalIdField;
    private JTextField customerField;
    private JTextField vehicleField;
    private JTextField rentField;
    private JTextField returnDateField;
    private JTextField totalField;

    private JButton searchButton;
    private JButton returnButton;
    private JButton clearButton;

    private JTable table;
    private DefaultTableModel model;

    private int vehicleId;
    private double rentPerDay;
    private LocalDate rentalDate;

    private Color navy = new Color(25, 42, 86);
    private Color blue = new Color(45, 105, 190);
    private Color bg = new Color(243, 246, 251);
    private Color green = new Color(35, 155, 105);

    public ReturnFrame() {

        setTitle("Vehicle Rental System - Return Vehicle");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(bg);
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("RETURN VEHICLE");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Vehicle Rental Management System"
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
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
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        rentalIdField = new JTextField();
        customerField = new JTextField();
        vehicleField = new JTextField();
        rentField = new JTextField();
        returnDateField = new JTextField(LocalDate.now().toString());
        totalField = new JTextField();

        customerField.setEditable(false);
        vehicleField.setEditable(false);
        rentField.setEditable(false);
        totalField.setEditable(false);

        addField(form, "Rental ID", rentalIdField);
        addField(form, "Customer Name", customerField);
        addField(form, "Vehicle Number", vehicleField);
        addField(form, "Rent Per Day", rentField);
        addField(form, "Return Date (YYYY-MM-DD)", returnDateField);
        addField(form, "Total Rent", totalField);

        // BUTTONS
        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10)
        );
        buttons.setBackground(Color.WHITE);

        searchButton = new JButton("Search Rental");
        returnButton = new JButton("Return Vehicle");
        clearButton = new JButton("Clear");

        styleButton(searchButton, blue);
        styleButton(returnButton, green);
        styleButton(clearButton, navy);

        buttons.add(searchButton);
        buttons.add(returnButton);
        buttons.add(clearButton);

        JPanel formCard = new JPanel(new BorderLayout(10, 10));
        formCard.setBackground(Color.WHITE);
        formCard.add(form, BorderLayout.CENTER);
        formCard.add(buttons, BorderLayout.SOUTH);

        // TABLE
        String[] columns = {
                "Rental ID", "Customer Name", "Phone",
                "Vehicle ID", "Rental Date", "Return Date",
                "Total Bill", "Status"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(210, 225, 250));
        table.setGridColor(new Color(225, 230, 240));

        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableHeader.setBackground(navy);
        tableHeader.setForeground(Color.WHITE);
        tableHeader.setPreferredSize(new Dimension(100, 38));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JLabel tableTitle = new JLabel("  RENTAL RECORDS");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(navy);
        tableTitle.setBorder(
                BorderFactory.createEmptyBorder(10, 0, 10, 0)
        );

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBackground(bg);
        content.add(formCard, BorderLayout.NORTH);
        content.add(tableCard, BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);

        add(main);

        searchButton.addActionListener(e -> searchRental());
        returnButton.addActionListener(e -> returnVehicle());
        clearButton.addActionListener(e -> clearFields());

        loadRentals();
    }

    private void addField(
            JPanel panel, String label, JTextField field) {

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
        button.setPreferredSize(new Dimension(150, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // SEARCH RENTAL
    private void searchRental() {

        try {

            if (rentalIdField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                        this, "Enter Rental ID first!");
                return;
            }

            int rentalId = Integer.parseInt(
                    rentalIdField.getText().trim());

            String sql =
                    "SELECT r.customer_name, r.phone, r.vehicle_id, " +
                    "r.rental_date, r.rental_status, " +
                    "r.rent_per_day, v.vehicle_no " +
                    "FROM rentals r " +
                    "JOIN vehicles v ON r.vehicle_id = v.vehicle_id " +
                    "WHERE r.rental_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, rentalId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        String status =
                                rs.getString("rental_status");

                        if (status != null &&
                                status.equalsIgnoreCase("Returned")) {

                            JOptionPane.showMessageDialog(
                                    this, "Vehicle already returned!");

                            return;
                        }

                        customerField.setText(
                                rs.getString("customer_name"));

                        vehicleField.setText(
                                rs.getString("vehicle_no"));

                        rentPerDay =
                                rs.getDouble("rent_per_day");

                        rentField.setText(
                                String.valueOf(rentPerDay));

                        rentalDate =
                                rs.getDate("rental_date").toLocalDate();

                        vehicleId =
                                rs.getInt("vehicle_id");

                        calculateRent();

                    } else {

                        JOptionPane.showMessageDialog(
                                this, "Rental ID not found!");
                    }
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this, "Search Error: " + e.getMessage());
        }
    }

    // CALCULATE RENT
    private void calculateRent() {

        try {

            if (rentalDate == null) {
                return;
            }

            LocalDate returnDate =
                    LocalDate.parse(returnDateField.getText().trim());

            long days = ChronoUnit.DAYS.between(
                    rentalDate, returnDate);

            if (days < 1) {
                days = 1;
            }

            double total = days * rentPerDay;

            totalField.setText(String.format("%.2f", total));

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this, "Enter valid return date!");
        }
    }

    // RETURN VEHICLE
    private void returnVehicle() {

        Connection con = null;

        try {

            if (customerField.getText().isEmpty()) {

                JOptionPane.showMessageDialog(
                        this, "First search Rental ID!");
                return;
            }

            LocalDate returnDate =
                    LocalDate.parse(returnDateField.getText().trim());

            if (returnDate.isBefore(rentalDate)) {

                JOptionPane.showMessageDialog(
                        this, "Return date cannot be before rental date!");
                return;
            }

            calculateRent();

            double total =
                    Double.parseDouble(totalField.getText());

            int rentalId =
                    Integer.parseInt(rentalIdField.getText().trim());

            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // UPDATE RENTAL RECORD
            String sql =
                    "UPDATE rentals SET return_date=?, " +
                    "total_bill=?, rental_status='Returned' " +
                    "WHERE rental_id=?";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setDate(1, Date.valueOf(returnDate));
                ps.setDouble(2, total);
                ps.setInt(3, rentalId);

                ps.executeUpdate();
            }

            // UPDATE VEHICLE STATUS
            String vehicleSql =
                    "UPDATE vehicles SET status='Available' " +
                    "WHERE vehicle_id=?";

            try (PreparedStatement ps2 =
                         con.prepareStatement(vehicleSql)) {

                ps2.setInt(1, vehicleId);
                ps2.executeUpdate();
            }

            con.commit();

            JOptionPane.showMessageDialog(
                    this, "Vehicle Returned Successfully!");

            loadRentals();
            clearFields();

        } catch (Exception e) {

            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (SQLException ex) {
                e.printStackTrace();
            }

            JOptionPane.showMessageDialog(
                    this, "Return Error: " + e.getMessage());

        } finally {

            try {
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    // LOAD RENTAL RECORDS
    private void loadRentals() {

        model.setRowCount(0);

        String sql =
                "SELECT rental_id, customer_name, phone, vehicle_id, " +
                "rental_date, return_date, total_bill, rental_status " +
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
                        rs.getDate("rental_date"),
                        rs.getDate("return_date"),
                        rs.getDouble("total_bill"),
                        rs.getString("rental_status")

                });
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this, "Load Error: " + e.getMessage());
        }
    }

    // CLEAR FIELDS
    private void clearFields() {

        rentalIdField.setText("");
        customerField.setText("");
        vehicleField.setText("");
        rentField.setText("");
        totalField.setText("");

        returnDateField.setText(LocalDate.now().toString());

        rentalDate = null;
        rentPerDay = 0;
        vehicleId = 0;
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ReturnFrame().setVisible(true);
        });
    }
}
