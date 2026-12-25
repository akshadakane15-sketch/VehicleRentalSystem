package vehiclerental;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JCheckBox showPassword;

    public LoginFrame() {

        setTitle("Vehicle Rental System - Login");
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // MAIN PANEL
        JPanel main = new JPanel(new GridLayout(1, 2));
        main.setBackground(Color.WHITE);

        // LEFT PANEL
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(new Color(20, 35, 65));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);

        JLabel systemTitle = new JLabel("VEHICLE RENTAL");
        systemTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        systemTitle.setForeground(Color.WHITE);

        JLabel systemTitle2 = new JLabel("MANAGEMENT SYSTEM");
        systemTitle2.setFont(new Font("Segoe UI", Font.BOLD, 22));
        systemTitle2.setForeground(new Color(100, 190, 255));

        JLabel description = new JLabel(
                "<html><center>Manage Vehicles<br>" +
                "Customers & Rentals<br><br>" +
                "Smart Rental Management</center></html>");

        description.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        description.setForeground(Color.LIGHT_GRAY);
        description.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 0;
        left.add(systemTitle, gbc);

        gbc.gridy = 1;
        left.add(systemTitle2, gbc);

        gbc.gridy = 2;
        left.add(description, gbc);

        // RIGHT PANEL
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);

        JPanel loginPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        loginPanel.setBackground(Color.WHITE);
        loginPanel.setPreferredSize(new Dimension(300, 350));

        JLabel loginTitle = new JLabel("Welcome Back!");
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 27));
        loginTitle.setForeground(new Color(20, 35, 65));

        JLabel subtitle = new JLabel("Login to your account");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        usernameField = new JTextField();
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        showPassword = new JCheckBox("Show Password");
        showPassword.setBackground(Color.WHITE);

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBackground(new Color(35, 100, 190));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginButton.setFocusPainted(false);

        JButton clearButton = new JButton("CLEAR");
        clearButton.setBackground(new Color(100, 110, 125));
        clearButton.setForeground(Color.WHITE);
        clearButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        clearButton.setFocusPainted(false);

        loginPanel.add(loginTitle);
        loginPanel.add(subtitle);
        loginPanel.add(userLabel);
        loginPanel.add(usernameField);
        loginPanel.add(passLabel);
        loginPanel.add(passwordField);
        loginPanel.add(showPassword);
        loginPanel.add(loginButton);
        loginPanel.add(clearButton);

        right.add(loginPanel);

        main.add(left);
        main.add(right);

        add(main);

        // SHOW PASSWORD
        showPassword.addActionListener(e -> {

            if (showPassword.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('•');
            }
        });

        // LOGIN BUTTON
        loginButton.addActionListener(e -> login());

        // CLEAR BUTTON
        clearButton.addActionListener(e -> {

            usernameField.setText("");
            passwordField.setText("");

        });
    }

    private void login() {

        String username = usernameField.getText().trim();

        String password =
                new String(passwordField.getPassword());

        // DEMO LOGIN
        if (username.equals("admin")
                && password.equals("admin123")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Login Successful! Welcome Admin.");

            DashboardFrame dashboard = new DashboardFrame();
            dashboard.setVisible(true);

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid Username or Password!",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new LoginFrame().setVisible(true);

        });
    }
}