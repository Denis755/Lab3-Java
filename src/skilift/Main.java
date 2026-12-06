package skilift;

import skilift.controller.DemoScenario;
import skilift.controller.SkiLiftController;
import skilift.model.SkiPassRegistry;
import skilift.model.SkiResort;
import skilift.view.ConsoleView;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Scanner;

/**
 * Лабораторна робота 3, завдання 3.3:
 * модель вбудованого процесора турнікета лижного підйомника.
 *
 * Запуск: java skilift.Main          — інтерактивне меню
 *         java skilift.Main --demo   — лише демонстраційний сценарій
 */
public class Main {
    public static void main(String[] args) {
        ConsoleView view = new ConsoleView();

        if (args.length > 0 && args[0].equals("--demo")) {
            new DemoScenario(view).run();
            return;
        }

        SkiPassRegistry registry = new SkiPassRegistry(
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 3, 31));
        // стартуємо в робочий день сезону о 10:00; час можна змінити пунктом меню 8
        SkiResort model = new SkiResort(registry, LocalDateTime.of(2026, 12, 9, 10, 0));
        new SkiLiftController(model, view, new Scanner(System.in)).run();
    }
}
