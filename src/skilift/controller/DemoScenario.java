package skilift.controller;

import skilift.model.SkiPassCard;
import skilift.model.SkiPassRegistry;
import skilift.model.SkiPassType;
import skilift.model.SkiResort;
import skilift.view.ConsoleView;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Заздалегідь підготовлений сценарій, що демонструє всі варіанти дозволу
 * та відмови. Працює на окремій моделі, щоб не змішувати дані з інтерактивним режимом.
 */
public class DemoScenario {
    private final ConsoleView view;

    public DemoScenario(ConsoleView view) {
        this.view = view;
    }

    public void run() {
        SkiPassRegistry registry = new SkiPassRegistry(
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 3, 31));
        // середа, 9 грудня 2026, 10:00
        SkiResort resort = new SkiResort(registry,
                LocalDateTime.of(2026, 12, 9, 10, 0));

        view.showSection("1. Продаж ski-pass у середу 2026-12-09");
        SkiPassCard day = resort.issuePass(SkiPassType.WEEKDAY_1_DAY);
        SkiPassCard rides10 = resort.issuePass(SkiPassType.WEEKDAY_10_RIDES);
        SkiPassCard afternoon = resort.issuePass(SkiPassType.WEEKDAY_AFTERNOON);
        SkiPassCard weekend = resort.issuePass(SkiPassType.WEEKEND_1_DAY);
        SkiPassCard season = resort.issuePass(SkiPassType.SEASON);
        SkiPassCard violator = resort.issuePass(SkiPassType.WEEKDAY_5_DAYS);
        SkiPassCard broken = resort.issuePass(SkiPassType.WEEKDAY_2_DAYS);
        SkiPassCard weekendRides = resort.issuePass(SkiPassType.WEEKEND_20_RIDES);
        SkiPassCard fake = resort.forgeCard();
        view.showCards(resort.getCards(), registry);

        view.showSection("2. Середа 10:00 — перші проходи");
        pass(resort, day);
        pass(resort, rides10);
        pass(resort, rides10);
        pass(resort, afternoon);      // пів дня 13-17 — ще зарано
        pass(resort, weekend);        // діє лише з суботи
        pass(resort, weekendRides);   // вихідна картка в будній день
        pass(resort, season);

        view.showSection("3. Блокування, пошкоджена та підробна картки");
        resort.blockPass(violator.getLabel());
        view.showMessage("Система заблокувала " + violator.getLabel()
                + " за порушення правил підйому.");
        pass(resort, violator);
        broken.damage();
        view.showMessage("Картка " + broken.getLabel() + " пошкоджена.");
        pass(resort, broken);
        pass(resort, fake);

        view.showSection("4. Середа 14:00 — використовуємо всі 10 підйомів");
        resort.setCurrentTime(LocalDateTime.of(2026, 12, 9, 14, 0));
        pass(resort, afternoon);
        for (int i = 0; i < 9; i++) {
            pass(resort, rides10);    // 8 дозволів, а потім відмова
        }

        view.showSection("5. Середа 17:30 — підйомник закрито");
        resort.setCurrentTime(LocalDateTime.of(2026, 12, 9, 17, 30));
        pass(resort, season);

        view.showSection("6. Субота 2026-12-12 11:00");
        resort.setCurrentTime(LocalDateTime.of(2026, 12, 12, 11, 0));
        pass(resort, day);            // денний на середу — прострочено
        pass(resort, weekend);
        pass(resort, weekendRides);
        pass(resort, season);

        view.showSection("7. Звіт турнікета");
        view.showSummary(resort.getStatistics());
        System.out.println();
        view.showByType(resort.getStatistics());
    }

    private void pass(SkiResort resort, SkiPassCard card) {
        view.showAccessResult(resort.passThrough(card));
    }
}
