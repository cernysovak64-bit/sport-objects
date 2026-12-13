import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** SQL-запросы к базе по заданию варианта 3. */
public class Queries {

    /** Задача 1: количество объектов по регионам; Москва и Московская область объединены. */
    public static final String COUNT_BY_REGION = """
            SELECT CASE WHEN r.name IN ('Москва', 'Московская область')
                        THEN 'Москва и Московская область'
                        ELSE r.name END AS region_group,
                   COUNT(*) AS cnt
            FROM sport_object o
            JOIN region r ON r.id = o.region_id
            GROUP BY region_group
            ORDER BY cnt DESC, region_group""";

    /** Задача 2: общее число объектов и число регионов (для расчёта среднего). */
    public static final String TOTALS = """
            SELECT COUNT(*), COUNT(DISTINCT region_id)
            FROM sport_object
            WHERE region_id IS NOT NULL""";

    /** Задача 2: среднее количество объектов спорта в регионе. */
    public static final String AVERAGE_PER_REGION = """
            SELECT AVG(cnt)
            FROM (SELECT COUNT(*) AS cnt
                  FROM sport_object
                  WHERE region_id IS NOT NULL
                  GROUP BY region_id)""";

    /** Задача 3: регионы по убыванию количества объектов (первые 3). */
    public static final String TOP_REGIONS = """
            SELECT r.name, COUNT(*) AS cnt
            FROM sport_object o
            JOIN region r ON r.id = o.region_id
            GROUP BY r.id
            ORDER BY cnt DESC, r.name
            LIMIT 3""";

    private final Connection connection;

    public Queries(Connection connection) {
        this.connection = connection;
    }

    public List<RegionCount> countByRegionMerged() throws SQLException {
        return readRegionCounts(COUNT_BY_REGION);
    }

    public List<RegionCount> topRegions() throws SQLException {
        return readRegionCounts(TOP_REGIONS);
    }

    /** Возвращает {всего объектов с регионом, число регионов}. */
    public int[] totals() throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(TOTALS)) {
            rs.next();
            return new int[]{rs.getInt(1), rs.getInt(2)};
        }
    }

    public double averagePerRegion() throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(AVERAGE_PER_REGION)) {
            rs.next();
            return rs.getDouble(1);
        }
    }

    private List<RegionCount> readRegionCounts(String sql) throws SQLException {
        List<RegionCount> result = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                result.add(new RegionCount(rs.getString(1), rs.getInt(2)));
            }
        }
        return result;
    }
}
