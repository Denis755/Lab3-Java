package skilift.model;

/** Причини відмови в проході. */
public enum DenyReason {
    UNREADABLE("не вдалося зчитати дані картки"),
    NOT_REGISTERED("картки немає в реєстрі (підробка?)"),
    BLOCKED("картку заблоковано за порушення правил"),
    NOT_YET_VALID("термін дії ще не почався"),
    EXPIRED("термін дії картки минув"),
    WRONG_DAY("картка не діє в цей день тижня"),
    WRONG_TIME("картка не діє в цей час"),
    NO_RIDES_LEFT("на картці не залишилось підйомів");

    private final String description;

    DenyReason(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
