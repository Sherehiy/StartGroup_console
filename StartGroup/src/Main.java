
import dao.AdminDAO;
import dao.PerformsDAO;
import dao.TaskDAO;
import dao.UserDAO;
import db.util.PasswordUtil;
import model.Task;
import model.User;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== StartGroup ===");
            System.out.println("1. Реєстрація");
            System.out.println("2. Авторизація");
            System.out.println("3. Вихід");
            System.out.print("Виберіть опцію: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> register();
                case 2 -> login();
                case 3 -> {
                    System.out.println("👋 До побачення!");
                    return;
                }
                default -> System.out.println("❌ Неправильний вибір.");
            }
        }
    }

    private static void register() {
        System.out.print("Введіть ім'я: ");
        String name = sc.nextLine();
        if (name.length() < 4 || UserDAO.isNameTaken(name)) {
            System.out.println("❌ Ім'я некоректне або вже зайняте.");
            return;
        }

        System.out.print("Введіть пароль: ");
        String password = sc.nextLine();
        if (password.length() < 6) {
            System.out.println("❌ Пароль має містити мінімум 6 символів.");
            return;
        }

        System.out.print("Введіть email: ");
        String email = sc.nextLine();
        if (!email.contains("@") || !email.contains(".")) {
            System.out.println("❌ Email некоректний.");
            return;
        }

        String hashed = PasswordUtil.hashPassword(password);
        User user = new User(name, hashed, email);
        if (UserDAO.register(user)) {
            System.out.println("✅ Реєстрація успішна!");
        } else {
            System.out.println("❌ Помилка при реєстрації.");
        }
    }

    private static void login() {
        System.out.print("Введіть ім'я: ");
        String name = sc.nextLine();
        System.out.print("Введіть пароль: ");
        String password = sc.nextLine();

        String hashed = PasswordUtil.hashPassword(password);
        User user = UserDAO.login(name, hashed);

        if (user != null) {
            if (AdminDAO.isAdmin(user.getId())) {
                System.out.println("✅ Вітаю, адмін " + user.getName() + "!");
                adminMenu(user);
            } else {
                System.out.println("✅ Вітаю, " + user.getName() + "!");
                userMenu(user);
            }
        }
        else {
            System.out.println("❌ Невірні дані.");
        }
    }

    private static void userMenu(User user) {
        while (true) {
            System.out.println("\n=== Меню користувача ===");
            System.out.println("1. Профіль");
            System.out.println("2. Мої завдання");
            System.out.println("3. Нове завдання");
            System.out.println("4. Вихід з акаунта");
            System.out.print("Ваш вибір: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> profileMenu(user);
                case 2 -> myTasksMenu(user);
                case 3 -> tasksMenu(user);
                case 4 -> {
                    System.out.println("🔒 Ви вийшли з акаунта.");
                    return;
                }
                default -> System.out.println("❌ Неправильний вибір.");
            }
        }
    }

    private static void profileMenu(User user) {
        while (true) {
            System.out.println("\n=== Профіль ===");
            System.out.println("ID: " + user.getId());
            System.out.println("Ім'я: " + user.getName());
            System.out.println("Email: " + user.getEmail());

            System.out.println("\n1. Змінити ім'я");
            System.out.println("2. Змінити пароль");
            System.out.println("3. Назад");
            System.out.print("Ваш вибір: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> {
                    System.out.print("Введіть поточний пароль: ");
                    String currentPass = sc.nextLine();
                    String hashed = PasswordUtil.hashPassword(currentPass);

                    if (!hashed.equals(user.getPassword())) {
                        System.out.println("❌ Невірний пароль.");
                        break;
                    }

                    System.out.print("Введіть нове ім'я: ");
                    String newName = sc.nextLine();
                    if (newName.length() < 4 || UserDAO.isNameTaken(newName)) {
                        System.out.println("❌ Ім'я некоректне або вже зайняте.");
                        break;
                    }

                    if (UserDAO.updateName(user, newName)) {
                        System.out.println("✅ Ім'я змінено!");
                        user = new User(user.getId(), newName, user.getPassword(), user.getEmail());
                    } else {
                        System.out.println("❌ Помилка при зміні імені.");
                    }
                }
                case 2 -> {
                    System.out.print("Введіть старий пароль: ");
                    String oldPass = sc.nextLine();
                    String hashedOld = PasswordUtil.hashPassword(oldPass);

                    if (!hashedOld.equals(user.getPassword())) {
                        System.out.println("❌ Невірний пароль.");
                        break;
                    }

                    System.out.print("Введіть новий пароль: ");
                    String newPass = sc.nextLine();
                    if (newPass.length() < 6) {
                        System.out.println("❌ Пароль має містити мінімум 6 символів.");
                        break;
                    }

                    String hashedNew = PasswordUtil.hashPassword(newPass);
                    if (UserDAO.updatePassword(user, hashedNew)) {
                        System.out.println("✅ Пароль змінено!");
                        user = new User(user.getId(), user.getName(), hashedNew, user.getEmail());
                    } else {
                        System.out.println("❌ Помилка при зміні пароля.");
                    }
                }
                case 3 -> {
                    return;
                }
                default -> System.out.println("❌ Неправильний вибір.");
            }
        }

    }
    private static void tasksMenu(User user) {
        int page = 1;
        int pageSize = 5;
        int total = TaskDAO.getTasksCount();
        int totalPages = (int) Math.ceil((double) total / pageSize);

        while (true) {
            List<Task> tasks = TaskDAO.getTasksPage(page, pageSize);

            System.out.println("\n=== Список завдань (Сторінка " + page + "/" + totalPages + ") ===");
            System.out.printf("%-3s | %-20s | %-20s | %-10s\n", "№", "Тема", "Хто виконує", "Виконано");

            int index = 1;
            for (Task t : tasks) {
                String executors = PerformsDAO.getUsersForTaskWithStatus(t.getId());
                String successIcon = t.getSuccess() == 1 ? "✅" : "❌";
                System.out.printf("%-3d | %-20s | %-20s | %-10s\n",
                        index, t.getTitle(), executors.isEmpty() ? "-" : executors, successIcon);
                index++;
            }

            System.out.println("\nВведіть номер завдання (1-" + tasks.size() + ") щоб переглянути деталі.");
            System.out.println("6 - Вперед, 7 - Назад, 9 - Повернутися.");
            System.out.print("Ваш вибір: ");

            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 9) return;
            else if (choice == 6 && page < totalPages) page++;
            else if (choice == 7 && page > 1) page--;
            else if (choice >= 1 && choice <= tasks.size()) {
                Task selectedTask = tasks.get(choice - 1);
                taskDetailsMenu(user, selectedTask); // <— новий метод
            } else {
                System.out.println("❌ Невірний вибір.");
            }
        }
    }

    private static void taskDetailsMenu(User user, Task task) {
        // Виводимо деталі
        System.out.println("\n=== Деталі завдання ===");
        System.out.println("ID: " + task.getId());
        System.out.println("Тема: " + task.getTitle());
        System.out.println("Опис: " + task.getDescription());
        String executors = PerformsDAO.getUsersForTaskWithStatus(task.getId());
        System.out.println("Хто виконує: " + (executors.isEmpty() ? "-" : executors));
        System.out.println("Виконано: " + (task.getSuccess() == 1 ? "✅ Так" : "❌ Ні"));

        // Питаємо підтвердження
        System.out.println("\n1. Вибрати це завдання");
        System.out.println("2. Назад");
        System.out.print("Ваш вибір: ");

        int choice = sc.nextInt();
        sc.nextLine();

        if (choice == 1) {
            if (PerformsDAO.addPerform(user.getId(), task.getId())) {
                System.out.println("✅ Ви вибрали завдання: " + task.getTitle());
            } else {
                System.out.println("❌ Не вдалося вибрати завдання.");
            }
        }

    }
    private static void myTaskDetailsMenu(User user, Task task) {
        System.out.println("\n=== Деталі завдання ===");
        System.out.println("ID: " + task.getId());
        System.out.println("Тема: " + task.getTitle());
        System.out.println("Опис: " + task.getDescription());
        String executors = PerformsDAO.getUsersForTaskWithStatus(task.getId());
        System.out.println("Хто виконує: " + (executors.isEmpty() ? "-" : executors));
        System.out.println("Виконано: " + (task.getSuccess() == 1 ? "✅ Так" : "❌ Ні"));

        // Показати статус цього користувача
        // (отримати поточне значення success_user)
        int myStatus = PerformsDAO.getMySuccessUser(user.getId(), task.getId());
        System.out.println("Ваш статус виконання: " + (myStatus == 1 ? "✅ Завершено" : "❌ Не завершено"));

        System.out.println("\n1. Відмовитися від виконання цього завдання");
        System.out.println("2. Змінити статус виконання (поставити/зняти галочку)");
        System.out.println("3. Назад");
        System.out.print("Ваш вибір: ");

        int choice = sc.nextInt();
        sc.nextLine();

        if (choice == 1) {
            if (PerformsDAO.removePerform(user.getId(), task.getId())) {
                System.out.println("✅ Ви відмовилися від завдання: " + task.getTitle());
            } else {
                System.out.println("❌ Не вдалося відмовитися.");
            }
        } else if (choice == 2) {
            int newStatus = (myStatus == 1 ? 0 : 1);
            if (PerformsDAO.updateSuccessUser(user.getId(), task.getId(), newStatus)) {
                System.out.println("✅ Статус змінено.");
            } else {
                System.out.println("❌ Не вдалося змінити статус.");
            }
        }
    }

    private static void myTasksMenu(User user) {
        int page = 1;
        int pageSize = 5;

        while (true) {
            List<Task> allTasks = PerformsDAO.getTasksForUser(user.getId());
            int total = allTasks.size();
            int totalPages = (int) Math.ceil((double) total / pageSize);
            int fromIndex = (page - 1) * pageSize;
            int toIndex = Math.min(fromIndex + pageSize, total);

            List<Task> tasks = allTasks.subList(fromIndex, toIndex);

            System.out.println("\n=== Мої завдання (Сторінка " + page + "/" + (totalPages == 0 ? 1 : totalPages) + ") ===");
            System.out.printf("%-3s | %-20s | %-20s | %-10s\n", "№", "Тема", "Хто виконує", "Виконано");

            int index = 1;
            for (Task t : tasks) {
                String executors = PerformsDAO.getUsersForTaskWithStatus(t.getId());
                String successIcon = t.getSuccess() == 1 ? "✅" : "❌";
                System.out.printf("%-3d | %-20s | %-20s | %-10s\n",
                        index, t.getTitle(), executors.isEmpty() ? "-" : executors, successIcon);
                index++;
            }

            System.out.println("\nВведіть номер завдання (1-" + tasks.size() + ") щоб переглянути деталі.");
            System.out.println("6 - Вперед, 7 - Назад, 9 - Повернутися.");
            System.out.print("Ваш вибір: ");

            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 9) return;
            else if (choice == 6 && page < totalPages) page++;
            else if (choice == 7 && page > 1) page--;
            else if (choice >= 1 && choice <= tasks.size()) {
                Task selectedTask = tasks.get(choice - 1);
                myTaskDetailsMenu(user, selectedTask); // новий метод
            } else {
                System.out.println("❌ Невірний вибір.");
            }
        }
    }
    private static void adminMenu(User user) {
        while (true) {
            System.out.println("\n=== Адмін панель ===");
            System.out.println("1. Керування адмінами");
            System.out.println("2. Створити нове завдання");
            System.out.println("3. Змінити завдання");
            System.out.println("4. Видалити завдання");
            System.out.println("5. Вихід");
            System.out.print("Ваш вибір: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> manageAdmins();
                case 2 -> createTask();
                case 3 -> editTask();
                case 4 -> deleteTask();
                case 5 -> {
                    System.out.println("🔒 Ви вийшли з адмін-панелі.");
                    return;
                }
                default -> System.out.println("❌ Невірний вибір.");
            }
        }
    }

    private static void manageAdmins() {
        System.out.println("1. Додати адміна");
        System.out.println("2. Видалити адміна");
        System.out.print("Ваш вибір: ");
        int ch = sc.nextInt();
        sc.nextLine();
        System.out.print("Введіть ID користувача: ");
        int uid = sc.nextInt();
        sc.nextLine();
        if (ch == 1) {
            if (AdminDAO.addAdmin(uid)) System.out.println("✅ Додано адміна");
            else System.out.println("❌ Помилка");
        } else if (ch == 2) {
            if (AdminDAO.removeAdmin(uid)) System.out.println("✅ Видалено адміна");
            else System.out.println("❌ Помилка");
        }
    }

    private static void createTask() {
        System.out.print("Тема: ");
        String title = sc.nextLine();
        System.out.print("Опис: ");
        String desc = sc.nextLine();
        System.out.print("Виконано (0/1): ");
        int success = sc.nextInt();
        sc.nextLine();
        if (TaskDAO.addTask(new Task(title, desc, success))) {
            System.out.println("✅ Завдання створено");
        } else System.out.println("❌ Помилка");
    }

    private static void editTask() {
        List<Task> tasks = TaskDAO.getAllTasks();
        for (Task t : tasks) {
            System.out.println(t.getId() + ": " + t.getTitle());
        }
        System.out.print("Введіть ID завдання: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Нова тема: ");
        String title = sc.nextLine();
        System.out.print("Новий опис: ");
        String desc = sc.nextLine();
        System.out.print("Виконано (0/1): ");
        int success = sc.nextInt();
        sc.nextLine();
        if (TaskDAO.updateTask(new Task(id, title, desc, success))) {
            System.out.println("✅ Завдання оновлено");
        } else System.out.println("❌ Помилка");
    }

    private static void deleteTask() {
        List<Task> tasks = TaskDAO.getAllTasks();
        for (Task t : tasks) {
            System.out.println(t.getId() + ": " + t.getTitle());
        }
        System.out.println("0. Назад");
        System.out.print("Введіть ID завдання для видалення: ");
        int id = sc.nextInt();
        sc.nextLine();
        if (TaskDAO.deleteTask(id)) {
            System.out.println("✅ Завдання видалено");
        } else System.out.println("❌ Помилка");
    }


}
