import java.util.*;

/**
 * Класс для поиска дубликатов файлов
 */
public class DuplicateFinder {
    private DatabaseManager db;

    public DuplicateFinder(DatabaseManager db) {
        this.db = db;
    }

    /**
     * Поиск дубликатов по хешу
     */
    public void findDuplicates() {
        List<DatabaseManager.FileInfo> files = db.getAllFiles();

        // Группировка файлов по хешу
        Map<String, List<DatabaseManager.FileInfo>> hashMap = new HashMap<>();

        for (DatabaseManager.FileInfo file : files) {
            if (file.hash != null && !file.hash.isEmpty()) {
                if (!hashMap.containsKey(file.hash)) {
                    hashMap.put(file.hash, new ArrayList<>());
                }
                hashMap.get(file.hash).add(file);
            }
        }

        // Поиск дубликатов (группы с более чем одним файлом)
        boolean found = false;
        int duplicateCount = 0;
        long duplicateSize = 0;

        System.out.println("Результаты поиска дубликатов:");
        System.out.println("====================================");

        for (Map.Entry<String, List<DatabaseManager.FileInfo>> entry : hashMap.entrySet()) {
            List<DatabaseManager.FileInfo> group = entry.getValue();

            if (group.size() > 1) {
                found = true;
                duplicateCount += group.size() - 1; // Считаем только дубликаты, не оригиналы
                duplicateSize += group.get(0).size * (group.size() - 1);

                System.out.println("Хеш: " + entry.getKey().substring(0, Math.min(16, entry.getKey().length())) + "...");
                System.out.println("Размер: " + group.get(0).size + " байт");
                System.out.println("Количество копий: " + group.size());
                System.out.println("Пути:");

                for (DatabaseManager.FileInfo file : group) {
                    System.out.println("  - " + file.path);
                }
                System.out.println("------------------------------------");
            }
        }

        if (!found) {
            System.out.println("Дубликаты не найдены.");
        } else {
            System.out.println("Всего найдено дубликатов: " + duplicateCount);
            System.out.println("Общий размер дубликатов: " + duplicateSize + " байт");
        }
    }
}