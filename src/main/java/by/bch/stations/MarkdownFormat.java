package by.bch.stations;

import java.util.List;

/** Формат markdown: маркированный список «- Речица (8 путей)». */
public class MarkdownFormat implements ReportFormat {
    @Override
    public String format(List<Station> stations) {
        StringBuilder result = new StringBuilder();
        for (Station station : stations) {
            result.append("- ").append(station.getName())
                    .append(" (").append(station.getTracks()).append(" путей)\n");
        }
        return result.toString();
    }
}