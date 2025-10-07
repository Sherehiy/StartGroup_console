package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/StartGroup_bd";
    private static final String USER = "root"; // твій логін MySQL
    private static final String PASSWORD = ""; // твій пароль MySQL


    private static Connection connection;

    // Метод отримання з’єднання

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {

            try {
                Class.forName("com.mysql.cj.jdbc.Driver"); // підключаємо драйвер
                connection = DriverManager.getConnection(URL, USER, PASSWORD);

            } catch (ClassNotFoundException e) {
                System.out.println("❌ Драйвер не знайдено!");
                e.printStackTrace();
            } catch (SQLException e) {
                System.out.println("❌ Помилка підключення!");
                e.printStackTrace();
            }
        }
        return connection;
    }
}
