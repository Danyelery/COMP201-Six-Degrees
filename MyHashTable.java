import java.util.Random;

public class MyHashTable<K, V> {
    private static final int DEFAULT_CAPACITY = 17;
    private static final int DEFAULT_PRIME = 109345121;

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

    @SuppressWarnings("unchecked")
    private Entry<K, V>[] createTable(int cap) {
        return (Entry<K, V>[]) new Entry[cap];
    }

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
