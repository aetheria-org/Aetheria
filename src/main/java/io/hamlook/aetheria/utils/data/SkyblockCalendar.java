package io.hamlook.aetheria.utils.data;

public final class SkyblockCalendar {

    private static final String[] SEASONS = {"Early Spring", "Spring", "Late Spring", "Early Summer", "Summer", "Late Summer", "Early Autumn", "Autumn", "Late Autumn", "Early Winter", "Winter", "Late Winter"};
    private static long epochMs = 1_656_536_100_000L;
    private static long yearSeconds = 446_400L;
    private static long monthSeconds = 37_200L;
    private static long daySeconds = 1_200L;
    private static long hourSeconds = 50L;

    private SkyblockCalendar() {
    }

    public static Snapshot now() {
        return new Snapshot(sbSeconds());
    }

    public static long sbSeconds() {
        return formulaSeconds(System.currentTimeMillis());
    }

    public static long sbHours() {
        return sbSeconds() / hourSeconds;
    }

    public static long realMs(int year, int monthIndex, int day) {
        requireRange(monthIndex, 0, 11, "monthIndex");
        requireRange(day, 1, 31, "day");
        return epochMs + (year * 12L + monthIndex) * monthSeconds * 1_000L + (day - 1L) * daySeconds * 1_000L;
    }

    public static long realMs(int year, int monthIndex, int day, int hour) {
        requireRange(hour, 0, 23, "hour");
        return realMs(year, monthIndex, day) + hour * hourSeconds * 1_000L;
    }

    public static long nextHourMs(Snapshot snapshot, int targetHour) {
        requireRange(targetHour, 0, 23, "targetHour");
        long ms = realMs(snapshot.year, snapshot.monthIndex, snapshot.day, targetHour);
        if (ms > System.currentTimeMillis()) return ms;

        int year = snapshot.year;
        int month = snapshot.monthIndex;
        int day = snapshot.day + 1;
        if (day > 31) {
            day = 1;
            month++;
            if (month > 11) {
                month = 0;
                year++;
            }
        }
        return realMs(year, month, day, targetHour);
    }

    public static void configure(long epochMs, long yearSeconds, long monthSeconds, long daySeconds, long hourSeconds) {
        if (epochMs <= 0 || yearSeconds <= 0 || monthSeconds <= 0 || daySeconds <= 0 || hourSeconds <= 0) {
            throw new IllegalArgumentException("Skyblock calendar values must be positive");
        }
        SkyblockCalendar.epochMs = epochMs;
        SkyblockCalendar.yearSeconds = yearSeconds;
        SkyblockCalendar.monthSeconds = monthSeconds;
        SkyblockCalendar.daySeconds = daySeconds;
        SkyblockCalendar.hourSeconds = hourSeconds;
    }

    private static long formulaSeconds(long wallMs) {
        return Math.max(0, (wallMs - epochMs) / 1_000L);
    }

    private static long minuteOf(long seconds) {
        return Math.floorMod(seconds * 6L / 5L, 60L);
    }

    private static void requireRange(int value, int min, int max, String name) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " must be " + min + ".." + max + ", got " + value);
        }
    }

    public static final class Snapshot {
        public final int year;
        public final int monthIndex;
        public final int day;
        public final int hour;
        public final int minuteExact;

        private Snapshot(long seconds) {
            year = (int) (seconds / yearSeconds);
            monthIndex = (int) ((seconds / monthSeconds) % 12L);
            day = (int) ((seconds / daySeconds) % 31L) + 1;
            hour = (int) ((seconds / hourSeconds) % 24L);
            minuteExact = (int) minuteOf(seconds);
        }

        public boolean isSpring() {
            return monthIndex <= 2;
        }

        public String season() {
            return monthIndex >= 0 && monthIndex < SEASONS.length ? SEASONS[monthIndex] : "Unknown";
        }

        public String seasonAndYear() {
            return season() + ", Year " + year;
        }

        public long millisUntilHour(int targetHour) {
            requireRange(targetHour, 0, 23, "targetHour");
            int hours = Math.floorMod(targetHour - hour, 24);
            if (hours == 0 && minuteExact > 0) {
                hours = 24;
            }
            return Math.round((hours * 60L - minuteExact) * (hourSeconds * 1_000L / 60.0));
        }

        public String formattedTime() {
            int displayHour = hour;
            String period = "am";
            if (hour > 12) {
                displayHour -= 12;
                period = "pm";
            } else if (hour == 12) {
                period = "pm";
            } else if (hour == 0) {
                displayHour = 12;
            }
            return displayHour + ":" + (minuteExact < 10 ? "0" : "") + minuteExact + period;
        }

        @Override
        public String toString() {
            return seasonAndYear() + " " + day + " " + formattedTime();
        }
    }
}
