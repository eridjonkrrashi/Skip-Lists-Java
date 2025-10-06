import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;

public class Main {
    public static void main(String[] args) {
        SkipList<Integer, String> skipList = new SkipList<>();

        System.out.println("=== Test: Empty SkipList ===");
        System.out.println("SkipList contents: " + skipList);
        System.out.println("Get on empty: " + skipList.get(1)); // should be null
        System.out.println("Remove on empty: " + skipList.remove(1)); // should be false

        System.out.println("\n=== Test: Insertion ===");
        skipList.put(1, "One");
        skipList.put(3, "Three");
        skipList.put(5, "Five");
        skipList.put(2, "Two");
        skipList.put(4, "Four");
        System.out.println("After insertion:");
        System.out.println(skipList);

        System.out.println("\n=== Test: Update Value for Existing Key ===");
        skipList.put(3, "Three Updated");
        System.out.println("After updating key 3:");
        System.out.println(skipList);
        System.out.println("Get key 3: " + skipList.get(3)); // Should print "Three Updated"

        System.out.println("\n=== Test: Search Keys ===");
        System.out.println("Get key 3: " + skipList.get(3)); // Present
        System.out.println("Get key 6: " + skipList.get(6)); // Absent

        System.out.println("\n=== Test: Removal ===");
        System.out.println("Remove key 3: " + skipList.remove(3)); // Should be true
        System.out.println("Remove key 6: " + skipList.remove(6)); // Should be false
        System.out.println("SkipList after removals:");
        System.out.println(skipList);

        System.out.println("\n=== Test: Iterator ===");
        Iterator<Map.Entry<Integer, String>> iterator = skipList.iterator();
        System.out.print("Iterating keys and values: ");
        while (iterator.hasNext()) {
            Map.Entry<Integer, String> entry = iterator.next();
            System.out.print("[" + entry.getKey() + ":" + entry.getValue() + "] ");
        }
        System.out.println();

        System.out.println("\n=== Test: Iterator NoSuchElementException ===");
        try {
            iterator.next(); // Should throw NoSuchElementException
        } catch (NoSuchElementException e) {
            System.out.println("Caught expected NoSuchElementException when calling next() after iteration end.");
        }

        System.out.println("\n=== Test: Concurrent Modifications (Thread Safety) ===");
        // Very simple concurrency test: insert/remove concurrently on multiple threads
        Thread inserter = new Thread(() -> {
            for (int i = 10; i < 20; i++) {
                skipList.put(i, "Num" + i);
                System.out.println("Inserted " + i);
                try { Thread.sleep(10); } catch (InterruptedException ignored) {}
            }
        });

        Thread remover = new Thread(() -> {
            for (int i = 10; i < 20; i += 2) {
                boolean removed = skipList.remove(i);
                System.out.println("Removed " + i + ": " + removed);
                try { Thread.sleep(15); } catch (InterruptedException ignored) {}
            }
        });

        inserter.start();
        remover.start();

        try {
            inserter.join();
            remover.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("SkipList after concurrent operations:");
        System.out.println(skipList);

        System.out.println("\n=== Test: Serialization Support ===");
        try {
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(baos);
            oos.writeObject(skipList);
            oos.close();

            byte[] bytes = baos.toByteArray();

            java.io.ByteArrayInputStream bais = new java.io.ByteArrayInputStream(bytes);
            java.io.ObjectInputStream ois = new java.io.ObjectInputStream(bais);
            SkipList<Integer, String> deserializedList = (SkipList<Integer, String>) ois.readObject();
            ois.close();

            System.out.println("Deserialized SkipList contents:");
            System.out.println(deserializedList);
        } catch (Exception e) {
            System.out.println("Serialization test failed with exception:");
            e.printStackTrace();
        }
    }
}
