import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class prac15 {
    static final int MAX = 50;

    static LocalDateTime[] dates = new LocalDateTime[MAX];
    static String[] texts = new String[MAX];
    static int count = 0;

    static Scanner scanner = new Scanner(System.in);
    static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {
        startMenu();

        while (true) {
            menu();
            int choice = getChoice();

            if (choice == 1) {
                addEntry();
            } else if (choice == 2) {
                deleteEntry();
            } else if (choice == 3) {
                showAll();
            } else if (choice == 4) {
                changeFormat();
            } else if (choice == 5) {
                exitApp();
                break;
            }
        }
    }

    static void startMenu() {
        System.out.println("1 - Відкрити існуючий щоденник");
        System.out.println("2 - Створити новий");

        int choice = getChoice();

        if (choice == 1) {
            System.out.println("Введіть шлях до файлу:");
            String path = scanner.nextLine();
            loadFromFile(path);
        }
    }

    static void menu() {
        System.out.println("Оберіть дію:");
        System.out.println("1 - Додати запис");
        System.out.println("2 - Видалити запис");
        System.out.println("3 - Переглянути всі записи");
        System.out.println("4 - Змінити формат дати");
        System.out.println("5 - Вийти");
    }

    static int getChoice() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (Exception e) {
            return -1;
        }
    }

    static LocalDateTime readDate() {
        try {
            System.out.println("Введіть дату і час (yyyy-MM-dd HH:mm):");
            String input = scanner.nextLine();
            return LocalDateTime.parse(input, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } catch (Exception e) {
            System.out.println("Некоректний формат");
            return null;
        }
    }

    static void addEntry() {
        if (count >= MAX) {
            System.out.println("Щоденник заповнений");
            return;
        }

        LocalDateTime date = readDate();
        if (date == null) return;

        System.out.println("Введіть текст. Для завершення введіть: END");

        String text = "";
        while (true) {
            String line = scanner.nextLine();
            if (line.equals("END")) break;
            text += line + "\n";
        }

        dates[count] = date;
        texts[count] = text;
        count++;
    }

    static void deleteEntry() {
        LocalDateTime date = readDate();
        if (date == null) return;

        for (int i = 0; i < count; i++) {
            if (dates[i].equals(date)) {
                for (int j = i; j < count - 1; j++) {
                    dates[j] = dates[j + 1];
                    texts[j] = texts[j + 1];
                }
                count--;
                System.out.println("Запис видалено");
                return;
            }
        }

        System.out.println("Не знайдено");
    }

    static void showAll() {
        if (count == 0) {
            System.out.println("Порожньо");
            return;
        }

        for (int i = 0; i < count; i++) {
            System.out.println("Дата: " + dates[i].format(formatter));
            System.out.println(texts[i]);
        }
    }

    static void changeFormat() {
        System.out.println("Введіть формат дати (наприклад: dd.MM.yyyy HH:mm):");
        String format = scanner.nextLine();
        try {
            formatter = DateTimeFormatter.ofPattern(format);
            System.out.println("Формат змінено. Приклад: " + LocalDateTime.now().format(formatter));
        } catch (Exception e) {
            System.out.println("Невірний формат, залишається попередній");
        }
    }

    static void exitApp() {
        System.out.println("Зберегти щоденник? (1 - так, 0 - ні)");
        int choice = getChoice();

        if (choice == 1) {
            System.out.println("Введіть шлях до файлу:");
            String path = scanner.nextLine();
            saveToFile(path);
        }
    }

    static void saveToFile(String path) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (int i = 0; i < count; i++) {
                writer.write(dates[i].toString());
                writer.newLine();
                writer.write(texts[i].trim());
                writer.newLine();
                writer.write("---");
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Помилка збереження");
        }
    }

    static void loadFromFile(String path) {
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null && count < MAX) {
                LocalDateTime date = LocalDateTime.parse(line);

                String text = "";
                while ((line = reader.readLine()) != null && !line.equals("---")) {
                    text += line + "\n";
                }

                dates[count] = date;
                texts[count] = text;
                count++;
            }
        } catch (Exception e) {
            System.out.println("Помилка завантаження");
        }
    }
}