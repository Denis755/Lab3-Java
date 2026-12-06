package skilift.model;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** Категорія днів, у які діє ski-pass. */
public enum DayCategory {
    WEEKDAY("робочі дні"),
    WEEKEND("вихідні дні"),
    ANY("будь-які дні");

    private final String title;

    DayCategory(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public static boolean isWeekend(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }

    /** Чи підпадає вказана дата під цю категорію днів. */
    public boolean matches(LocalDate date) {
        return switch (this) {
            case WEEKDAY -> !isWeekend(date);
            case WEEKEND -> isWeekend(date);
            case ANY -> true;
        };
    }
}
