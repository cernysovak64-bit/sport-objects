import java.io.File;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class Main {

    private static final String DEFAULT_CSV = "data/sport_objects.csv";
    private static final String DB_FILE = "sport.db";
    private static final String CHART_FILE = "charts/sport_objects_by_region.png";

    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));

        String csvPath = args.length > 0 ? args[0] : DEFAULT_CSV;

        System.out.println("=== 1. Чтение CSV ===");
        SportCsvParser.ParseResult parsed = SportCsvParser.parse(Path.of(csvPath));
        System.out.println("Файл: " + csvPath);
        System.out.println("Создано объектов: " + parsed.objects().size());
        System.out.println("Найдено регионов: " + parsed.regions().size());
        System.out.println("Пропущено строк без данных: " + parsed.skippedRows());

        try (Database db = new Database(DB_FILE)) {
            db.createSchema();
            db.saveAll(parsed.regions(), parsed.objects());
            System.out.println("\n=== 2. Данные сохранены в БД " + DB_FILE + " ===");

            Queries queries = new Queries(db.getConnection());

            // 3. Задача 1: количество объектов по регионам + диаграмма
            List<RegionCount> byRegion = queries.countByRegionMerged();
            System.out.println("\n=== Задача 1. Количество объектов спорта по регионам ===");
            System.out.println("(Москва и Московская область объединены)");
            int place = 1;
            for (RegionCount rc : byRegion) {
                System.out.printf("%2d. %-45s %d%n", place++, rc.region(), rc.count());
            }
            var chart = ChartBuilder.createChart(byRegion);
            ChartBuilder.savePng(chart, byRegion.size(), new File(CHART_FILE));
            System.out.println("Диаграмма сохранена: " + CHART_FILE);
            ChartBuilder.show(chart, byRegion.size());

            // 4. Задача 2: среднее количество объектов в регионе
            int[] totals = queries.totals();
            double average = queries.averagePerRegion();
            System.out.println("\n=== Задача 2. Среднее количество объектов спорта в регионе ===");
            System.out.println("Объектов с указанным регионом: " + totals[0]);
            System.out.println("Регионов: " + totals[1]);
            System.out.println(String.format(Locale.forLanguageTag("ru-RU"),
                    "Среднее количество объектов в регионе: %.2f", average));

            // 5. Задача 3: три региона с наибольшим количеством объектов
            System.out.println("\n=== Задача 3. Регионы с наибольшим количеством объектов (топ-3) ===");
            int rank = 1;
            for (RegionCount rc : queries.topRegions()) {
                System.out.println(rank++ + ". " + rc.region() + " — " + rc.count());
            }
        }
    }
}
