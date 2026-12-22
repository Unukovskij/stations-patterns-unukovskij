package by.bch.stations;

import java.util.List;

/** Формат csv: заголовок name;type;tracks и строки станций. */
public class CsvFormat implements ReportFormat {
    @Override
    public String format(List<Station> stations) {
        StringBuilder result = new StringBuilder("name;type;tracks\n");
        for (Station station : stations) {
            result.append(station.getName()).append(";").append(station.getType()).append(";")
                    .append(station.getTracks()).append("\n");
        }
        return result.toString();
    }
}