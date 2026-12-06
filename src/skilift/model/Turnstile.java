package skilift.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.function.Supplier;

/** Вбудований процесор турнікета: перевіряє картку, списує поїздку, веде облік. */
public class Turnstile {
    private final SkiPassRegistry registry;
    private final Supplier<LocalDateTime> clock;
    private final PassStatistics statistics = new PassStatistics();

    public Turnstile(SkiPassRegistry registry, Supplier<LocalDateTime> clock) {
        this.registry = registry;
        this.clock = clock;
    }

    public PassStatistics getStatistics() {
        return statistics;
    }

    /** Обробити піднесену до турнікета картку. */
    public AccessResult process(SkiPassCard card) {
        LocalDateTime now = clock.get();
        AccessResult result;
        try {
            if (card == null) {
                throw new CardReadException("картку не піднесено");
            }
            SkiPass pass = card.read();
            DenyReason reason = check(pass, now);
            if (reason == null) {
                pass.consumeRide();
                result = AccessResult.granted(now, pass);
            } else {
                result = AccessResult.denied(now, pass.getId(), pass.getType(), reason);
            }
        } catch (CardReadException e) {
            String label = card == null ? "-" : card.getLabel();
            result = AccessResult.denied(now, label, null, DenyReason.UNREADABLE);
        }
        statistics.register(result);
        return result;
    }

    /** @return причина відмови або null, якщо прохід дозволено */
    private DenyReason check(SkiPass pass, LocalDateTime now) {
        LocalDate date = now.toLocalDate();
        SkiPassType type = pass.getType();

        if (!registry.isRegistered(pass.getId())) return DenyReason.NOT_REGISTERED;
        if (registry.isBlocked(pass.getId())) return DenyReason.BLOCKED;
        if (pass.isNotYetValidOn(date)) return DenyReason.NOT_YET_VALID;
        if (pass.isExpiredOn(date)) return DenyReason.EXPIRED;
        if (!type.getDayCategory().matches(date)) return DenyReason.WRONG_DAY;
        if (!type.isWithinTimeWindow(now.toLocalTime())) return DenyReason.WRONG_TIME;
        if (!pass.hasCredit()) return DenyReason.NO_RIDES_LEFT;
        return null;
    }
}
