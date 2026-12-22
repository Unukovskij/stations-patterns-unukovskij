package by.bch.stations;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class MarkdownFormatTest {
    @Test
    void markdownFormat() {
        List<Station> stations = List.of(
                new Station("Речица", StationType.FREIGHT, 8),
                new Station("Гомель-Пассажирский", StationType.PASSENGER, 4));
        assertEquals("- Речица (8 путей)\n- Гомель-Пассажирский (4 путей)\n",
                new ReportPrinter().print(stations, "markdown"));
    }
}