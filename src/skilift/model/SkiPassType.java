package skilift.model;

import java.time.LocalTime;

import static skilift.model.DayCategory.ANY;
import static skilift.model.DayCategory.WEEKDAY;
import static skilift.model.DayCategory.WEEKEND;
import static skilift.model.SkiPassType.Kind.RIDE_LIMITED;
import static skilift.model.SkiPassType.Kind.TIME_LIMITED;

/** Усі види ski-pass, які продає курорт. */
public enum SkiPassType {
    // ---- Робочі дні, без обліку кількості підйомів ----
    WEEKDAY_MORNING("Будні: пів дня (09-13)", WEEKDAY, TIME_LIMITED, 1, 0, 9, 13),
    WEEKDAY_AFTERNOON("Будні: пів дня (13-17)", WEEKDAY, TIME_LIMITED, 1, 0, 13, 17),
    WEEKDAY_1_DAY("Будні: 1 день", WEEKDAY, TIME_LIMITED, 1, 0, 9, 17),
    WEEKDAY_2_DAYS("Будні: 2 дні", WEEKDAY, TIME_LIMITED, 2, 0, 9, 17),
    WEEKDAY_5_DAYS("Будні: 5 днів", WEEKDAY, TIME_LIMITED, 5, 0, 9, 17),
    // ---- Робочі дні, по кількості підйомів ----
    WEEKDAY_10_RIDES("Будні: 10 підйомів", WEEKDAY, RIDE_LIMITED, 0, 10, 9, 17),
    WEEKDAY_20_RIDES("Будні: 20 підйомів", WEEKDAY, RIDE_LIMITED, 0, 20, 9, 17),
    WEEKDAY_50_RIDES("Будні: 50 підйомів", WEEKDAY, RIDE_LIMITED, 0, 50, 9, 17),
    WEEKDAY_100_RIDES("Будні: 100 підйомів", WEEKDAY, RIDE_LIMITED, 0, 100, 9, 17),
    // ---- Вихідні дні, без обліку кількості підйомів ----
    WEEKEND_MORNING("Вихідні: пів дня (09-13)", WEEKEND, TIME_LIMITED, 1, 0, 9, 13),
    WEEKEND_AFTERNOON("Вихідні: пів дня (13-17)", WEEKEND, TIME_LIMITED, 1, 0, 13, 17),
    WEEKEND_1_DAY("Вихідні: 1 день", WEEKEND, TIME_LIMITED, 1, 0, 9, 17),
    WEEKEND_2_DAYS("Вихідні: 2 дні", WEEKEND, TIME_LIMITED, 2, 0, 9, 17),
    // ---- Вихідні дні, по кількості підйомів ----
    WEEKEND_10_RIDES("Вихідні: 10 підйомів", WEEKEND, RIDE_LIMITED, 0, 10, 9, 17),
    WEEKEND_20_RIDES("Вихідні: 20 підйомів", WEEKEND, RIDE_LIMITED, 0, 20, 9, 17),
    WEEKEND_50_RIDES("Вихідні: 50 підйомів", WEEKEND, RIDE_LIMITED, 0, 50, 9, 17),
    WEEKEND_100_RIDES("Вихідні: 100 підйомів", WEEKEND, RIDE_LIMITED, 0, 100, 9, 17),
    // ---- Сезонний абонемент ----
    SEASON("Абонемент на сезон", ANY, Kind.SEASON, 0, 0, 9, 17);

    /** Спосіб обмеження ski-pass. */
    public enum Kind { TIME_LIMITED, RIDE_LIMITED, SEASON }

    private final String title;
    private final DayCategory dayCategory;
    private final Kind kind;
    private final int days;
    private final int rides;
    private final LocalTime from;
    private final LocalTime to;

    SkiPassType(String title, DayCategory dayCategory, Kind kind,
                int days, int rides, int fromHour, int toHour) {
        this.title = title;
        this.dayCategory = dayCategory;
        this.kind = kind;
        this.days = days;
        this.rides = rides;
        this.from = LocalTime.of(fromHour, 0);
        this.to = LocalTime.of(toHour, 0);
    }

    public String getTitle() { return title; }
    public DayCategory getDayCategory() { return dayCategory; }
    public Kind getKind() { return kind; }
    public int getDays() { return days; }
    public int getRides() { return rides; }

    /** Інтервал [from; to) — у межах якого дозволено прохід. */
    public boolean isWithinTimeWindow(LocalTime time) {
        return !time.isBefore(from) && time.isBefore(to);
    }

    public String getTimeWindowText() {
        return from + "-" + to;
    }

    @Override
    public String toString() {
        return title;
    }
}
