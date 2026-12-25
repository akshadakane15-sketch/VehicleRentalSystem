
package vehiclerental;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class DashboardFrame extends JFrame {

    Color navy = new Color(20, 35, 65);
    Color blue = new Color(45, 100, 200);
    Color bg = new Color(242, 245, 250);
    Color white = Color.WHITE;

    public DashboardFrame() {

        setTitle("Vehicle Rental System - Admin Dashboard");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(navy);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel("VEHICLE RENTAL");
        logo.setFont(new Font("Arial", Font.BOLD, 19));
        logo.setForeground(white);

        JLabel admin = new JLabel("ADMIN PANEL");
        admin.setFont(new Font("Arial", Font.PLAIN, 13));
        admin.setForeground(Color.LIGHT_GRAY);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(admin);
        sidebar.add(Box.createVerticalStrut(40));

        sidebar.add(menuButton("Dashboard"));
        sidebar.add(Box.createVerticalStrut(15));

        sidebar.add(menuButton("Manage Vehicles"));
        sidebar.add(Box.createVerticalStrut(15));

        sidebar.add(menuButton("Manage Customers"));
        sidebar.add(Box.createVerticalStrut(15));

        sidebar.add(menuButton("Rental Booking"));
        sidebar.add(Box.createVerticalStrut(15));

        sidebar.add(menuButton("Vehicle Return"));
        sidebar.add(Box.createVerticalStrut(15));

        sidebar.add(menuButton("Reports"));

        add(sidebar, BorderLayout.WEST);

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(white);
        header.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(navy);

        JLabel profile = new JLabel("Admin | Vehicle Rental System");
        profile.setFont(new Font("Arial", Font.PLAIN, 14));
        profile.setForeground(blue);

        header.add(title, BorderLayout.WEST);
        header.add(profile, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // MAIN PANEL
        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBackground(bg);
        main.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel welcome = new JLabel(
                "Welcome to Vehicle Rental Management");
        welcome.setFont(new Font("Arial", Font.BOLD, 21));
        welcome.setForeground(navy);

        JLabel subtitle = new JLabel(
                "Manage vehicles, customers and rental bookings easily.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        main.add(welcome);
        main.add(Box.createVerticalStrut(10));
        main.add(subtitle);
        main.add(Box.createVerticalStrut(25));

        // KPI CARDS
        JPanel stats = new JPanel(new GridLayout(1, 4, 15, 15));
        stats.setBackground(bg);
        stats.setMaximumSize(new Dimension(2000, 115));

        stats.add(createKpiCard(
                "Total Vehicles", getCount("vehicles"), blue));

        stats.add(createKpiCard(
                "Total Customers", getCount("customers"),
                new Color(30, 145, 115)));

        stats.add(createKpiCard(
                "Total Rentals", getCount("rentals"),
                new Color(130, 75, 190)));

        stats.add(createKpiCard(
                "Total Revenue", getRevenue(),
                new Color(220, 140, 40)));

        main.add(stats);
        main.add(Box.createVerticalStrut(25));

        // MODULE CARDS
        JPanel cards = new JPanel(new GridLayout(3, 2, 20, 20));
        cards.setBackground(bg);

        cards.add(createCard(
                "Manage Vehicles",
                "Add, update and manage vehicles.",
                blue,
                () -> new VehicalFrame().setVisible(true)));

        cards.add(createCard(
                "Manage Customers",
                "View and manage customer details.",
                new Color(30, 145, 115),
                () -> new CustomerFrame().setVisible(true)));

        cards.add(createCard(
                "Rental Booking",
                "Manage vehicle rental bookings.",
                new Color(130, 75, 190),
                () -> new RentalFrame().setVisible(true)));

        cards.add(createCard(
                "Vehicle Return",
                "Manage vehicle returns and billing.",
                new Color(220, 140, 40),
                () -> new ReturnFrame().setVisible(true)));

        // REPORTS CARD
        cards.add(createCard(
                "Reports",
                "View rental records and reports.",
                new Color(40, 150, 180),
                () -> openReports()));

        main.add(cards);

        add(main, BorderLayout.CENTER);

        setVisible(true);
    }

    // OPEN REPORTS
    private void openReports() {

        try {
            ReportsFrame report = new ReportsFrame();

            report.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            report.setLocationRelativeTo(this);
            report.setVisible(true);
            report.toFront();
            report.requestFocus();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Reports Open Error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);

            e.printStackTrace();
        }
    }

    // DATABASE COUNT
    private String getCount(String tableName) {

        String query = "SELECT COUNT(*) FROM " + tableName;

        try (
                Connection con = DBConnection.getConnection();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(query)
        ) {

            if (rs.next()) {
                return String.valueOf(rs.getInt(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "Error";
        }

        return "0";
    }

    // TOTAL REVENUE
    private String getRevenue() {

        String query =
                "SELECT COALESCE(SUM(total_bill),0) FROM rentals";

        try (
                Connection con = DBConnection.getConnection();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(query)
        ) {

            if (rs.next()) {
                return "Rs. " + rs.getString(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "Error";
        }

        return "Rs. 0";
    }

    // SIDEBAR BUTTON
    private JButton menuButton(String text) {

        JButton btn = new JButton(text);

        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setForeground(white);
        btn.setBackground(navy);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(190, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {

            switch (text) {

                case "Manage Vehicles":
                    new VehicalFrame().setVisible(true);
                    break;

                case "Manage Customers":
                    new CustomerFrame().setVisible(true);
                    break;

                case "Rental Booking":
                    new RentalFrame().setVisible(true);
                    break;

                case "Vehicle Return":
                    new ReturnFrame().setVisible(true);
                    break;

                case "Reports":
                    openReports();
                    break;

                case "Dashboard":
                    JOptionPane.showMessageDialog(
                            this,
                            "You are already on Dashboard.");
                    break;
            }
        });

        return btn;
    }

    // MODULE CARD
    private JPanel createCard(
            String title,
            String description,
            Color color,
            Runnable action) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(white);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 235), 1),
                new EmptyBorder(20, 20, 20, 20)));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 19));
        heading.setForeground(color);

        JLabel desc = new JLabel(description);
        desc.setFont(new Font("Arial", Font.PLAIN, 13));
        desc.setForeground(Color.GRAY);

        JButton btn = new JButton("Open Module");

        btn.setBackground(color);
        btn.setForeground(white);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> action.run());

        card.add(heading);
        card.add(Box.createVerticalStrut(12));
        card.add(desc);
        card.add(Box.createVerticalStrut(20));
        card.add(btn);

        return card;
    }

    // KPI CARD
    private JPanel createKpiCard(
            String title,
            String value,
            Color color) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(white);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 235), 1),
                new EmptyBorder(15, 15, 15, 15)));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 13));
        heading.setForeground(Color.GRAY);

        JLabel number = new JLabel(value);
        number.setFont(new Font("Arial", Font.BOLD, 25));
        number.setForeground(color);

        card.add(heading);
        card.add(Box.createVerticalStrut(12));
        card.add(number);

        return card;
    }
}
