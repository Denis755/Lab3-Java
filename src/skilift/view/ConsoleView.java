package skilift.view;

import skilift.model.AccessResult;
import skilift.model.PassStatistics;
import skilift.model.SkiPassCard;
import skilift.model.SkiPassRegistry;
import skilift.model.SkiPassType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/** Представлення (MVC): лише виведення в консоль. */
public class ConsoleView {
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Locale UA = Locale.forLanguageTag("uk");

    public void showHeader(LocalDateTime now) {
        System.out.println();
        System.out.println("=========== ТУРНІКЕТ ЛИЖНОГО ПІДЙОМНИКА ===========");
        System.out.println("Поточний час моделі: " + formatTime(now));
    }

    public void showMenu() {
        System.out.println("""
                 1. Показати види ski-pass
                 2. Випустити ski-pass
                 3. Список виданих карток
                 4. Заблокувати ski-pass (порушення правил)
                 5. Прикласти картку до турнікета
                 6. Пошкодити картку (імітація збою зчитування)
                 7. Виготовити підробну картку
                 8. Змінити поточні дату й час
                 9. Статистика: сумарні дані
                10. Статистика: по типах ski-pass
                11. Демонстраційний сценарій
                 0. Вихід""");
    }

    public void prompt(String text) {
        System.out.print(text);
    }

    public void showMessage(String text) {
        System.out.println(text);
    }

    public void showError(String text) {
        System.out.println("Помилка: " + text);
    }

    public void showSection(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }

    public void showTypes(SkiPassType[] types) {
        System.out.println("Види ski-pass:");
        for (int i = 0; i < types.length; i++) {
            SkiPassType t = types[i];
            System.out.printf("%3d. %-26s | %-15s | %s%n", i + 1, t.getTitle(),
                    t.getDayCategory().getTitle(), describeLimit(t));
        }
    }

    public void showIssued(SkiPassCard card) {
        System.out.println("Випущено ski-pass:");
        System.out.println("  " + card);
    }

    public void showCards(List<SkiPassCard> cards, SkiPassRegistry registry) {
        if (cards.isEmpty()) {
            System.out.println("Виданих карток немає.");
            return;
        }
        System.out.println("Картки на руках у лижників (" + cards.size() + "):");
        for (SkiPassCard card : cards) {
            String mark = registry.isBlocked(card.getLabel()) ? "  [ЗАБЛОКОВАНА]" : "";
            System.out.println("  " + card + mark);
        }
    }

    public void showAccessResult(AccessResult r) {
        String day = r.time().getDayOfWeek().getDisplayName(TextStyle.SHORT, UA);
        String prefix = String.format("[%s %s] %-10s -> ",
                formatTime(r.time()), day, r.cardLabel());
        if (r.isGranted()) {
            System.out.println(prefix + "ПРОХІД ДОЗВОЛЕНО (" + r.creditInfo() + ")");
        } else {
            System.out.println(prefix + "ВІДМОВА: " + r.reason().getDescription());
        }
    }

    public void showSummary(PassStatistics stats) {
        PassStatistics.Counter total = stats.getTotal();
        System.out.println("Сумарні дані турнікета:");
        System.out.printf("  Усього спроб проходу: %d%n", total.getTotal());
        System.out.printf("  Дозволено:            %d%n", total.getGranted());
        System.out.printf("  Відмовлено:           %d%n", total.getDenied());
        if (!stats.getDeniedByReason().isEmpty()) {
            System.out.println("  Відмови за причинами:");
            stats.getDeniedByReason().forEach((reason, count) -> System.out.printf(
                    "    - %-40s %d%n", reason.getDescription(), count));
        }
    }

    public void showByType(PassStatistics stats) {
        System.out.println("Дані по типах ski-pass:");
        if (stats.getTotal().getTotal() == 0) {
            System.out.println("  Спроб проходу ще не було.");
            return;
        }
        System.out.printf("  %-26s %9s %9s %9s%n",
                "Тип", "Дозволів", "Відмов", "Усього");
        stats.getByType().forEach((type, c) -> printRow(type.getTitle(), c));
        if (stats.getUnknownType().getTotal() > 0) {
            printRow("(картку не зчитано)", stats.getUnknownType());
        }
        printRow("РАЗОМ", stats.getTotal());
    }

    private void printRow(String title, PassStatistics.Counter c) {
        System.out.printf("  %-26s %9d %9d %9d%n",
                title, c.getGranted(), c.getDenied(), c.getTotal());
    }

    private static String describeLimit(SkiPassType t) {
        String hours = t.getTimeWindowText();
        return switch (t.getKind()) {
            case TIME_LIMITED ->
                    t.getDays() + " дн., " + hours + ", без обліку підйомів";
            case RIDE_LIMITED ->
                    t.getRides() + " підйомів, " + hours + ", до кінця сезону";
            case SEASON -> "увесь сезон, " + hours + ", без обліку підйомів";
        };
    }

    public static String formatTime(LocalDateTime time) {
        return time.format(TIME);
    }
}
