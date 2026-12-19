package ee.naidu;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class ReadingExportTest {
    private final LocalDate month = LocalDate.of(2026, 11, 1);

    private Readings.Meter meter(String status) {
        return new Readings.Meter(1, "Tee, Tartu", "12", "COLD_WATER", "m³",
                "CW12", null, new BigDecimal("132.010"), status, "WEB");
    }

    @Test
    void anIncompleteMonthCannotProduceAPartialFile() {
        for (String status : List.of("MISSING", "PENDING", "REVIEW", "VOID")) {
            var rows = List.of(meter("APPROVED"), meter(status));
            var failure = assertThrows(ResponseStatusException.class,
                    () -> Readings.exportApproved(rows, month));
            assertEquals(409, failure.getStatusCode().value());
        }
        assertThrows(ResponseStatusException.class, () -> Readings.exportApproved(List.of(), month));
    }

    @Test
    void csvKeepsUnicodeCommasAndDecimalPlaces() {
        String csv = Readings.exportApproved(List.of(meter("APPROVED")), month);
        assertTrue(csv.startsWith("\uFEFFBuilding,Apartment,Meter,Type,Unit,Period,Reading\r\n"));
        assertTrue(csv.endsWith("\"Tee, Tartu\",\"12\",\"CW12\",\"COLD_WATER\",\"m³\",2026-11-01,132.010\r\n"));
        assertEquals("\"A\"\"B\"", Readings.csv("A\"B"));
        assertEquals("\"'  +1\"", Readings.csv("  +1"));
    }
}
