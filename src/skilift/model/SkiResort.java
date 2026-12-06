package skilift.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Модель (MVC): курорт із реєстром карток, турнікетом, «модельним» годинником
 * і картками, що зараз на руках у лижників.
 */
public final class SkiResort {
    private final SkiPassRegistry registry;
    private final Turnstile turnstile;
    private final Map<String, SkiPassCard> cards = new LinkedHashMap<>();
    private LocalDateTime currentTime;
    private int forgedCount;

    public SkiResort(SkiPassRegistry registry, LocalDateTime startTime) {
        this.registry = registry;
        this.currentTime = startTime;
        this.turnstile = new Turnstile(registry, this::getCurrentTime);
    }

    public SkiPassRegistry getRegistry() { return registry; }
    public LocalDateTime getCurrentTime() { return currentTime; }
    public void setCurrentTime(LocalDateTime time) { this.currentTime = time; }
    public PassStatistics getStatistics() { return turnstile.getStatistics(); }

    public List<SkiPassCard> getCards() {
        return new ArrayList<>(cards.values());
    }

    public SkiPassCard issuePass(SkiPassType type) {
        SkiPassCard card = registry.issue(type, currentTime.toLocalDate());
        cards.put(card.getLabel(), card);
        return card;
    }

    public void blockPass(String id) {
        registry.block(id);
    }

    public void damageCard(String id) {
        findCard(id).damage();
    }

    /** Картка, яка виглядає як справжня, але не випускалась системою. */
    public SkiPassCard forgeCard() {
        String id = String.format("FAKE-%03d", ++forgedCount);
        SkiPass data = new TimeLimitedSkiPass(id, SkiPassType.SEASON,
                registry.getSeasonStart(), registry.getSeasonEnd());
        SkiPassCard card = new SkiPassCard(data);
        cards.put(id, card);
        return card;
    }

    public AccessResult passThrough(String id) {
        return turnstile.process(findCard(id));
    }

    public AccessResult passThrough(SkiPassCard card) {
        return turnstile.process(card);
    }

    private SkiPassCard findCard(String id) {
        SkiPassCard card = cards.get(id);
        if (card == null) {
            throw new IllegalArgumentException("Картку " + id + " не знайдено");
        }
        return card;
    }
}
