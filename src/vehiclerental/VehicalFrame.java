package vehiclerental;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class VehicalFrame extends JFrame {

    private JTextField vehicleNoField, modelField, rentField, searchField;
    private JComboBox<String> typeBox, statusBox;
    private JTable vehicleTable;
    private DefaultTableModel tableModel;

    private final Color navy = new Color(20, 35, 65);
    private final Color blue = new Color(45, 100, 200);
    private final Color bg = new Color(240, 244, 250);
    private final Color white = Color.WHITE;

    public VehicalFrame() {

        setTitle("Vehicle Rental System - Manage Vehicles");
        setSize(1150, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(bg);

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel heading = new JLabel("Manage Vehicles");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(white);

        JLabel subtitle = new JLabel(
                "Add, update and manage your rental vehicles");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(200, 215, 235));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(navy);
        titlePanel.add(heading);
        titlePanel.add(Box.createVerticalStrut(8));
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // FORM CARD
        JPanel formCard = new JPanel(new BorderLayout(10, 15));
        formCard.setBackground(white);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240)),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)));

        JLabel formTitle = new JLabel("Vehicle Details");
        formTitle.setFont(new Font("Arial", Font.BOLD, 20));
        formTitle.setForeground(navy);

        vehicleNoField = new JTextField();
        modelField = new JTextField();
        rentField = new JTextField();

        typeBox = new JComboBox<>(
                new String[]{"Bike", "Car", "Scooter"});

        statusBox = new JComboBox<>(
                new String[]{"Available", "Rented"});

        styleField(vehicleNoField);
        styleField(modelField);
        styleField(rentField);
        styleCombo(typeBox);
        styleCombo(statusBox);

        JPanel form = new JPanel(new GridLayout(5, 2, 20, 15));
        form.setBackground(white);

        addFormRow(form, "Vehicle Number", vehicleNoField);
        addFormRow(form, "Vehicle Type", typeBox);
        addFormRow(form, "Model Name", modelField);
        addFormRow(form, "Rent Per Day (Rs.)", rentField);
        addFormRow(form, "Vehicle Status", statusBox);

        JButton addButton = createButton("Add Vehicle", blue);
        JButton updateButton = createButton("Update", navy);
        JButton deleteButton = createButton("Delete", new Color(200, 55, 55));
        JButton clearButton = createButton("Clear", new Color(100, 110, 125));
        JButton refreshButton = createButton("Refresh", new Color(30, 145, 110));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        buttons.setBackground(white);

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        buttons.add(refreshButton);

        JPanel formContent = new JPanel(new BorderLayout(10, 20));
        formContent.setBackground(white);
        formContent.add(form, BorderLayout.CENTER);
        formContent.add(buttons, BorderLayout.SOUTH);

        formCard.add(formTitle, BorderLayout.NORTH);
        formCard.add(formContent, BorderLayout.CENTER);

        // VEHICLE TABLE
        tableModel = new DefaultTableModel(
                new String[]{
                    "ID", "Vehicle Number", "Type",
                    "Model", "Rent Per Day", "Status"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        vehicleTable = new JTable(tableModel);
        vehicleTable.setRowHeight(30);
        vehicleTable.setFont(new Font("Arial", Font.PLAIN, 14));
        vehicleTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);
        vehicleTable.setGridColor(new Color(225, 230, 238));
        vehicleTable.setSelectionBackground(new Color(210, 225, 250));
        vehicleTable.setSelectionForeground(navy);
        vehicleTable.setShowVerticalLines(false);

        JTableHeader tableHeader = vehicleTable.getTableHeader();
        tableHeader.setBackground(navy);
        tableHeader.setForeground(white);
        tableHeader.setFont(new Font("Arial", Font.BOLD, 14));
        tableHeader.setPreferredSize(new Dimension(0, 38));

        JScrollPane scrollPane = new JScrollPane(vehicleTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(
                new Color(220, 228, 240)));

        // SEARCH PANEL
        searchField = new JTextField(18);
        styleField(searchField);

        JButton searchButton = createButton("Search", blue);
        JButton showAllButton = createButton("Show All", navy);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setBackground(white);
        searchPanel.add(new JLabel("Search Vehicle:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        JPanel tableTop = new JPanel(new BorderLayout());
        tableTop.setBackground(white);

        JLabel tableTitle = new JLabel("Vehicle Records");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 20));
        tableTitle.setForeground(navy);

        tableTop.add(tableTitle, BorderLayout.WEST);
        tableTop.add(searchPanel, BorderLayout.EAST);

        JPanel tableCard = new JPanel(new BorderLayout(10, 15));
        tableCard.setBackground(white);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240)),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)));

        tableCard.add(tableTop, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // MAIN CONTENT
        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setBackground(bg);
        content.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        content.add(formCard, BorderLayout.NORTH);
        content.add(tableCard, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addVehicle());
        updateButton.addActionListener(e -> updateVehicle());
        deleteButton.addActionListener(e -> deleteVehicle());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> loadVehicles());

        searchButton.addActionListener(e -> searchVehicle());

        showAllButton.addActionListener(e -> {
            searchField.setText("");
            loadVehicles();
        });

        searchField.addActionListener(e -> searchVehicle());

        vehicleTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && vehicleTable.getSelectedRow() != -1) {
                fillFormFromTable();
            }
        });

        loadVehicles();
        setVisible(true);
    }

    private void addFormRow(JPanel panel, String name, JComponent field) {
        JLabel label = new JLabel(name);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(navy);
        panel.add(label);
        panel.add(field);
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(200, 35));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 215, 230)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("Arial", Font.PLAIN, 14));
        combo.setBackground(white);
        combo.setPreferredSize(new Dimension(200, 35));
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(white);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(130, 38));
        return button;
    }

    private boolean validateForm() {
        if (vehicleNoField.getText().trim().isEmpty()
                || modelField.getText().trim().isEmpty()
                || rentField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return false;
        }

        try {
            double rent = Double.parseDouble(rentField.getText().trim());

            if (!Double.isFinite(rent) || rent <= 0) {
                JOptionPane.showMessageDialog(
                        this, "Rent must be greater than zero.");
                return false;
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this, "Enter a valid rent amount.");
            return false;
        }

        return true;
    }

    private void addVehicle() {
        if (!validateForm()) return;

        String sql = "INSERT INTO vehicles "
                + "(vehicle_no, vehicle_type, model, rent_per_day, status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, vehicleNoField.getText().trim());
            ps.setString(2, typeBox.getSelectedItem().toString());
            ps.setString(3, modelField.getText().trim());
            ps.setDouble(4, Double.parseDouble(rentField.getText().trim()));
            ps.setString(5, statusBox.getSelectedItem().toString());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Vehicle added successfully!");

            clearForm();
            loadVehicles();

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void updateVehicle() {
        int row = vehicleTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a vehicle from the table.");
            return;
        }

        if (!validateForm()) return;

        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());

        String sql = "UPDATE vehicles SET vehicle_no=?, "
                + "vehicle_type=?, model=?, rent_per_day=?, status=? "
                + "WHERE vehicle_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, vehicleNoField.getText().trim());
            ps.setString(2, typeBox.getSelectedItem().toString());
            ps.setString(3, modelField.getText().trim());
            ps.setDouble(4, Double.parseDouble(rentField.getText().trim()));
            ps.setString(5, statusBox.getSelectedItem().toString());
            ps.setInt(6, id);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Vehicle updated successfully!");

            clearForm();
            loadVehicles();

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void deleteVehicle() {
        int row = vehicleTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a vehicle to delete.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this vehicle?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) return;

        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());

        String sql = "DELETE FROM vehicles WHERE vehicle_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Vehicle deleted successfully!");

            clearForm();
            loadVehicles();

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void loadVehicles() {
        tableModel.setRowCount(0);

        String sql = "SELECT vehicle_id, vehicle_no, vehicle_type, "
                + "model, rent_per_day, status FROM vehicles "
                + "ORDER BY vehicle_id";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("vehicle_id"),
                    rs.getString("vehicle_no"),
                    rs.getString("vehicle_type"),
                    rs.getString("model"),
                    rs.getBigDecimal("rent_per_day"),
                    rs.getString("status")
                });
            }

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void searchVehicle() {
        tableModel.setRowCount(0);

        String search = searchField.getText().trim();

        String sql = "SELECT vehicle_id, vehicle_no, vehicle_type, "
                + "model, rent_per_day, status FROM vehicles "
                + "WHERE vehicle_no LIKE ? OR model LIKE ? "
                + "ORDER BY vehicle_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + search + "%");
            ps.setString(2, "%" + search + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getInt("vehicle_id"),
                        rs.getString("vehicle_no"),
                        rs.getString("vehicle_type"),
                        rs.getString("model"),
                        rs.getBigDecimal("rent_per_day"),
                        rs.getString("status")
                    });
                }
            }

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No vehicle found!");
            }

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void fillFormFromTable() {
        int row = vehicleTable.getSelectedRow();

        vehicleNoField.setText(tableModel.getValueAt(row, 1).toString());
        typeBox.setSelectedItem(tableModel.getValueAt(row, 2).toString());
        modelField.setText(tableModel.getValueAt(row, 3).toString());
        rentField.setText(tableModel.getValueAt(row, 4).toString());
        statusBox.setSelectedItem(tableModel.getValueAt(row, 5).toString());
    }

    private void clearForm() {
        vehicleNoField.setText("");
        modelField.setText("");
        rentField.setText("");
        typeBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
        vehicleTable.clearSelection();
        vehicleNoField.requestFocusInWindow();
    }

    private void showDatabaseError(SQLException ex) {
        ex.printStackTrace();

        JOptionPane.showMessageDialog(
                this,
                "Database error:\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(VehicalFrame::new);
    }
}