public class DuplicateKeyException extends SkipListException {
    public DuplicateKeyException(String message, int key) {
        super(message, key);
    }
}
