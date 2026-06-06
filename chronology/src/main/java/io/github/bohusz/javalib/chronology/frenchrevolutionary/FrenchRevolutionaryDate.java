package io.github.bohusz.javalib.chronology.frenchrevolutionary;

import java.io.Serializable;
import java.time.DateTimeException;
import java.time.chrono.ChronoLocalDate;
import java.time.chrono.ChronoPeriod;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.util.Objects;

public final class FrenchRevolutionaryDate implements ChronoLocalDate, Serializable {
    private static final long serialVersionUID = 1L;
    private static final long FRENCH_REVOLUTIONARY_EPOCH_DAY = -64748L;
    private static final int DAYS_PER_COMMON_YEAR = 365;
    private static final int DAYS_PER_LEAP_YEAR = 366;
    private static final int MONTHS_PER_YEAR = 13;
    private static final int DAYS_PER_STANDARD_MONTH = 30;
    private static final long DAYS_PER_LEAP_CYCLE = 1461L;

    private final int year;
    private final int month;
    private final int day;

    private FrenchRevolutionaryDate(int year, int month, int day) {
        this.year = year;
        this.month = month;
        this.day = day;
    }

    public static FrenchRevolutionaryDate of(int year, int month, int day) {
        validateYear(year);
        validateMonth(month);
        int maxDay = lengthOfMonth(year, month);
        if (day < 1 || day > maxDay) {
            throw new DateTimeException("Invalid day " + day + " for month " + month + " in year " + year);
        }
        return new FrenchRevolutionaryDate(year, month, day);
    }

    public static FrenchRevolutionaryDate ofYearDay(int year, int dayOfYear) {
        validateYear(year);
        int maxDayOfYear = lengthOfYear(year);
        if (dayOfYear < 1 || dayOfYear > maxDayOfYear) {
            throw new DateTimeException("Invalid day of year " + dayOfYear + " for year " + year);
        }
        if (dayOfYear <= 360) {
            int resolvedMonth = ((dayOfYear - 1) / DAYS_PER_STANDARD_MONTH) + 1;
            int resolvedDay = ((dayOfYear - 1) % DAYS_PER_STANDARD_MONTH) + 1;
            return new FrenchRevolutionaryDate(year, resolvedMonth, resolvedDay);
        }
        return new FrenchRevolutionaryDate(year, 13, dayOfYear - 360);
    }

    public static FrenchRevolutionaryDate ofEpochDay(long epochDay) {
        long daysSinceEpoch = epochDay - FRENCH_REVOLUTIONARY_EPOCH_DAY;
        if (daysSinceEpoch < 0) {
            throw new DateTimeException("Dates before 1792-09-22 are not supported");
        }

        long cycle = daysSinceEpoch / DAYS_PER_LEAP_CYCLE;
        int resolvedYear = Math.toIntExact(cycle * 4L + 1L);
        int dayOfCycle = (int) (daysSinceEpoch % DAYS_PER_LEAP_CYCLE);
        int[] yearLengths = {DAYS_PER_COMMON_YEAR, DAYS_PER_COMMON_YEAR, DAYS_PER_LEAP_YEAR, DAYS_PER_COMMON_YEAR};
        for (int yearLength : yearLengths) {
            if (dayOfCycle < yearLength) {
                return ofYearDay(resolvedYear, dayOfCycle + 1);
            }
            dayOfCycle -= yearLength;
            resolvedYear++;
        }
        throw new DateTimeException("Unable to resolve epoch day " + epochDay);
    }

    public int getYear() {
        return year;
    }

    public int getMonth() {
        return month;
    }

    public int getDay() {
        return day;
    }

    @Override
    public FrenchRevolutionaryChronology getChronology() {
        return FrenchRevolutionaryChronology.INSTANCE;
    }

    @Override
    public FrenchRevolutionaryEra getEra() {
        return FrenchRevolutionaryEra.REPUBLIC;
    }

    @Override
    public boolean isSupported(TemporalField field) {
        if (!(field instanceof ChronoField)) {
            return field != null && field.isSupportedBy(this);
        }
        switch ((ChronoField) field) {
            case DAY_OF_MONTH:
            case DAY_OF_YEAR:
            case MONTH_OF_YEAR:
            case YEAR:
            case YEAR_OF_ERA:
            case ERA:
            case EPOCH_DAY:
            case PROLEPTIC_MONTH:
                return true;
            default:
                return false;
        }
    }

    @Override
    public ValueRange range(TemporalField field) {
        if (!(field instanceof ChronoField)) {
            return field.rangeRefinedBy(this);
        }
        ChronoField chronoField = (ChronoField) field;
        switch (chronoField) {
            case DAY_OF_MONTH:
                return ValueRange.of(1, lengthOfMonth());
            case DAY_OF_YEAR:
                return ValueRange.of(1, lengthOfYear());
            default:
                return getChronology().range(chronoField);
        }
    }

    @Override
    public int lengthOfMonth() {
        return lengthOfMonth(year, month);
    }

    @Override
    public int lengthOfYear() {
        return lengthOfYear(year);
    }

    @Override
    public long getLong(TemporalField field) {
        if (!(field instanceof ChronoField)) {
            return field.getFrom(this);
        }
        switch ((ChronoField) field) {
            case DAY_OF_MONTH:
                return day;
            case DAY_OF_YEAR:
                return month <= 12 ? (long) (month - 1) * DAYS_PER_STANDARD_MONTH + day : 360L + day;
            case MONTH_OF_YEAR:
                return month;
            case YEAR:
            case YEAR_OF_ERA:
                return year;
            case ERA:
                return getEra().getValue();
            case EPOCH_DAY:
                return toEpochDay();
            case PROLEPTIC_MONTH:
                return getProlepticMonth();
            default:
                throw new UnsupportedTemporalTypeException("Unsupported field: " + field);
        }
    }

    @Override
    public FrenchRevolutionaryDate with(TemporalField field, long newValue) {
        if (!(field instanceof ChronoField)) {
            return (FrenchRevolutionaryDate) field.adjustInto(this, newValue);
        }
        ChronoField chronoField = (ChronoField) field;
        range(chronoField).checkValidValue(newValue, chronoField);
        switch (chronoField) {
            case DAY_OF_MONTH:
                return of(year, month, (int) newValue);
            case DAY_OF_YEAR:
                return ofYearDay(year, (int) newValue);
            case MONTH_OF_YEAR:
                return resolvePreviousValid(year, (int) newValue, day);
            case YEAR:
            case YEAR_OF_ERA:
                return resolvePreviousValid(Math.toIntExact(newValue), month, day);
            case PROLEPTIC_MONTH: {
                long newProlepticMonth = newValue;
                int newYear = Math.toIntExact(newProlepticMonth / MONTHS_PER_YEAR) + 1;
                int newMonth = (int) (newProlepticMonth % MONTHS_PER_YEAR) + 1;
                return resolvePreviousValid(newYear, newMonth, day);
            }
            case EPOCH_DAY:
                return ofEpochDay(newValue);
            case ERA:
                return this;
            default:
                throw new UnsupportedTemporalTypeException("Unsupported field: " + field);
        }
    }

    @Override
    public FrenchRevolutionaryDate plus(long amountToAdd, TemporalUnit unit) {
        if (!(unit instanceof ChronoUnit)) {
            return (FrenchRevolutionaryDate) unit.addTo(this, amountToAdd);
        }
        switch ((ChronoUnit) unit) {
            case DAYS:
                return ofEpochDay(Math.addExact(toEpochDay(), amountToAdd));
            case WEEKS:
                return plus(Math.multiplyExact(amountToAdd, 7L), ChronoUnit.DAYS);
            case MONTHS:
                return plusMonths(amountToAdd);
            case YEARS:
                return plusYears(amountToAdd);
            case DECADES:
                return plusYears(Math.multiplyExact(amountToAdd, 10L));
            case CENTURIES:
                return plusYears(Math.multiplyExact(amountToAdd, 100L));
            case MILLENNIA:
                return plusYears(Math.multiplyExact(amountToAdd, 1000L));
            case ERAS:
                return this;
            default:
                throw new UnsupportedTemporalTypeException("Unsupported unit: " + unit);
        }
    }

    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        FrenchRevolutionaryDate end = getChronology().date(endExclusive);
        if (!(unit instanceof ChronoUnit)) {
            return unit.between(this, end);
        }
        switch ((ChronoUnit) unit) {
            case DAYS:
                return end.toEpochDay() - toEpochDay();
            case WEEKS:
                return (end.toEpochDay() - toEpochDay()) / 7L;
            case MONTHS:
                return monthsUntil(end);
            case YEARS:
                return monthsUntil(end) / MONTHS_PER_YEAR;
            case DECADES:
                return monthsUntil(end) / (MONTHS_PER_YEAR * 10L);
            case CENTURIES:
                return monthsUntil(end) / (MONTHS_PER_YEAR * 100L);
            case MILLENNIA:
                return monthsUntil(end) / (MONTHS_PER_YEAR * 1000L);
            case ERAS:
                return end.getEra().getValue() - getEra().getValue();
            default:
                throw new UnsupportedTemporalTypeException("Unsupported unit: " + unit);
        }
    }

    @Override
    public ChronoPeriod until(ChronoLocalDate endDateExclusive) {
        FrenchRevolutionaryDate end = getChronology().date(endDateExclusive);
        long totalMonths = monthsUntil(end);
        FrenchRevolutionaryDate monthAdjusted = plusMonths(totalMonths);
        long days = end.toEpochDay() - monthAdjusted.toEpochDay();
        int years = Math.toIntExact(totalMonths / MONTHS_PER_YEAR);
        int months = Math.toIntExact(totalMonths % MONTHS_PER_YEAR);
        return getChronology().period(years, months, Math.toIntExact(days));
    }

    @Override
    public long toEpochDay() {
        long yearsBefore = year - 1L;
        long completedCycles = yearsBefore / 4L;
        int yearInCycle = (int) (yearsBefore % 4L);
        long days = completedCycles * DAYS_PER_LEAP_CYCLE;
        int[] yearLengths = {DAYS_PER_COMMON_YEAR, DAYS_PER_COMMON_YEAR, DAYS_PER_LEAP_YEAR, DAYS_PER_COMMON_YEAR};
        for (int index = 0; index < yearInCycle; index++) {
            days += yearLengths[index];
        }
        return FRENCH_REVOLUTIONARY_EPOCH_DAY + days + getDayOfYear() - 1L;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof FrenchRevolutionaryDate)) {
            return false;
        }
        FrenchRevolutionaryDate other = (FrenchRevolutionaryDate) object;
        return year == other.year && month == other.month && day == other.day;
    }

    @Override
    public int hashCode() {
        return Objects.hash(year, month, day);
    }

    @Override
    public String toString() {
        return getChronology().getId() + " " + year + "-" + month + "-" + day;
    }

    private long getProlepticMonth() {
        return (long) (year - 1) * MONTHS_PER_YEAR + (month - 1);
    }

    private int getDayOfYear() {
        return month <= 12 ? (month - 1) * DAYS_PER_STANDARD_MONTH + day : 360 + day;
    }

    private FrenchRevolutionaryDate plusMonths(long monthsToAdd) {
        if (monthsToAdd == 0L) {
            return this;
        }
        long prolepticMonth = Math.addExact(getProlepticMonth(), monthsToAdd);
        int newYear = Math.toIntExact(prolepticMonth / MONTHS_PER_YEAR) + 1;
        int newMonth = (int) (prolepticMonth % MONTHS_PER_YEAR) + 1;
        return resolvePreviousValid(newYear, newMonth, day);
    }

    private FrenchRevolutionaryDate plusYears(long yearsToAdd) {
        if (yearsToAdd == 0L) {
            return this;
        }
        int newYear = Math.toIntExact(Math.addExact(year, yearsToAdd));
        return resolvePreviousValid(newYear, month, day);
    }

    private long monthsUntil(FrenchRevolutionaryDate end) {
        long packedStart = getProlepticMonth() * 32L + day;
        long packedEnd = end.getProlepticMonth() * 32L + end.day;
        return (packedEnd - packedStart) / 32L;
    }

    private static FrenchRevolutionaryDate resolvePreviousValid(int year, int month, int day) {
        validateYear(year);
        validateMonth(month);
        return new FrenchRevolutionaryDate(year, month, Math.min(day, lengthOfMonth(year, month)));
    }

    private static int lengthOfMonth(int year, int month) {
        if (month == 13) {
            return FrenchRevolutionaryChronology.INSTANCE.isLeapYear(year) ? 6 : 5;
        }
        return DAYS_PER_STANDARD_MONTH;
    }

    private static int lengthOfYear(int year) {
        return FrenchRevolutionaryChronology.INSTANCE.isLeapYear(year) ? DAYS_PER_LEAP_YEAR : DAYS_PER_COMMON_YEAR;
    }

    private static void validateYear(int year) {
        if (year < 1) {
            throw new DateTimeException("Invalid year: " + year);
        }
    }

    private static void validateMonth(int month) {
        if (month < 1 || month > MONTHS_PER_YEAR) {
            throw new DateTimeException("Invalid month: " + month);
        }
    }
}
