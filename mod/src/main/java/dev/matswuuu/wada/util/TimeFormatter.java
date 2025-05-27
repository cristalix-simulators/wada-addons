package dev.matswuuu.wada.util;

@Accessors(fluent = true, chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class TimeFormatter {

    public static final long SECOND = 1_000;
    public static final long MINUTE = 60 * SECOND;
    public static final long HOUR = 60 * MINUTE;
    public static final long DAY = 24 * HOUR;
    public static final long WEEK = 7 * DAY;
    public static final long MONTH = 30 * DAY;
    public static final long YEAR = 365 * DAY;

    public static final String yearI18n = I18N.BEESWARM_UTIL_TIME_YEAR;
    public static final String monthI18n = I18N.BEESWARM_UTIL_TIME_MONTH;
    public static final String weekI18n = I18N.BEESWARM_UTIL_TIME_WEEK;
    public static final String dayI18n = I18N.BEESWARM_UTIL_TIME_DAY;
    public static final String hourI18n = I18N.BEESWARM_UTIL_TIME_HOUR;
    public static final String minuteI18n = I18N.BEESWARM_UTIL_TIME_MINUTE;
    public static final String secondI18n = I18N.BEESWARM_UTIL_TIME_SECOND;

    final Set<TimeField> fields = new HashSet<>();
    final long end;

    boolean applyIfZero;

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
        return with(CollectionUtils.setOf(timeFields));
    }

    public String get(String beforeTime) {
        val args = new ArrayList<>();
        args.add(beforeTime);

        var difference = end;

        if (fields.contains(TimeField.YEAR)) {
            val years = difference / YEAR;
            difference = difference % YEAR;
            if (years > 0 || applyIfZero) args.add(I18n.of(yearI18n, years));
        }
        if (fields.contains(TimeField.MONTH)) {
            val months = difference / MONTH;
            difference = difference % MONTH;
            if (months > 0 || applyIfZero) args.add(I18n.of(monthI18n, months));
        }
        if (fields.contains(TimeField.WEEK)) {
            val weeks = difference / WEEK;
            difference = difference % WEEK;
            if (weeks > 0 || applyIfZero) args.add(I18n.of(weekI18n, weeks));
        }
        if (fields.contains(TimeField.DAY)) {
            val days = difference / DAY;
            difference = difference % DAY;
            if (days > 0 || applyIfZero) args.add(I18n.of(dayI18n, days));
        }
        if (fields.contains(TimeField.HOUR)) {
            val hours = difference / HOUR;
            difference = difference % HOUR;
            if (hours > 0 || applyIfZero) args.add(I18n.of(hourI18n, hours));
        }
        if (fields.contains(TimeField.MINUTE)) {
            val minutes = difference / MINUTE;
            difference = difference % MINUTE;
            if (minutes > 0 || applyIfZero) args.add(I18n.of(minuteI18n, minutes));
        }
        if (fields.contains(TimeField.SECOND)) {
            val seconds = difference / SECOND;
            if (seconds > 0 || applyIfZero) args.add(I18n.of(secondI18n, seconds));
        }

        return I18n.of(I18N.BEESWARM_UTIL_TIME_TIME_LEFT, args.toArray());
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
        SECOND
    }

}