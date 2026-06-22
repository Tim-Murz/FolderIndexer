import java.io.File;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * Класс для сканирования файловой системы
 */
public class FileScanner {
    private DatabaseManager db;
    private int fileCount = 0;
    private int folderCount = 0;

    public FileScanner(DatabaseManager db) {
        this.db = db;
    }

    /**
     * Сканирование директории рекурсивно
     */
    public void scanDirectory(String path) {
        File rootDir = new File(path);

        if (!rootDir.exists()) {
            System.out.println("Ошибка: Папка не существует - " + path);
            return;
        }

        if (!rootDir.isDirectory()) {
            System.out.println("Ошибка: Указанный путь не является папкой - " + path);
            return;
        }

        System.out.println("Сканирование начато...");
        scanRecursive(rootDir);
        System.out.println("Просканировано файлов: " + fileCount + ", папок: " + folderCount);
    }

    /**
     * Рекурсивное сканирование
     */
    private void scanRecursive(File dir) {
        try {
            // Добавляем информацию о папке
            db.insertOrUpdateFile(
                    dir.getAbsolutePath(),
                    dir.getName(),
                    0,
                    dir.lastModified(),
                    null,
                    true
            );
            folderCount++;

            File[] files = dir.listFiles();

            if (files == null) {
                return;
            }

            for (File file : files) {
                if (file.isDirectory()) {
                    // Рекурсивно сканируем подпапки
                    scanRecursive(file);
                } else {
                    // Обрабатываем файл
                    processFile(file);
                }
            }
        } catch (SecurityException e) {
            System.out.println("Нет доступа к папке: " + dir.getAbsolutePath());
        }
    }

    /**
     * Обработка одного файла
     */
    private void processFile(File file) {
        try {
            String hash = calculateHash(file);

            db.insertOrUpdateFile(
                    file.getAbsolutePath(),
                    file.getName(),
                    file.length(),
                    file.lastModified(),
                    hash,
                    false
            );

            fileCount++;

            // Выводим прогресс каждые 100 файлов
            if (fileCount % 100 == 0) {
                System.out.println("Обработано файлов: " + fileCount);
            }

        } catch (Exception e) {
            System.out.println("Ошибка при обработке файла: " + file.getAbsolutePath());
            System.out.println("Причина: " + e.getMessage());
        }
    }

    /**
     * Вычисление SHA-256 хеша файла
     */
    private String calculateHash(File file) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }

            fis.close();

            byte[] hashBytes = digest.digest();
            StringBuilder hexString = new StringBuilder();

            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            System.out.println("Ошибка: Алгоритм SHA-256 не найден");
            return null;
        } catch (IOException e) {
            System.out.println("Ошибка при чтении файла для хеша: " + file.getName());
            return null;
        }
    }
}