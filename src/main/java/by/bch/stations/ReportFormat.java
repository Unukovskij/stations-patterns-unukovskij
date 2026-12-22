package by.bch.stations;

import java.util.List;

/** Стратегия форматирования отчёта о станциях. */
public interface ReportFormat {
    String format(List<Station> stations);
}