package skilift.model;

/** Не вдалося зчитати дані з картки. */
public class CardReadException extends Exception {
    private static final long serialVersionUID = 1L;

    public CardReadException(String message) {
        super(message);
    }
}
