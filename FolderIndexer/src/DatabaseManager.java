import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Класс для управления базой данных SQLite
 */
public class DatabaseManager {
    private Connection connection;
    private final String DB_URL = "jdbc:sqlite:file_index.db";

    /**
     * Подключение к базе данных
     */
    public void connect() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            // Включаем поддержку UTF-8 в SQLite
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA encoding = 'UTF-8'");
            }
            System.out.println("Подключение к базе данных установлено.");
        } catch (ClassNotFoundException e) {
            System.out.println("Драйвер SQLite не найден: " + e.getMessage());
            System.out.println("Убедитесь, что sqlite-jdbc.jar добавлен в classpath");
        } catch (SQLException e) {
            System.out.println("Ошибка подключения к базе данных: " + e.getMessage());
        }
    }

    /**
     * Отключение от базы данных
     */
    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Подключение к базе данных закрыто.");
            }
        } catch (SQLException e) {
            System.out.println("Ошибка при закрытии подключения: " + e.getMessage());
        }
    }

    /**
     * Создание таблицы для хранения индекса файлов
     */
    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS files (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "path TEXT NOT NULL, " +
                "name TEXT, " +
                "size INTEGER, " +
                "last_modified INTEGER, " +
                "hash TEXT, " +
                "is_directory INTEGER DEFAULT 0, " +
                "UNIQUE(path))";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
            System.out.println("Таблица создана или уже существует.");
        } catch (SQLException e) {
            System.out.println("Ошибка при создании таблицы: " + e.getMessage());
        }
    }

    /**
     * Добавление или обновление информации о файле
     */
    public void insertOrUpdateFile(String path, String name, long size, long lastModified,
                                   String hash, boolean isDirectory) {
        String sql = "INSERT OR REPLACE INTO files (path, name, size, last_modified, hash, is_directory) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, path);
            pstmt.setString(2, name);
            pstmt.setLong(3, size);
            pstmt.setLong(4, lastModified);
            pstmt.setString(5, hash);
            pstmt.setInt(6, isDirectory ? 1 : 0);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Ошибка при вставке файла: " + e.getMessage());
        }
    }

    /**
     * Получение всех файлов из базы данных
     */
    public List<FileInfo> getAllFiles() {
        List<FileInfo> files = new ArrayList<>();
        String sql = "SELECT * FROM files WHERE is_directory = 0";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                FileInfo file = new FileInfo();
                file.id = rs.getInt("id");
                file.path = rs.getString("path");
                file.name = rs.getString("name");
                file.size = rs.getLong("size");
                file.lastModified = rs.getLong("last_modified");
                file.hash = rs.getString("hash");
                file.isDirectory = rs.getInt("is_directory") == 1;
                files.add(file);
            }
        } catch (SQLException e) {
            System.out.println("Ошибка при получении файлов: " + e.getMessage());
        }

        return files;
    }

    /**
     * Получение файла по пути
     */
    public FileInfo getFileByPath(String path) {
        String sql = "SELECT * FROM files WHERE path = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, path);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                FileInfo file = new FileInfo();
                file.id = rs.getInt("id");
                file.path = rs.getString("path");
                file.name = rs.getString("name");
                file.size = rs.getLong("size");
                file.lastModified = rs.getLong("last_modified");
                file.hash = rs.getString("hash");
                file.isDirectory = rs.getInt("is_directory") == 1;
                rs.close();
                return file;
            }
            rs.close();
        } catch (SQLException e) {
            System.out.println("Ошибка при получении файла: " + e.getMessage());
        }

        return null;
    }

    /**
     * Получение общего количества файлов
     */
    public int getTotalFiles() {
        String sql = "SELECT COUNT(*) as count FROM files WHERE is_directory = 0";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            System.out.println("Ошибка при подсчете файлов: " + e.getMessage());
        }

        return 0;
    }

    /**
     * Получение общего количества папок
     */
    public int getTotalFolders() {
        String sql = "SELECT COUNT(*) as count FROM files WHERE is_directory = 1";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            System.out.println("Ошибка при подсчете папок: " + e.getMessage());
        }

        return 0;
    }

    /**
     * Получение общего размера файлов
     */
    public long getTotalSize() {
        String sql = "SELECT SUM(size) as total FROM files WHERE is_directory = 0";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getLong("total");
            }
        } catch (SQLException e) {
            System.out.println("Ошибка при подсчете размера: " + e.getMessage());
        }

        return 0;
    }

    /**
     * Получение количества уникальных файлов (по хешу)
     */
    public int getUniqueFiles() {
        String sql = "SELECT COUNT(DISTINCT hash) as count FROM files WHERE is_directory = 0 AND hash IS NOT NULL";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            System.out.println("Ошибка при подсчете уникальных файлов: " + e.getMessage());
        }

        return 0;
    }

    /**
     * Класс для хранения информации о файле
     */
    public static class FileInfo {
        public int id;
        public String path;
        public String name;
        public long size;
        public long lastModified;
        public String hash;
        public boolean isDirectory;
    }
}