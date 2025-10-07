package dao;

import db.DatabaseConnection;
import model.User;

import java.sql.*;
import java.util.*;
import javax.mail.*;
import javax.mail.internet.*;

public class UserDAO {

    // Перевірка унікальності імені
    // Перевірка унікальності імені (використовує передане з’єднання)
    // Старий виклик для Main
    // Перевірка унікальності імені з Connection (використовується всередині DAO)
    public static boolean isNameTaken(Connection conn, String name) {
        try {
            String sql = "SELECT id FROM users WHERE name = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);

            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }

    // Зручна версія для виклику з Main (сама відкриває connection)
    public static boolean isNameTaken(String name) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return isNameTaken(conn, name);
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }


    public static boolean register(User user) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (isNameTaken(conn, user.getName())) {
                System.out.println("❌ Ім'я вже зайняте!");
                return false;
            }

            int verificationCode = new Random().nextInt(900000) + 100000;

            // Спочатку надсилаємо код на пошту
            sendEmail(user.getEmail(), "Підтвердження реєстрації",
                    "Ваш код підтвердження: " + verificationCode);

            System.out.print("Введіть код підтвердження з пошти: ");
            Scanner sc = new Scanner(System.in);
            boolean verified = false;

            for (int attempts = 0; attempts < 3; attempts++) {
                System.out.print("Введіть код підтвердження з пошти: ");
                String enteredStr = sc.nextLine();

                int entered;
                try {
                    entered = Integer.parseInt(enteredStr.trim());
                } catch (NumberFormatException e) {
                    System.out.println("❌ Ви ввели некоректний код.");
                    continue; // не рахуємо як вдалу спробу
                }

                if (entered == verificationCode) {
                    verified = true;
                    break;
                } else {
                    System.out.println("❌ Код невірний.");
                }
            }
            if (!verified) {
                System.out.println("❌ Реєстрацію скасовано після 3 невдалих спроб.");
                return false;
            }

            String sql = "INSERT INTO users (name, password, email, code) VALUES (?, ?, ?, 1)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getEmail());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Реєстрація успішна та email підтверджено!");
                return true;
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }



    // Авторизація (дозволяє тільки підтвердженим користувачам)
    public static User login(String name, String password) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE name = ? AND password = ? AND code = 1";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, password); // уже хешований

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("password"),
                        rs.getString("email")
                );
            } else {
                System.out.println("❌ Невірні дані або email ще не підтверджено!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Оновлення імені
    public static boolean updateName(User user, String newName) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE users SET name = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, newName);
            stmt.setInt(2, user.getId());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                user = new User(user.getId(), newName, user.getPassword(), user.getEmail());
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Оновлення пароля
    public static boolean updatePassword(User user, String newPassword) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE users SET password = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, newPassword); // уже хешований
            stmt.setInt(2, user.getId());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                user = new User(user.getId(), user.getName(), newPassword, user.getEmail());
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Відправка листа
    private static void sendEmail(String to, String subject, String text) {
        final String from = "scriny.code@gmail.com";
        final String password = "apea kosk ruxn vtft"; // APP password

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props,
                new javax.mail.Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(from, password);
                    }
                });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(text);

            Transport.send(message);
            System.out.println("📧 Лист надіслано: " + to);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}
