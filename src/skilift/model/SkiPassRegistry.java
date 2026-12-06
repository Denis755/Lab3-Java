package skilift.model;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Система-реєстр виданих карток: випуск і блокування ski-pass. */
public class SkiPassRegistry {
    private final LocalDate seasonStart;
    private final LocalDate seasonEnd;
    private final Map<String, SkiPassType> issued = new LinkedHashMap<>();
    private final Set<String> blocked = new HashSet<>();
    private int nextNumber = 1;

    public SkiPassRegistry(LocalDate seasonStart, LocalDate seasonEnd) {
        if (seasonEnd.isBefore(seasonStart)) {
            throw new IllegalArgumentException("Кінець сезону раніше за початок");
        }
        this.seasonStart = seasonStart;
        this.seasonEnd = seasonEnd;
    }

    public LocalDate getSeasonStart() { return seasonStart; }
    public LocalDate getSeasonEnd() { return seasonEnd; }

    /** Випустити ski-pass; діє з дати продажу або з найближчого відповідного дня. */
    public SkiPassCard issue(SkiPassType type, LocalDate saleDate) {
        if (saleDate.isAfter(seasonEnd)) {
            throw new IllegalArgumentException("Сезон завершено " + seasonEnd);
        }
        LocalDate start = saleDate.isBefore(seasonStart) ? seasonStart : saleDate;
        String id = String.format("SP-%05d", nextNumber);

        SkiPass pass = switch (type.getKind()) {
            case TIME_LIMITED -> {
                DayCategory days = type.getDayCategory();
                LocalDate from = nthMatchingDay(days, start, 1);
                LocalDate until = nthMatchingDay(days, from, type.getDays());
                if (until.isAfter(seasonEnd)) {
                    throw new IllegalArgumentException(
                            "Термін дії виходить за межі сезону (" + seasonEnd + ")");
                }
                yield new TimeLimitedSkiPass(id, type, from, until);
            }
            case RIDE_LIMITED ->
                    new RideLimitedSkiPass(id, type, start, seasonEnd, type.getRides());
            case SEASON -> new TimeLimitedSkiPass(id, type, seasonStart, seasonEnd);
        };

        nextNumber++;
        issued.put(id, type);
        return new SkiPassCard(pass);
    }

    /** Заблокувати ski-pass через порушення правил підйому. */
    public void block(String id) {
        if (!issued.containsKey(id)) {
            throw new IllegalArgumentException("Ski-pass " + id + " немає в реєстрі");
        }
        if (!blocked.add(id)) {
            throw new IllegalArgumentException("Ski-pass " + id + " уже заблоковано");
        }
    }

    public boolean isRegistered(String id) {
        return issued.containsKey(id);
    }

    public boolean isBlocked(String id) {
        return blocked.contains(id);
    }

    public Map<String, SkiPassType> getIssued() {
        return Collections.unmodifiableMap(issued);
    }

    /** n-й (від 1) день, починаючи з start, що належить до категорії. */
    private static LocalDate nthMatchingDay(DayCategory category,
                                            LocalDate start, int n) {
        LocalDate day = start;
        int count = 0;
        while (true) {
            if (category.matches(day) && ++count == n) {
                return day;
            }
            day = day.plusDays(1);
        }
    }
}
