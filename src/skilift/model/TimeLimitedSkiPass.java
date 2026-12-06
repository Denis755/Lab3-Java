package skilift.model;

import java.time.LocalDate;

/** Ski-pass без обліку кількості підйомів (пів дня, дні, сезон). */
public class TimeLimitedSkiPass extends SkiPass {

    public TimeLimitedSkiPass(String id, SkiPassType type,
                              LocalDate validFrom, LocalDate validUntil) {
        super(id, type, validFrom, validUntil);
    }

    @Override
    public boolean hasCredit() {
        return true;
    }

    @Override
    public void consumeRide() {
        // підйоми не обліковуються — нічого не списуємо
    }

    @Override
    public String getCreditInfo() {
        return "підйоми: без обмежень";
    }
}
