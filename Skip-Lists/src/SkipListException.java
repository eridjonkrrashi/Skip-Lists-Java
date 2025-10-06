public class SkipListException extends RuntimeException {
    protected final int key;

    public SkipListException(String message, int key) {
        super(String.format("%s (key=%d)", message, key));
        this.key = key;
    }

    public int getKey() {
        return key;
    }
}
