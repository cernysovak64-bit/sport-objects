import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;

/**
 * Работа с файлом БД SQLite: создание таблиц и сохранение объектов.
 */
public class Database implements AutoCloseable {

    private final Connection connection;

    public Database(String path) throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + path);
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
    }

    public Connection getConnection() {
        return connection;
    }

    /** Пересоздаёт таблицы, чтобы повторный запуск не дублировал данные. */
    public void createSchema() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("DROP TABLE IF EXISTS sport_object");
            st.execute("DROP TABLE IF EXISTS region");
            st.execute("""
                    CREATE TABLE region (
                        id   INTEGER PRIMARY KEY,
                        name TEXT NOT NULL UNIQUE
                    )""");
            st.execute("""
                    CREATE TABLE sport_object (
                        id            INTEGER PRIMARY KEY,
                        name          TEXT NOT NULL,
                        region_id     INTEGER REFERENCES region(id),
                        address       TEXT NOT NULL,
                        registry_date TEXT
                    )""");
            st.execute("CREATE INDEX idx_sport_object_region ON sport_object(region_id)");
        }
    }

    /** Сохраняет все регионы и объекты одной транзакцией. */
    public void saveAll(List<Region> regions, List<SportObject> objects) throws SQLException {
        connection.setAutoCommit(false);
        try {
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO region (id, name) VALUES (?, ?)")) {
                for (Region r : regions) {
                    ps.setInt(1, r.getId());
                    ps.setString(2, r.getName());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO sport_object (id, name, region_id, address, registry_date) "
                            + "VALUES (?, ?, ?, ?, ?)")) {
                for (SportObject o : objects) {
                    ps.setInt(1, o.getId());
                    ps.setString(2, o.getName());
                    if (o.getRegion() == null) {
                        ps.setNull(3, Types.INTEGER);
                    } else {
                        ps.setInt(3, o.getRegion().getId());
                    }
                    ps.setString(4, o.getAddress());
                    if (o.getRegistryDate() == null) {
                        ps.setNull(5, Types.VARCHAR);
                    } else {
                        ps.setString(5, o.getRegistryDate().toString()); // ГГГГ-ММ-ДД
                    }
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            connection.commit();
        } catch (SQLException | RuntimeException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
