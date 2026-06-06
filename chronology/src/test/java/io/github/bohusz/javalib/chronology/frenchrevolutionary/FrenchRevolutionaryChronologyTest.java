package io.github.bohusz.javalib.chronology.frenchrevolutionary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.chrono.Chronology;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;

class FrenchRevolutionaryChronologyTest {
    @Test
    void createsEpochDateFromIsoEpoch() {
        FrenchRevolutionaryDate date = FrenchRevolutionaryChronology.INSTANCE.date(LocalDate.of(1792, 9, 22));

        assertEquals(1, date.getYear());
        assertEquals(1, date.getMonth());
        assertEquals(1, date.getDay());
    }

    @Test
    void convertsComplementaryDaysIncludingLeapYear() {
        assertEquals(
                FrenchRevolutionaryDate.of(1, 13, 5),
                FrenchRevolutionaryChronology.INSTANCE.date(LocalDate.of(1793, 9, 21)));
        assertEquals(
                FrenchRevolutionaryDate.of(3, 13, 6),
                FrenchRevolutionaryChronology.INSTANCE.date(LocalDate.of(1795, 9, 22)));
    }

    @Test
    void supportsArithmeticAcrossYearBoundaries() {
        FrenchRevolutionaryDate epoch = FrenchRevolutionaryDate.of(1, 1, 1);

        assertEquals(FrenchRevolutionaryDate.of(1, 1, 2), epoch.plus(1, ChronoUnit.DAYS));
        assertEquals(FrenchRevolutionaryDate.of(1, 2, 1), epoch.plus(1, ChronoUnit.MONTHS));
        assertEquals(FrenchRevolutionaryDate.of(2, 1, 1), epoch.plus(1, ChronoUnit.YEARS));
        assertEquals(365L, epoch.until(FrenchRevolutionaryDate.of(2, 1, 1), ChronoUnit.DAYS));
    }

    @Test
    void registersWithChronologyServiceLoader() {
        Chronology chronology = Chronology.of("FrenchRevolutionary");

        assertEquals("FrenchRevolutionary", chronology.getId());
        assertInstanceOf(FrenchRevolutionaryChronology.class, chronology);
    }

    @Test
    void rejectsDatesBeforeCalendarEpoch() {
        assertThrows(
                java.time.DateTimeException.class,
                () -> FrenchRevolutionaryChronology.INSTANCE.date(LocalDate.of(1792, 9, 21)));
    }
}
