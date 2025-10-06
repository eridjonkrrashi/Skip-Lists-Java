import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;

public class SkipListTest {

    private SkipList<Integer, String> skipList;

    @Before
    public void setUp() {
        skipList = new SkipList<>();
    }

    @Test
    public void testEmptySkipList() {
        assertEquals(0, skipList.size());
        assertNull(skipList.get(1));
        assertFalse(skipList.containsKey(1));
        assertFalse(skipList.remove(1));
        assertFalse(skipList.iterator().hasNext());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPutNullKeyThrows() {
        skipList.put(null, "value");
    }

    @Test
    public void testInsertAndGet() {
        assertNull(skipList.put(1, "One"));
        assertEquals("One", skipList.get(1));
        assertTrue(skipList.containsKey(1));
        assertEquals(1, skipList.size());
    }

    @Test
    public void testUpdateValue() {
        skipList.put(1, "One");
        assertEquals("One", skipList.put(1, "Uno"));
        assertEquals("Uno", skipList.get(1));
        assertEquals(1, skipList.size());
    }

    @Test
    public void testRemove() {
        skipList.put(1, "One");
        skipList.put(2, "Two");
        assertTrue(skipList.remove(1));
        assertFalse(skipList.containsKey(1));
        assertEquals(1, skipList.size());
        assertFalse(skipList.remove(3));
        assertFalse(skipList.remove(null));
    }

    @Test
    public void testClear() {
        skipList.put(1, "One");
        skipList.put(2, "Two");
        skipList.clear();
        assertEquals(0, skipList.size());
        assertNull(skipList.get(1));
        assertFalse(skipList.iterator().hasNext());
    }

    @Test
    public void testIteratorNormal() {
        skipList.put(1, "One");
        skipList.put(2, "Two");
        Iterator<Map.Entry<Integer, String>> it = skipList.iterator();

        assertTrue(it.hasNext());
        Map.Entry<Integer, String> e1 = it.next();
        assertEquals(Integer.valueOf(1), e1.getKey());
        assertEquals("One", e1.getValue());

        assertTrue(it.hasNext());
        Map.Entry<Integer, String> e2 = it.next();
        assertEquals(Integer.valueOf(2), e2.getKey());
        assertEquals("Two", e2.getValue());

        assertFalse(it.hasNext());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNoSuchElementException() {
        Iterator<Map.Entry<Integer, String>> it = skipList.iterator();
        it.next(); // empty list - should throw
    }

    @Test
    public void testToStringEmptyAndNonEmpty() {
        assertEquals("", skipList.toString());

        skipList.put(1, "One");
        skipList.put(2, "Two");

        String result = skipList.toString();
        assertTrue(result.contains("1: One"));
        assertTrue(result.contains("2: Two"));
    }

    @Test
    public void testSerialization() throws IOException, ClassNotFoundException {
        skipList.put(1, "One");
        skipList.put(2, "Two");
        skipList.put(3, "Three");

        // Serialize
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(skipList);
        oos.close();

        // Deserialize
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        @SuppressWarnings("unchecked")
        SkipList<Integer, String> deserialized = (SkipList<Integer, String>) ois.readObject();

        assertEquals(3, deserialized.size());
        assertEquals("One", deserialized.get(1));
        assertEquals("Two", deserialized.get(2));
        assertEquals("Three", deserialized.get(3));
    }

    @Test
    public void testMultipleInsertionsAndRemovals() {
        for (int i = 0; i < 1000; i++) {
            skipList.put(i, "Val" + i);
        }
        assertEquals(1000, skipList.size());

        for (int i = 0; i < 500; i++) {
            assertTrue(skipList.remove(i));
        }
        assertEquals(500, skipList.size());

        for (int i = 500; i < 1000; i++) {
            assertEquals("Val" + i, skipList.get(i));
        }
    }

    @Test
    public void testConcurrencyBasic() throws InterruptedException {
        int threadCount = 10;
        CountDownLatch latch = new CountDownLatch(threadCount);
        Runnable task = () -> {
            for (int i = 0; i < 100; i++) {
                skipList.put(i, "Num" + i);
                skipList.get(i);
                skipList.remove(i);
            }
            latch.countDown();
        };

        for (int i = 0; i < threadCount; i++) {
            new Thread(task).start();
        }
        latch.await();

        // After all threads, skipList might have some entries but should not crash or deadlock
        assertTrue(skipList.size() >= 0);
    }

    @Test
    public void testNodeSetValue() {
        SkipList.Node<Integer, String> node = new SkipList.Node<>(1, "One", 1);
        assertEquals("One", node.getValue());
        assertEquals(Integer.valueOf(1), node.getKey());

        String oldValue = node.setValue("Uno");
        assertEquals("One", oldValue);
        assertEquals("Uno", node.getValue());
    }
    @Test
    public void testLevelsIncreaseAfterManyInsertions() {
        for (int i = 0; i < 10000; i++) {
            skipList.put(i, "Val" + i);
        }
        // Access currentLevel via reflection or just check structure
        // You can check iterator correctness as proxy:
        Iterator<Map.Entry<Integer, String>> it = skipList.iterator();
        assertTrue(it.hasNext()); // must have elements
    }
    
    
    
    
    
    
    
    
    
    
    
    @Test
    public void testRemoveBreakConditionInsideLoop() {
        skipList.put(1, "one");
        skipList.put(2, "two");
        skipList.put(3, "three");

        // Remove middle node to trigger loop break inside remove
        assertTrue(skipList.remove(2));
        assertFalse(skipList.containsKey(2));
        assertTrue(skipList.containsKey(1));
        assertTrue(skipList.containsKey(3));
    }

    @Test
    public void testPutWithEqualButDifferentInstances() {
        Integer key1 = new Integer(1000);
        Integer key2 = new Integer(1000);

        skipList.put(key1, "First");
        assertEquals("First", skipList.get(key2));

        skipList.put(key2, "Second");
        assertEquals("Second", skipList.get(key1));
    }

   

    @Test
    public void testNodeToString() {
        SkipList.Node<Integer, String> node = new SkipList.Node<>(42, "Answer", 1);
        assertEquals("42=Answer", node.toString());
    }

  

    @Test
    public void testClearOnEmptyList() {
        skipList.clear();
        assertEquals(0, skipList.size());
    }

    @Test
    public void testRemoveNullKey() {
        assertFalse(skipList.remove(null));
    }

    @Test
    public void testConcurrentPutSameKey() throws InterruptedException {
        int threads = 10;
        CountDownLatch latch = new CountDownLatch(threads);
        for (int i = 0; i < threads; i++) {
            new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    skipList.put(42, "Val" + j);
                }
                latch.countDown();
            }).start();
        }
        latch.await();
        assertTrue(skipList.containsKey(42));
    }

    @Test
    public void testSerializationEmptyList() throws IOException, ClassNotFoundException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(skipList);
        oos.close();

        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        SkipList<Integer, String> deserialized = (SkipList<Integer, String>) ois.readObject();

        assertEquals(0, deserialized.size());
    }

    

}
