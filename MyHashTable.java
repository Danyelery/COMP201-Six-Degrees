import java.util.Random;

// Our own hash table based on Chapter 10 (separate chaining + MAD compression).
// Replaces Java's HashMap and HashSet across the project.
public class MyHashTable<K, V> {
    private static final int DEFAULT_CAPACITY = 17;
    private static final int DEFAULT_PRIME = 109345121;

    // One node in a bucket's linked list.
    private static class Entry<K, V> {
        private K key;
        private V value;
        private Entry<K, V> next;

        private Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private int n = 0;
    private int prime;
    private long scale;
    private long shift;
    private Entry<K, V>[] table;

    public MyHashTable() {
        this(DEFAULT_CAPACITY);
    }

    public MyHashTable(int cap) {
        this(cap, DEFAULT_PRIME);
    }

    // Picks random scale and shift values for the MAD compression formula.
    public MyHashTable(int cap, int p) {
        if (cap <= 0) {
            throw new IllegalArgumentException("Capacity must be positive.");
        }
        if (p <= 1) {
            throw new IllegalArgumentException("Prime factor must be greater than 1.");
        }
        prime = p;
        Random rand = new Random();
        scale = rand.nextInt(prime - 1) + 1;
        shift = rand.nextInt(prime);
        table = createTable(cap);
    }

    // Only place where we cast because Java does not allow new Entry<K, V>[cap].
    @SuppressWarnings("unchecked")
    private Entry<K, V>[] createTable(int cap) {
        return (Entry<K, V>[]) new Entry[cap];
    }

    // Maps a key to a bucket index with MAD compression.
    // Cast to long first so Integer.MIN_VALUE and large products do not overflow.
    private int hashValue(K key) {
        long h = Math.abs((long) key.hashCode());
        return (int) (((h * scale + shift) % prime) % table.length);
    }

    public int size() {
        return n;
    }

    public boolean isEmpty() {
        return n == 0;
    }

    // Walks the chain at table[index] and returns the matching entry, or null.
    private Entry<K, V> findEntry(K key, int index) {
        Entry<K, V> current = table[index];
        while (current != null) {
            if (current.key.equals(key)) {
                return current;
            }
            current = current.next;
        }
        return null;
    }

    public V get(K key) {
        if (key == null) {
            return null;
        }
        Entry<K, V> entry = findEntry(key, hashValue(key));
        return entry == null ? null : entry.value;
    }

    public boolean containsKey(K key) {
        return key != null && findEntry(key, hashValue(key)) != null;
    }

    // Updates the value if the key already exists, otherwise inserts at the head.
    // Grows the table when load factor goes over 0.5 to keep lookups close to O(1).
    public V put(K key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null.");
        }

        int index = hashValue(key);
        Entry<K, V> entry = findEntry(key, index);
        if (entry != null) {
            V oldValue = entry.value;
            entry.value = value;
            return oldValue;
        }

        table[index] = new Entry<>(key, value, table[index]);
        n++;
        if (n > table.length / 2) {
            resize();
        }
        return null;
    }

    // Unlinks the entry with the given key and returns its value, or null if missing.
    public V remove(K key) {
        if (key == null) {
            return null;
        }

        int index = hashValue(key);
        Entry<K, V> current = table[index];
        Entry<K, V> prev = null;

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

    // Collects all keys into a plain array so we avoid using ArrayList.
    public Object[] keys() {
        Object[] result = new Object[n];
        int i = 0;
        for (Entry<K, V> head : table) {
            Entry<K, V> current = head;
            while (current != null) {
                result[i++] = current.key;
                current = current.next;
            }
        }
        return result;
    }

    // Allocates a larger bucket array and re-inserts all existing entries.
    private void resize() {
        Entry<K, V>[] oldTable = table;
        table = createTable(Math.max(3, 2 * oldTable.length - 1));
        n = 0;

        for (Entry<K, V> head : oldTable) {
            Entry<K, V> current = head;
            while (current != null) {
                put(current.key, current.value);
                current = current.next;
            }
        }
    }
}
