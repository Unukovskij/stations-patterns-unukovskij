package by.bch.stations;

import java.util.List;

/** Формат html: маркированный список <ul><li>…</li></ul>. */
public class HtmlFormat implements ReportFormat {
    @Override
    public String format(List<Station> stations) {
        StringBuilder result = new StringBuilder("<ul>\n");
        for (Station station : stations) {
            result.append("<li>").append(station.getName()).append(" (")
                    .append(station.getTracks()).append(")</li>\n");
        }
        result.append("</ul>\n");
        return result.toString();
    }
}