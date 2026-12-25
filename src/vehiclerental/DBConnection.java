package vehiclerental;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/vehicle_rental_db";

    private static final String USER = "root";

    // इथे तुझा MySQL password टाक
    private static final String PASSWORD = "akshada@15";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}