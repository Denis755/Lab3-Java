package skilift.model;

import java.time.LocalDate;

/** Ski-pass з обліком кількості підйомів. */
public class RideLimitedSkiPass extends SkiPass {
    private final int totalRides;
    private int remainingRides;

    public RideLimitedSkiPass(String id, SkiPassType type,
                              LocalDate validFrom, LocalDate validUntil, int rides) {
        super(id, type, validFrom, validUntil);
        this.totalRides = rides;
        this.remainingRides = rides;
    }

    public int getRemainingRides() {
        return remainingRides;
    }

    @Override
    public boolean hasCredit() {
        return remainingRides > 0;
    }

    @Override
    public void consumeRide() {
        if (remainingRides <= 0) {
            throw new IllegalStateException("Немає підйомів на картці " + getId());
        }
        remainingRides--;
    }

    @Override
    public String getCreditInfo() {
        return "підйомів: " + remainingRides + " з " + totalRides;
    }
}
