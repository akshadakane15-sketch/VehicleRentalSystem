
package vehiclerental;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReportsFrame extends JFrame {

    Color navy = new Color(20, 35, 65);
    Color blue = new Color(45, 100, 200);
    Color bg = new Color(242, 245, 250);
    Color white = Color.WHITE;

    JLabel totalRentalsValue;
    JLabel revenueValue;
    JLabel returnedValue;
    JLabel activeValue;

    JTable table;
    DefaultTableModel model;

    public ReportsFrame() {

        setTitle("Vehicle Rental System - Reports");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("RENTAL REPORTS");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(white);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBackground(blue);
        refreshButton.setForeground(white);
        refreshButton.setFocusPainted(false);

        header.add(title, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // MAIN PANEL
        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(bg);
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // KPI PANEL
        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 15));
        cards.setBackground(bg);

        totalRentalsValue = new JLabel("0");
        revenueValue = new JLabel("₹ 0");
        returnedValue = new JLabel("0");
        activeValue = new JLabel("0");

        cards.add(createCard("Total Rentals", totalRentalsValue));
        cards.add(createCard("Total Revenue", revenueValue));
        cards.add(createCard("Returned Rentals", returnedValue));
        cards.add(createCard("Active Rentals", activeValue));

        main.add(cards, BorderLayout.NORTH);

        // TABLE
        String[] columns = {
            "Rental ID", "Customer", "Phone",
            "Vehicle ID", "Days", "Daily Rent",
            "Total Bill", "Rental Date", "Return Date", "Status"
        };

        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);

        table.setRowHeight(25);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(navy);
        table.getTableHeader().setForeground(white);

        JScrollPane scroll = new JScrollPane(table);
        main.add(scroll, BorderLayout.CENTER);

        add(main, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadReports());

        loadReports();
    }

    private JPanel createCard(String heading, JLabel value) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(white);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 235)),
            BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));

        JLabel title = new JLabel(heading);
        title.setFont(new Font("Arial", Font.BOLD, 14));
        title.setForeground(navy);

        value.setFont(new Font("Arial", Font.BOLD, 25));
        value.setForeground(blue);

        card.add(title, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    private void loadReports() {

        model.setRowCount(0);

        try (Connection con = DBConnection.getConnection()) {

            // TOTAL RENTALS
            String totalQuery = "SELECT COUNT(*) FROM rentals";

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(totalQuery)) {

                if (rs.next()) {
                    totalRentalsValue.setText(rs.getString(1));
                }
            }

            // TOTAL REVENUE
            String revenueQuery =
                "SELECT COALESCE(SUM(total_bill),0) FROM rentals";

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(revenueQuery)) {

                if (rs.next()) {
                    revenueValue.setText("₹ " + rs.getString(1));
                }
            }

            // RETURNED RENTALS
            String returnedQuery =
                "SELECT COUNT(*) FROM rentals WHERE rental_status='Returned'";

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(returnedQuery)) {

                if (rs.next()) {
                    returnedValue.setText(rs.getString(1));
                }
            }

            // ACTIVE RENTALS
            String activeQuery =
                "SELECT COUNT(*) FROM rentals WHERE rental_status='Active'";

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(activeQuery)) {

                if (rs.next()) {
                    activeValue.setText(rs.getString(1));
                }
            }

            // RENTAL TABLE
            String query = "SELECT * FROM rentals ORDER BY rental_id DESC";

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(query)) {

                while (rs.next()) {

                    model.addRow(new Object[] {
                        rs.getInt("rental_id"),
                        rs.getString("customer_name"),
                        rs.getString("phone"),
                        rs.getInt("vehicle_id"),
                        rs.getInt("rental_days"),
                        rs.getBigDecimal("rent_per_day"),
                        rs.getBigDecimal("total_bill"),
                        rs.getDate("rental_date"),
                        rs.getDate("return_date"),
                        rs.getString("rental_status")
                    });
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Report Load Error: " + e.getMessage());
        }
    }
}