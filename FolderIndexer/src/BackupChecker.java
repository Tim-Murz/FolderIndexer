import java.io.File;
import java.util.*;

/**
 * Класс для проверки резервных копий
 */
public class BackupChecker {
    private DatabaseManager db;

    public BackupChecker(DatabaseManager db) {
        this.db = db;
    }

    /**
     * Проверка резервных копий
     */
    public void checkBackups(String originalPath, String backupPath) {
        File originalDir = new File(originalPath);
        File backupDir = new File(backupPath);

        if (!originalDir.exists() || !originalDir.isDirectory()) {
            System.out.println("Ошибка: Оригинальная папка не существует или не является папкой");
            return;
        }

        if (!backupDir.exists() || !backupDir.isDirectory()) {
            System.out.println("Ошибка: Папка с резервными копиями не существует или не является папкой");
            return;
        }

        System.out.println("Сравнение папок:");
        System.out.println("Оригинал: " + originalPath);
        System.out.println("Резервная копия: " + backupPath);
        System.out.println("====================================");

        // Получаем все файлы из базы данных для обеих папок
        List<DatabaseManager.FileInfo> originalFiles = getFilesInDirectory(originalPath);
        List<DatabaseManager.FileInfo> backupFiles = getFilesInDirectory(backupPath);

        // Создаем карты для быстрого поиска по относительному пути
        Map<String, DatabaseManager.FileInfo> originalMap = new HashMap<>();
        Map<String, DatabaseManager.FileInfo> backupMap = new HashMap<>();

        for (DatabaseManager.FileInfo file : originalFiles) {
            String relativePath = getRelativePath(file.path, originalPath);
            originalMap.put(relativePath, file);
        }

        for (DatabaseManager.FileInfo file : backupFiles) {
            String relativePath = getRelativePath(file.path, backupPath);
            backupMap.put(relativePath, file);
        }

        // Проверка файлов в оригинале
        System.out.println("Файлы, отсутствующие в резервной копии:");
        int missingCount = 0;
        for (Map.Entry<String, DatabaseManager.FileInfo> entry : originalMap.entrySet()) {
            String relativePath = entry.getKey();
            DatabaseManager.FileInfo originalFile = entry.getValue();

            if (!backupMap.containsKey(relativePath)) {
                System.out.println("  - " + relativePath + " (размер: " + originalFile.size + " байт)");
                missingCount++;
            }
        }

        if (missingCount == 0) {
            System.out.println("  Все файлы присутствуют в резервной копии.");
        } else {
            System.out.println("  Всего отсутствующих файлов: " + missingCount);
        }

        System.out.println();

        // Проверка файлов в резервной копии, отсутствующих в оригинале
        System.out.println("Лишние файлы в резервной копии:");
        int extraCount = 0;
        for (Map.Entry<String, DatabaseManager.FileInfo> entry : backupMap.entrySet()) {
            String relativePath = entry.getKey();
            DatabaseManager.FileInfo backupFile = entry.getValue();

            if (!originalMap.containsKey(relativePath)) {
                System.out.println("  - " + relativePath + " (размер: " + backupFile.size + " байт)");
                extraCount++;
            }
        }

        if (extraCount == 0) {
            System.out.println("  Лишних файлов не обнаружено.");
        } else {
            System.out.println("  Всего лишних файлов: " + extraCount);
        }

        System.out.println();

        // Проверка измененных файлов
        System.out.println("Измененные файлы (различаются по размеру или хешу):");
        int modifiedCount = 0;
        for (Map.Entry<String, DatabaseManager.FileInfo> entry : originalMap.entrySet()) {
            String relativePath = entry.getKey();
            DatabaseManager.FileInfo originalFile = entry.getValue();
            DatabaseManager.FileInfo backupFile = backupMap.get(relativePath);

            if (backupFile != null) {
                // Проверяем размер и хеш
                if (originalFile.size != backupFile.size ||
                        (originalFile.hash != null && backupFile.hash != null &&
                                !originalFile.hash.equals(backupFile.hash))) {
                    System.out.println("  - " + relativePath);
                    System.out.println("    Оригинал: размер=" + originalFile.size +
                            ", хеш=" + (originalFile.hash != null ? originalFile.hash.substring(0, Math.min(16, originalFile.hash.length())) + "..." : "null"));
                    System.out.println("    Резервная: размер=" + backupFile.size +
                            ", хеш=" + (backupFile.hash != null ? backupFile.hash.substring(0, Math.min(16, backupFile.hash.length())) + "..." : "null"));
                    modifiedCount++;
                }
            }
        }

        if (modifiedCount == 0) {
            System.out.println("  Измененных файлов не обнаружено.");
        } else {
            System.out.println("  Всего измененных файлов: " + modifiedCount);
        }

        System.out.println();
        System.out.println("Проверка завершена.");
    }

    /**
     * Получение списка файлов в директории из базы данных
     */
    private List<DatabaseManager.FileInfo> getFilesInDirectory(String path) {
        List<DatabaseManager.FileInfo> result = new ArrayList<>();
        List<DatabaseManager.FileInfo> allFiles = db.getAllFiles();

        for (DatabaseManager.FileInfo file : allFiles) {
            if (file.path.startsWith(path)) {
                result.add(file);
            }
        }

        return result;
    }

    /**
     * Получение относительного пути
     */
    private String getRelativePath(String fullPath, String basePath) {
        if (fullPath.equals(basePath)) {
            return "";
        }

        // Убеждаемся, что basePath заканчивается разделителем
        if (!basePath.endsWith(File.separator)) {
            basePath = basePath + File.separator;
        }

        if (fullPath.startsWith(basePath)) {
            return fullPath.substring(basePath.length());
        }

        return fullPath;
    }
}