package skilift.model;

/** Фізична картка, на якій зберігаються дані ski-pass. */
public class SkiPassCard {
    private final SkiPass data;
    private boolean damaged;

    public SkiPassCard(SkiPass data) {
        this.data = data;
    }

    /** Ідентифікатор, надрукований на картці. */
    public String getLabel() {
        return data.getId();
    }

    public boolean isDamaged() {
        return damaged;
    }

    /** Імітація пошкодження чипа: після цього дані не зчитуються. */
    public void damage() {
        damaged = true;
    }

    /** Зчитування даних турнікетом. */
    public SkiPass read() throws CardReadException {
        if (damaged) {
            throw new CardReadException("чип картки " + getLabel() + " пошкоджено");
        }
        return data;
    }

    @Override
    public String toString() {
        return data + (damaged ? "  [ПОШКОДЖЕНА]" : "");
    }
}
