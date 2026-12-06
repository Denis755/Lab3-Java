package skilift.model;

import java.time.LocalDate;

/**
 * Дані, записані на картці ski-pass: унікальний ідентифікатор, тип,
 * термін дії та (у нащадків) кількість підйомів.
 */
public abstract class SkiPass {
    private final String id;
    private final SkiPassType type;
    private final LocalDate validFrom;
    private final LocalDate validUntil;

    protected SkiPass(String id, SkiPassType type,
                      LocalDate validFrom, LocalDate validUntil) {
        this.id = id;
        this.type = type;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
    }

    public String getId() { return id; }
    public SkiPassType getType() { return type; }
    public LocalDate getValidFrom() { return validFrom; }
    public LocalDate getValidUntil() { return validUntil; }

    public boolean isNotYetValidOn(LocalDate date) {
        return date.isBefore(validFrom);
    }

    public boolean isExpiredOn(LocalDate date) {
        return date.isAfter(validUntil);
    }

    /** Чи залишились на картці кредити для поїздок. */
    public abstract boolean hasCredit();

    /** Списати одну поїздку (якщо картка передбачає облік підйомів). */
    public abstract void consumeRide();

    /** Текстовий опис залишку кредитів. */
    public abstract String getCreditInfo();

    @Override
    public String toString() {
        return String.format("%-10s | %-26s | %s, %s | %s .. %s | %s",
                id, type.getTitle(), type.getDayCategory().getTitle(),
                type.getTimeWindowText(), validFrom, validUntil, getCreditInfo());
    }
}
