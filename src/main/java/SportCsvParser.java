import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SportCsvParser {

    private static final Charset CSV_CHARSET = Charset.forName("windows-1251");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private static final Pattern LINE = Pattern.compile(
            "^(\\d+),(\"(.*)\"|),(\"([^\"]*)\"|),(\"(.*)\"|),(\"(\\d{2}\\.\\d{2}\\.\\d{4})\"|)$");

    public record ParseResult(List<Region> regions, List<SportObject> objects, int skippedRows) {
    }

    public static ParseResult parse(Path file) throws IOException {
        String text = new String(Files.readAllBytes(file), CSV_CHARSET);
        String[] lines = text.split("\\R");

        Map<String, Region> regions = new LinkedHashMap<>();
        List<SportObject> objects = new ArrayList<>();
        int skipped = 0;

        for (int i = 1; i < lines.length; i++) { // строка 0 — заголовок
            String line = lines[i];
            if (line.isBlank()) {
                continue;
            }
            Matcher m = LINE.matcher(line);
            if (!m.matches()) {
                skipped++;
                continue;
            }

            String name = clean(m.group(3));
            if (name.isEmpty()) {
                skipped++;
                continue;
            }

            Region region = null;
            String regionName = normalizeRegion(m.group(5));
            if (regionName != null) {
                region = regions.computeIfAbsent(regionName, n -> new Region(regions.size() + 1, n));
            }

            LocalDate date = m.group(9) == null || m.group(9).isEmpty()
                    ? null
                    : LocalDate.parse(m.group(9), DATE_FORMAT);

            objects.add(new SportObject(
                    Integer.parseInt(m.group(1)), name, region, clean(m.group(7)), date));
        }
        return new ParseResult(new ArrayList<>(regions.values()), objects, skipped);
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim().replaceAll("\\s+", " ");
    }

    static String normalizeRegion(String raw) {
        String s = clean(raw);
        if (s.isEmpty()) {
            return null;
        }
        switch (s) {
            case "г. Москва":
                return "Москва";
            case "Чукотский автономноый округ":
                return "Чукотский автономный округ";
            default:
                return s;
        }
    }
}
