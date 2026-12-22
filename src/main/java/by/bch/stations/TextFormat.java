package by.bch.stations;

import java.util.List;

/** Формат text: «Речица - 8 путей». */
public class TextFormat implements ReportFormat {
    @Override
    public String format(List<Station> stations) {
        StringBuilder result = new StringBuilder();
        for (Station station : stations) {
            result.append(station.getName()).append(" - ").append(station.getTracks()).append(" путей\n");
        }
        return result.toString();
    }
}