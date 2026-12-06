package skilift.model;

import java.time.LocalDateTime;

/**
 * Результат спроби проходу.
 *
 * @param cardLabel  номер картки (як надруковано на ній)
 * @param type       тип ski-pass або null, якщо картку не вдалося зчитати
 * @param reason     причина відмови або null, якщо прохід дозволено
 * @param creditInfo залишок кредитів після проходу (або null)
 */
public record AccessResult(LocalDateTime time, String cardLabel, SkiPassType type,
                           DenyReason reason, String creditInfo) {

    public static AccessResult granted(LocalDateTime time, SkiPass pass) {
        return new AccessResult(time, pass.getId(), pass.getType(),
                null, pass.getCreditInfo());
    }

    public static AccessResult denied(LocalDateTime time, String cardLabel,
                                      SkiPassType type, DenyReason reason) {
        return new AccessResult(time, cardLabel, type, reason, null);
    }

    public boolean isGranted() {
        return reason == null;
    }
}
