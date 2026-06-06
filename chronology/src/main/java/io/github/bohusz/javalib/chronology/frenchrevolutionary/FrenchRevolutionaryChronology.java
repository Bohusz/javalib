package io.github.bohusz.javalib.chronology.frenchrevolutionary;

import java.io.Serializable;
import java.time.DateTimeException;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.time.chrono.AbstractChronology;
import java.time.chrono.ChronoLocalDate;
import java.time.chrono.Era;
import java.util.List;

public final class FrenchRevolutionaryChronology extends AbstractChronology implements Serializable {
    public static final FrenchRevolutionaryChronology INSTANCE = new FrenchRevolutionaryChronology();

    private static final long serialVersionUID = 1L;

    public FrenchRevolutionaryChronology() {
    }

    @Override
    public String getId() {
        return "FrenchRevolutionary";
    }

    @Override
    public String getCalendarType() {
        return "french-revolutionary";
    }

    @Override
    public FrenchRevolutionaryDate date(int prolepticYear, int month, int dayOfMonth) {
        return FrenchRevolutionaryDate.of(prolepticYear, month, dayOfMonth);
    }

    @Override
    public FrenchRevolutionaryDate dateYearDay(int prolepticYear, int dayOfYear) {
        return FrenchRevolutionaryDate.ofYearDay(prolepticYear, dayOfYear);
    }

    @Override
    public FrenchRevolutionaryDate dateEpochDay(long epochDay) {
        return FrenchRevolutionaryDate.ofEpochDay(epochDay);
    }

    @Override
    public FrenchRevolutionaryDate date(TemporalAccessor temporal) {
        if (temporal instanceof FrenchRevolutionaryDate) {
            return (FrenchRevolutionaryDate) temporal;
        }
        return dateEpochDay(ChronoField.EPOCH_DAY.getFrom(temporal));
    }

    @Override
    public boolean isLeapYear(long prolepticYear) {
        if (prolepticYear < 1) {
            return false;
        }
        return Math.floorMod(prolepticYear, 4) == 3;
    }

    @Override
    public int prolepticYear(Era era, int yearOfEra) {
        if (!(era instanceof FrenchRevolutionaryEra)) {
            throw new ClassCastException("Unsupported era type: " + era);
        }
        if (yearOfEra < 1) {
            throw new DateTimeException("Invalid year of era: " + yearOfEra);
        }
        return yearOfEra;
    }

    @Override
    public FrenchRevolutionaryEra eraOf(int eraValue) {
        return FrenchRevolutionaryEra.of(eraValue);
    }

    @Override
    public List<Era> eras() {
        return List.of(FrenchRevolutionaryEra.REPUBLIC);
    }

    @Override
    public ValueRange range(ChronoField field) {
        switch (field) {
            case DAY_OF_MONTH:
                return ValueRange.of(1, 5, 30);
            case DAY_OF_YEAR:
                return ValueRange.of(1, 365, 366);
            case MONTH_OF_YEAR:
                return ValueRange.of(1, 13);
            case YEAR:
            case YEAR_OF_ERA:
                return ValueRange.of(1, Integer.MAX_VALUE);
            case ERA:
                return ValueRange.of(FrenchRevolutionaryEra.REPUBLIC.getValue(), FrenchRevolutionaryEra.REPUBLIC.getValue());
            case PROLEPTIC_MONTH:
                return ValueRange.of(0, Long.MAX_VALUE);
            default:
                throw new UnsupportedTemporalTypeException("Unsupported field: " + field);
        }
    }

    @Override
    public ChronoLocalDate resolveDate(java.util.Map<java.time.temporal.TemporalField, Long> fieldValues,
                                       java.time.format.ResolverStyle resolverStyle) {
        return super.resolveDate(fieldValues, resolverStyle);
    }
}
