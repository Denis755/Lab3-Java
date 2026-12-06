package skilift.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** Облік дозволів і відмов: сумарно та по типах ski-pass. */
public class PassStatistics {

    /** Лічильник дозволів/відмов. */
    public static class Counter {
        private int granted;
        private int denied;

        void add(boolean isGranted) {
            if (isGranted) granted++;
            else denied++;
        }

        public int getGranted() { return granted; }
        public int getDenied() { return denied; }
        public int getTotal() { return granted + denied; }
    }

    private final Counter total = new Counter();
    private final Map<SkiPassType, Counter> byType = new EnumMap<>(SkiPassType.class);
    /** Спроби з карток, тип яких визначити не вдалося (картку не зчитано). */
    private final Counter unknownType = new Counter();
    private final Map<DenyReason, Integer> deniedByReason =
            new EnumMap<>(DenyReason.class);

    public void register(AccessResult result) {
        total.add(result.isGranted());
        if (result.type() == null) {
            unknownType.add(result.isGranted());
        } else {
            byType.computeIfAbsent(result.type(), t -> new Counter())
                    .add(result.isGranted());
        }
        if (!result.isGranted()) {
            deniedByReason.merge(result.reason(), 1, Integer::sum);
        }
    }

    public Counter getTotal() { return total; }
    public Counter getUnknownType() { return unknownType; }

    public Map<SkiPassType, Counter> getByType() {
        return Collections.unmodifiableMap(byType);
    }

    public Map<DenyReason, Integer> getDeniedByReason() {
        return Collections.unmodifiableMap(deniedByReason);
    }
}
