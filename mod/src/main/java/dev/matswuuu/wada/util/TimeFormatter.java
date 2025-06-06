package dev.matswuuu.wada.util;

import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.var;

import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Accessors(fluent = true, chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class TimeFormatter {

    public static final long MILLISECOND = 1;
    public static final long SECOND = 1_000 * MILLISECOND;
    public static final long MINUTE = 60 * SECOND;
    public static final long HOUR = 60 * MINUTE;
    public static final long DAY = 24 * HOUR;
    public static final long WEEK = 7 * DAY;
    public static final long MONTH = 30 * DAY;
    public static final long YEAR = 365 * DAY;

    Collection<TimeField> fields = new HashSet<>();
    long end;

    DecimalFormat format = new DecimalFormat("#.##");

    public static TimeFormatter of(TimeUnit timeUnit, long time) {
        return new TimeFormatter(timeUnit.toMillis(time));
    }

    public static TimeFormatter ofMilliseconds(long milliseconds) {
        return of(TimeUnit.MILLISECONDS, milliseconds);
    }

    public TimeFormatter with(Collection<TimeField> timeFields) {
        fields.addAll(timeFields);
        return this;
    }

    public TimeFormatter with(TimeField... timeFields) {
        return with(Arrays.asList(timeFields));
    }

    public String get(String beforeTime) {
        var args = new ArrayList<>();
        args.add(beforeTime);

        var difference = end;

        if (fields.contains(TimeField.YEAR)) {
            var years = difference / YEAR;
            difference = difference % YEAR;
            if (years > 0) {
                args.add(I18n.of(WadaTranslate.UTIL_TIME_YEAR, years));
            }
        }
        if (fields.contains(TimeField.MONTH)) {
            var months = difference / MONTH;
            difference = difference % MONTH;
            if (months > 0) {
                args.add(I18n.of(WadaTranslate.UTIL_TIME_MONTH, months));
            }
        }
        if (fields.contains(TimeField.WEEK)) {
            var weeks = difference / WEEK;
            difference = difference % WEEK;
            if (weeks > 0) {
                args.add(I18n.of(WadaTranslate.UTIL_TIME_WEEK, weeks));
            }
        }
        if (fields.contains(TimeField.DAY)) {
            var days = difference / DAY;
            difference = difference % DAY;
            if (days > 0) {
                args.add(I18n.of(WadaTranslate.UTIL_TIME_DAY, days));
            }
        }
        if (fields.contains(TimeField.HOUR)) {
            var hours = difference / HOUR;
            difference = difference % HOUR;
            if (hours > 0) {
                args.add(I18n.of(WadaTranslate.UTIL_TIME_HOUR, hours));
            }
        }
        if (fields.contains(TimeField.MINUTE)) {
            var minutes = difference / MINUTE;
            difference = difference % MINUTE;
            if (minutes > 0) {
                args.add(I18n.of(WadaTranslate.UTIL_TIME_MINUTE, minutes));
            }
        }
        if (fields.contains(TimeField.SECOND)) {
            var ms = (double) difference / SECOND;
            args.add(I18n.of(WadaTranslate.UTIL_TIME_SECOND, format.format(ms)));
        }

        return I18n.of(WadaTranslate.UTIL_TIME_TIME_LEFT, args.toArray());
    }

    public String get() {
        return get("");
    }

    public enum TimeField {
        YEAR,
        MONTH,
        WEEK,
        DAY,
        HOUR,
        MINUTE,
        SECOND,
        MILLISECOND,
    }

}