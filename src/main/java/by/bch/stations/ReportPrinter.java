package by.bch.stations;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Формирует отчёт о станциях в разных форматах (шаблон Strategy). */
public class ReportPrinter {
    private final Map<String, ReportFormat> formats = new HashMap<>();

    public ReportPrinter() {
        formats.put("text", new TextFormat());
        formats.put("csv", new CsvFormat());
        formats.put("html", new HtmlFormat());
        formats.put("markdown", new MarkdownFormat());
    }

    public String print(List<Station> stations, String format) {
        ReportFormat formatter = formats.get(format);
        if (formatter == null) {
            throw new IllegalArgumentException("Неизвестный формат: " + format);
        }
        return formatter.format(stations);
    }
}