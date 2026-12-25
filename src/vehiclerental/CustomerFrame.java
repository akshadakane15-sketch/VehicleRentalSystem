
package vehiclerental;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class CustomerFrame extends JFrame {

    private JTextField nameField, phoneField, emailField, addressField, searchField;
    private JTable customerTable;
    private DefaultTableModel tableModel;

    private final Color navy = new Color(25, 42, 86);
    private final Color blue = new Color(45, 105, 190);
    private final Color bg = new Color(243, 246, 251);
    private final Color green = new Color(35, 155, 105);
    private final Color red = new Color(210, 65, 65);
    private final Color orange = new Color(230, 145, 40);

    public CustomerFrame() {

        setTitle("Vehicle Rental System - Customer Management");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(bg);

        createHeader();
        createForm();
        createSearch();
        createTable();

        loadCustomers();
        setVisible(true);
    }

    // HEADER
    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setPreferredSize(new Dimension(1100, 85));
        header.setBorder(
                BorderFactory.createEmptyBorder(15, 25, 15, 25)
        );

        JLabel title = new JLabel("CUSTOMER MANAGEMENT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Vehicle Rental System  |  Customer Records"
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(200, 215, 240));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);
    }

    // CUSTOMER FORM
    private void createForm() {

        JPanel form = new JPanel(new GridLayout(2, 4, 15, 12));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 230, 240)
                ),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        nameField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        addressField = new JTextField();

        addField(form, "Customer Name", nameField);
        addField(form, "Phone Number", phoneField);
        addField(form, "Email Address", emailField);
        addField(form, "Address", addressField);

        JPanel buttons = new JPanel(new FlowLayout(
                FlowLayout.LEFT, 12, 12
        ));
        buttons.setBackground(bg);

        JButton addButton = createButton("Add Customer", green);
        JButton updateButton = createButton("Update", blue);
        JButton deleteButton = createButton("Delete", red);
        JButton clearButton = createButton("Clear", orange);
        JButton refreshButton = createButton("Refresh", navy);

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        buttons.add(refreshButton);

        addButton.addActionListener(e -> addCustomer());
        updateButton.addActionListener(e -> updateCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> loadCustomers());

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(bg);
        content.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 10, 25)
        );

        JLabel formTitle = new JLabel("  CUSTOMER DETAILS");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        formTitle.setForeground(navy);

        JPanel top = new JPanel(new BorderLayout(5, 10));
        top.setBackground(bg);
        top.add(formTitle, BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        content.add(top, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
    }

    private void addField(JPanel panel, String title, JTextField field) {

        JPanel item = new JPanel(new BorderLayout(5, 7));
        item.setBackground(Color.WHITE);

        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(75, 85, 105));

        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(200, 35));

        item.add(label, BorderLayout.NORTH);
        item.add(field, BorderLayout.CENTER);

        panel.add(item);
    }

    // SEARCH
    private void createSearch() {

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 12)
        );
        searchPanel.setBackground(bg);

        JLabel searchTitle = new JLabel("Search Customer:");
        searchTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchTitle.setForeground(navy);

        searchField = new JTextField(25);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(250, 35));

        JButton searchButton = createButton("Search", blue);
        JButton showAllButton = createButton("Show All", navy);

        searchButton.addActionListener(e -> searchCustomers());

        searchField.addActionListener(e -> searchCustomers());

        showAllButton.addActionListener(e -> {
            searchField.setText("");
            loadCustomers();
        });

        searchPanel.add(searchTitle);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(bg);
        wrapper.add(searchPanel, BorderLayout.CENTER);

        add(wrapper, BorderLayout.SOUTH);
    }

    // TABLE DESIGN
    private void createTable() {

        tableModel = new DefaultTableModel(
                new String[]{
                        "ID", "Customer Name", "Phone",
                        "Email", "Address"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customerTable = new JTable(tableModel);

        customerTable.setRowHeight(30);
        customerTable.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        customerTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        customerTable.setSelectionBackground(
                new Color(210, 225, 250)
        );

        customerTable.setSelectionForeground(Color.BLACK);
        customerTable.setGridColor(new Color(230, 235, 242));

        JTableHeader header = customerTable.getTableHeader();
        header.setBackground(navy);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(100, 38));

        customerTable.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        fillFields();
                    }
                });

        JScrollPane scroll = new JScrollPane(customerTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(bg);
        tablePanel.setBorder(
                BorderFactory.createEmptyBorder(10, 25, 15, 25)
        );

        JLabel tableTitle = new JLabel("  CUSTOMER RECORDS");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        tableTitle.setForeground(navy);
        tableTitle.setBorder(
                BorderFactory.createEmptyBorder(10, 0, 12, 0)
        );

        tablePanel.add(tableTitle, BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);

        add(tablePanel, BorderLayout.SOUTH);
    }

    // BUTTON DESIGN
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private Connection connect() throws SQLException {
        return DBConnection.getConnection();
    }

    // LOAD CUSTOMERS
    private void loadCustomers() {

        tableModel.setRowCount(0);

        String sql =
                "SELECT * FROM customers ORDER BY customer_id DESC";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("customer_id"),
                        rs.getString("customer_name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address")
                });
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // VALIDATION
    private boolean validateFields() {

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Please enter customer name."
            );
            return false;
        }

        if (!phone.matches("[0-9]{10}")) {
            JOptionPane.showMessageDialog(
                    this, "Enter a valid 10-digit phone number."
            );
            return false;
        }

        if (!email.isEmpty() &&
                !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            JOptionPane.showMessageDialog(
                    this, "Enter a valid email address."
            );
            return false;
        }

        return true;
    }

    // ADD CUSTOMER
    private void addCustomer() {

        if (!validateFields()) return;

        String sql =
                "INSERT INTO customers " +
                "(customer_name, phone, email, address) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, phoneField.getText().trim());
            ps.setString(3, emailField.getText().trim());
            ps.setString(4, addressField.getText().trim());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this, "Customer added successfully!"
            );

            clearFields();
            loadCustomers();

        } catch (SQLIntegrityConstraintViolationException ex) {

            JOptionPane.showMessageDialog(
                    this, "This phone number already exists."
            );

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // FILL FIELDS
    private void fillFields() {

        int row = customerTable.getSelectedRow();

        if (row < 0) return;

        nameField.setText(
                String.valueOf(tableModel.getValueAt(row, 1))
        );

        phoneField.setText(
                String.valueOf(tableModel.getValueAt(row, 2))
        );

        Object email = tableModel.getValueAt(row, 3);
        emailField.setText(email == null ? "" : email.toString());

        Object address = tableModel.getValueAt(row, 4);
        addressField.setText(
                address == null ? "" : address.toString()
        );
    }

    // UPDATE
    private void updateCustomer() {

        int row = customerTable.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this, "Select a customer from the table first."
            );
            return;
        }

        if (!validateFields()) return;

        int customerId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        String sql =
                "UPDATE customers SET customer_name=?, phone=?, " +
                "email=?, address=? WHERE customer_id=?";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, phoneField.getText().trim());
            ps.setString(3, emailField.getText().trim());
            ps.setString(4, addressField.getText().trim());
            ps.setInt(5, customerId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this, "Customer updated successfully!"
            );

            clearFields();
            loadCustomers();

        } catch (SQLIntegrityConstraintViolationException ex) {

            JOptionPane.showMessageDialog(
                    this, "That phone number belongs to another customer."
            );

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // DELETE
    private void deleteCustomer() {

        int row = customerTable.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this, "Select a customer to delete."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this customer?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        int customerId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        String sql =
                "DELETE FROM customers WHERE customer_id=?";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this, "Customer deleted successfully!"
            );

            clearFields();
            loadCustomers();

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // SEARCH
    private void searchCustomers() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadCustomers();
            return;
        }

        tableModel.setRowCount(0);

        String sql =
                "SELECT * FROM customers " +
                "WHERE customer_name LIKE ? OR phone LIKE ? " +
                "ORDER BY customer_id DESC";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                            rs.getInt("customer_id"),
                            rs.getString("customer_name"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            rs.getString("address")
                    });
                }
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // CLEAR
    private void clearFields() {

        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");

        customerTable.clearSelection();
    }

    // ERROR
    private void showError(Exception ex) {

        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
