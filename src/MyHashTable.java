import java.util.Random;

public class MyHashTable<K, V> {
    private static final int DEFAULT_CAPACITY = 17;
    private static final int DEFAULT_PRIME = 109345121;

    private int n = 0;
    private int capacity;
    private int prime;
    private long scale;
    private long shift;
    private Object[] table;

    private class Entry {
        private K key;
        private V value;
        private Entry next;

        private Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

        public MyHashTable() {
        this(DEFAULT_CAPACITY);
    }

        public MyHashTable(int cap) {
        this(cap, DEFAULT_PRIME);
    }

        public MyHashTable(int cap, int p) {
        if (cap <= 0) {
            throw new IllegalArgumentException("Capacity must be positive.");
        }
        if (p <= 1) {
            throw new IllegalArgumentException("Prime factor must be greater than 1.");
        }
        this.prime = p;
        this.capacity = cap;
        Random rand = new Random();
        this.scale = rand.nextInt(prime - 1) + 1;
        this.shift = rand.nextInt(prime);
        createTable();
    }

    private void createTable() {
        table = new Object[capacity];
    }

    private int hashValue(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null.");
        }
        long h = Math.abs((long) key.hashCode());
        return (int) (((h * scale + shift) % prime) % capacity);
    }

        public int size() {
        return n;
    }

        public boolean isEmpty() {
        return n == 0;
    }

        public V get(K key) {
        if (key == null) {
            return null;
        }
        Entry entry = findEntry(key, hashValue(key));
        return entry != null ? entry.value : null;
    }

        public boolean containsKey(K key) {
        if (key == null) {
            return false;
        }
        return findEntry(key, hashValue(key)) != null;
    }

        public V put(K key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null.");
        }
        int index = hashValue(key);
        Entry existing = findEntry(key, index);
        if (existing != null) {
            V oldValue = existing.value;
            existing.value = value;
            return oldValue;
        }

        Entry newEntry = new Entry(key, value);
        @SuppressWarnings("unchecked")
        Entry head = (Entry) table[index];
        newEntry.next = head;
        table[index] = newEntry;
        n++;

        if (n > capacity / 2) {
            resize(Math.max(3, 2 * capacity - 1));
        }
        return null;
    }

        public V remove(K key) {
        if (key == null) {
            return null;
        }
        int index = hashValue(key);
        @SuppressWarnings("unchecked")
        Entry current = (Entry) table[index];
        Entry prev = null;

        while (current != null) {
            if (current.key.equals(key)) {
                if (prev == null) {
                    table[index] = current.next;
                } else {
                    prev.next = current.next;
                }
                n--;
                return current.value;
            }
            prev = current;
            current = current.next;
        }
        return null;
    }

        public Object[] keys() {
        Object[] result = new Object[n];
        int idx = 0;
        for (int i = 0; i < capacity; i++) {
            @SuppressWarnings("unchecked")
            Entry current = (Entry) table[i];
            while (current != null) {
                result[idx++] = current.key;
                current = current.next;
            }
        }
        return result;
    }

    private Entry findEntry(K key, int index) {
        @SuppressWarnings("unchecked")
        Entry current = (Entry) table[index];
        while (current != null) {
            if (current.key.equals(key)) {
                return current;
            }
            current = current.next;
        }
        return null;
    }

    private void resize(int newCap) {
        Object[] oldTable = table;
        int oldCap = capacity;
        capacity = newCap;
        createTable();
        n = 0;

        for (int i = 0; i < oldCap; i++) {
            @SuppressWarnings("unchecked")
            Entry current = (Entry) oldTable[i];
            while (current != null) {
                put(current.key, current.value);
                current = current.next;
            }
        }
    }
}
