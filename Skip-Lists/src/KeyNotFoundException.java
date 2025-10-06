public class KeyNotFoundException extends SkipListException {
    public KeyNotFoundException(String message, int key) {
        super(message, key);
    }
}
