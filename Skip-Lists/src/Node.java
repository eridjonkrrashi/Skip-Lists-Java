import java.io.Serializable;
import java.util.Map;
import java.util.Objects;

public class Node<K, V> implements Map.Entry<K, V>, Serializable {
    private static final long serialVersionUID = 1L;

    private final K key;
    private V value;
    private final int level;
    Node<K, V> next;

	Node<K, V> prev;

	Node<K, V> above;

	Node<K, V> below;

    public Node(K key, V value, int level) {
        this.key = key;
        this.value = value;
        this.level = level;
    }

    @Override
    public K getKey() { return key; }

    @Override
    public V getValue() { return value; }

    @Override
    public V setValue(V val) {
        V old = value;
        value = val;
        return old;
    }

    @Override
    public String toString() {
        return "Node{" + "key=" + key + ", value=" + value + ", level=" + level + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Node)) return false;
        Node<?, ?> other = (Node<?, ?>) obj;
        return Objects.equals(key, other.key) && Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key, value);
    }
}