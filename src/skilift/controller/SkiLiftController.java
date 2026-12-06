package skilift.controller;

import skilift.model.DayCategory;
import skilift.model.SkiPassCard;
import skilift.model.SkiPassType;
import skilift.model.SkiResort;
import skilift.view.ConsoleView;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Контролер (MVC): читає команди користувача і передає їх моделі. */
public class SkiLiftController {
    private static final DateTimeFormatter INPUT_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final SkiResort model;
    private final ConsoleView view;
    private final Scanner in;

    public SkiLiftController(SkiResort model, ConsoleView view, Scanner in) {
        this.model = model;
        this.view = view;
        this.in = in;
    }

    public void run() {
        while (true) {
            view.showHeader(model.getCurrentTime());
            view.showMenu();
            String choice = ask("Ваш вибір: ");
            if (choice == null || choice.equals("0")) {
                view.showMessage("Роботу завершено.");
                return;
            }
            try {
                handle(choice);
            } catch (IllegalArgumentException e) {
                view.showError(e.getMessage());
            }
        }
    }

    private void handle(String choice) {
        switch (choice) {
            case "1" -> view.showTypes(SkiPassType.values());
            case "2" -> issuePass();
            case "3" -> view.showCards(model.getCards(), model.getRegistry());
            case "4" -> {
                String id = askCardId();
                model.blockPass(id);
                view.showMessage("Ski-pass " + id + " заблоковано.");
            }
            case "5" -> view.showAccessResult(model.passThrough(askCardId()));
            case "6" -> {
                String id = askCardId();
                model.damageCard(id);
                view.showMessage("Картку " + id + " пошкоджено, вона не зчитується.");
            }
            case "7" -> view.showMessage("Підробка: " + model.forgeCard().getLabel());
            case "8" -> changeTime();
            case "9" -> view.showSummary(model.getStatistics());
            case "10" -> view.showByType(model.getStatistics());
            case "11" -> new DemoScenario(view).run();
            default -> view.showError("невідомий пункт меню");
        }
    }

    private void issuePass() {
        SkiPassType[] types = SkiPassType.values();
        view.showTypes(types);
        int index = parseInt(ask("Номер виду ski-pass: ")) - 1;
        if (index < 0 || index >= types.length) {
            throw new IllegalArgumentException("немає виду з таким номером");
        }
        SkiPassCard card = model.issuePass(types[index]);
        view.showIssued(card);
    }

    private void changeTime() {
        String text = ask("Нові дата й час (рррр-мм-дд гг:хх): ");
        try {
            LocalDateTime time = LocalDateTime.parse(text, INPUT_TIME);
            model.setCurrentTime(time);
            boolean weekend = DayCategory.isWeekend(time.toLocalDate());
            view.showMessage("Поточний час: " + ConsoleView.formatTime(time) + ", "
                    + (weekend ? "вихідний" : "робочий") + " день");
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("неправильний формат дати: " + text);
        }
    }

    private String askCardId() {
        view.showCards(model.getCards(), model.getRegistry());
        return ask("Номер картки (напр. SP-00001): ").toUpperCase();
    }

    private String ask(String text) {
        view.prompt(text);
        if (!in.hasNextLine()) {
            return null;
        }
        // BOM може прийти з перенаправленого вводу
        return in.nextLine().replace("﻿", "").trim();
    }

    private static int parseInt(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("потрібно ввести число");
        }
    }
}
