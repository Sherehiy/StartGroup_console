package dao;

import db.DatabaseConnection;
import model.Task;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PerformsDAO {

    // Додає запис (якщо ще немає)
    public static boolean addPerform(int userId, int taskId) {
        String checkSql = "SELECT id FROM performs WHERE id_users = ? AND id_task = ?";
        String insertSql = "INSERT INTO performs (id_users, id_task, success_user) VALUES (?, ?, 0)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement check = conn.prepareStatement(checkSql)) {

            check.setInt(1, userId);
            check.setInt(2, taskId);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    System.out.println("❌ Ви вже вибрали це завдання.");
                    return false;
                }
            }

            try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
                insert.setInt(1, userId);
                insert.setInt(2, taskId);
                return insert.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Видаляє запис (відмова від завдання)
    public static boolean removePerform(int userId, int taskId) {
        String sql = "DELETE FROM performs WHERE id_users = ? AND id_task = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, taskId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Повертає рядок "name" або "name✅" якщо success_user = 1 (через кому)
    public static String getUsersForTaskWithStatus(int taskId) {
        StringBuilder sb = new StringBuilder();
        String sql = "SELECT u.name, p.success_user " +
                "FROM performs p " +
                "JOIN users u ON p.id_users = u.id " +
                "WHERE p.id_task = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, taskId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (sb.length() > 0) sb.append(", ");
                    String name = rs.getString("name");
                    int successUser = rs.getInt("success_user");
                    if (successUser == 1) sb.append(name).append("✅");
                    else sb.append(name);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sb.toString();
    }

    // Повертає status (0/1) для конкретного юзера по завданню
    public static int getMySuccessUser(int userId, int taskId) {
        String sql = "SELECT success_user FROM performs WHERE id_users = ? AND id_task = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, taskId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("success_user");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Оновлює success_user (0/1)
    public static boolean updateSuccessUser(int userId, int taskId, int successUser) {
        String sql = "UPDATE performs SET success_user = ? WHERE id_users = ? AND id_task = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, successUser);
            ps.setInt(2, userId);
            ps.setInt(3, taskId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public static List<Task> getTasksForUser(int userId) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT t.* FROM task t " +
                "JOIN performs p ON t.id = p.id_task " +
                "WHERE p.id_users = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Task t = new Task(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getInt("success")
                    );
                    tasks.add(t);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return tasks;
    }
}
