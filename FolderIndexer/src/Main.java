import java.util.Scanner;

/**
 * Главный класс консольного индексатора папок
 */
public class Main {
    public static void main(String[] args) {
        // Устанавливаем кодировку для корректного отображения русского языка
        System.setProperty("file.encoding", "UTF-8");

        Scanner scanner = new Scanner(System.in, "UTF-8");

        System.out.println("=== Консольный индексатор папок ===");
        System.out.println("Версия 1.0");
        System.out.println();

        // Инициализация базы данных
        DatabaseManager db = new DatabaseManager();
        db.connect();
        db.createTable();

        // Основное меню
        boolean running = true;
        while (running) {
            System.out.println("\nВыберите действие:");
            System.out.println("1. Сканировать папку");
            System.out.println("2. Найти дубликаты");
            System.out.println("3. Проверить резервные копии");
            System.out.println("4. Показать статистику");
            System.out.println("5. Выход");
            System.out.print("Ваш выбор: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.print("Введите путь к папке для сканирования: ");
                    String path = scanner.nextLine();
                    scanFolder(db, path);
                    break;
                case "2":
                    findDuplicates(db);
                    break;
                case "3":
                    checkBackups(db, scanner);
                    break;
                case "4":
                    showStatistics(db);
                    break;
                case "5":
                    running = false;
                    System.out.println("Программа завершена.");
                    break;
                default:
                    System.out.println("Неверный выбор. Попробуйте снова.");
            }
        }

        db.disconnect();
        scanner.close();
    }

    /**
     * Сканирование папки
     */
    private static void scanFolder(DatabaseManager db, String path) {
        System.out.println("Начинаем сканирование папки: " + path);

        FileScanner scanner = new FileScanner(db);
        scanner.scanDirectory(path);

        System.out.println("Сканирование завершено.");
    }

    /**
     * Поиск дубликатов
     */
    private static void findDuplicates(DatabaseManager db) {
        System.out.println("Поиск дубликатов файлов...");

        DuplicateFinder finder = new DuplicateFinder(db);
        finder.findDuplicates();

        System.out.println("Поиск дубликатов завершен.");
    }

    /**
     * Проверка резервных копий
     */
    private static void checkBackups(DatabaseManager db, Scanner scanner) {
        System.out.println("Проверка резервных копий...");
        System.out.print("Введите путь к оригинальной папке: ");
        String originalPath = scanner.nextLine();
        System.out.print("Введите путь к папке с резервными копиями: ");
        String backupPath = scanner.nextLine();

        BackupChecker checker = new BackupChecker(db);
        checker.checkBackups(originalPath, backupPath);

        System.out.println("Проверка резервных копий завершена.");
    }

    /**
     * Показать статистику
     */
    private static void showStatistics(DatabaseManager db) {
        System.out.println("Статистика индекса:");
        System.out.println("Всего файлов: " + db.getTotalFiles());
        System.out.println("Всего папок: " + db.getTotalFolders());
        System.out.println("Общий размер: " + db.getTotalSize() + " байт");
        System.out.println("Уникальных файлов: " + db.getUniqueFiles());
    }
}