import java.io.Serializable;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Random;

public class SkipList<K extends Comparable<K>, V> implements Iterable<Map.Entry<K, V>>, Serializable {

    private static final long serialVersionUID = 1L;
    private static final int MAX_LEVEL = 16;

    private final Node<K, V> head;  // Top-left sentinel node
    private int currentLevel;
    private int size;
    private final Random random;

    public SkipList() {
        head = new Node<>(null, null, MAX_LEVEL);
        currentLevel = 0;
        size = 0;
        random = new Random();
    }

    private int randomLevel() {
        int lvl = 1;
        while (random.nextBoolean() && lvl < MAX_LEVEL) {
            lvl++;
        }
        return lvl;
    }

    private Node<K, V> findNode(K key, Node<K, V>[] update) {
        Node<K, V> current = head;
        for (int lvl = currentLevel; lvl >= 0; lvl--) {
            while (current.next[lvl] != null && current.next[lvl].key.compareTo(key) < 0) {
                current = current.next[lvl];
            }
            update[lvl] = current;
        }
        return current.next[0];
    }

    public synchronized V get(K key) {
        if (key == null) return null;
        Node<K, V>[] update = new Node[MAX_LEVEL];
        Node<K, V> node = findNode(key, update);
        if (node != null && node.key.equals(key)) {
            return node.value;
        }
        return null;
    }

    public synchronized boolean containsKey(K key) {
        return get(key) != null;
    }

    public synchronized V put(K key, V value) {
        if (key == null) throw new IllegalArgumentException("Key cannot be null");
        Node<K, V>[] update = new Node[MAX_LEVEL];
        Node<K, V> node = findNode(key, update);

        if (node != null && node.key.equals(key)) {
            V oldVal = node.value;
            node.value = value;
            return oldVal;
        } else {
            int lvl = randomLevel();
            if (lvl > currentLevel + 1) {
                for (int i = currentLevel + 1; i < lvl; i++) {
                    update[i] = head;
                }
                currentLevel = lvl - 1;
            }
            Node<K, V> newNode = new Node<>(key, value, lvl);
            for (int i = 0; i < lvl; i++) {
                newNode.next[i] = update[i].next[i];
                update[i].next[i] = newNode;
            }
            size++;
            return null;
        }
    }

    public synchronized boolean remove(K key) {
        if (key == null) return false;
        Node<K, V>[] update = new Node[MAX_LEVEL];
        Node<K, V> node = findNode(key, update);

        if (node == null || !node.key.equals(key)) return false;

        for (int i = 0; i <= currentLevel; i++) {
            if (update[i].next[i] != node) break;
            update[i].next[i] = node.next[i];
        }

        // Adjust currentLevel if no nodes remain on the highest level
        while (currentLevel > 0 && head.next[currentLevel] == null) {
            currentLevel--;
        }
        size--;
        return true;
    }

    public synchronized int size() {
        return size;
    }

    public synchronized void clear() {
        for (int i = 0; i <= currentLevel; i++) {
            head.next[i] = null;
        }
        size = 0;
        currentLevel = 0;
    }

    @Override
    public synchronized Iterator<Map.Entry<K, V>> iterator() {
        return new Iterator<>() {
            private Node<K, V> current = head.next[0];

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public Map.Entry<K, V> next() {
                if (current == null) throw new NoSuchElementException();
                Node<K, V> ret = current;
                current = current.next[0];
                return ret;
            }
        };
    }

    @Override
    public synchronized String toString() {
        StringBuilder sb = new StringBuilder();
        Node<K, V> node = head.next[0];
        while (node != null) {
            sb.append(node.key).append(": ").append(node.value).append("\n");
            node = node.next[0];
        }
        return sb.toString();
    }

    // Node class adapted for multi-level links
    static class Node<K, V> implements Map.Entry<K, V>, Serializable {
        private static final long serialVersionUID = 1L;

        final K key;
        V value;
        final Node<K, V>[] next;

        @SuppressWarnings("unchecked")
        Node(K key, V value, int level) {
            this.key = key;
            this.value = value;
            this.next = new Node[level];
        }

        @Override
        public K getKey() {
            return key;
        }

        @Override
        public V getValue() {
            return value;
        }

        @Override
        public V setValue(V value) {
            V old = this.value;
            this.value = value;
            return old;
        }

        @Override
        public String toString() {
            return key + "=" + value;
        }
    }
}
