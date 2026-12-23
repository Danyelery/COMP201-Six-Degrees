// Our own binary min-heap. The smallest item is always at the top.
// HollywoodAnalysis uses it to rank the actors.
// The children of index i are at 2i + 1 and 2i + 2.

public class MyBinaryHeap<T extends Comparable<T>> {

    private T[] items;
    private int size;

    public MyBinaryHeap() {
        items = createArray(16);
    }

    @SuppressWarnings("unchecked")
    private T[] createArray(int capacity) {
        return (T[]) new Comparable[capacity];
    }

    // Adds an item at the end and moves it up to its place. O(log n)
    public void insert(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }

        if (size == items.length) {
            T[] bigger = createArray(items.length * 2);
            for (int i = 0; i < size; i++) {
                bigger[i] = items[i];
            }
            items = bigger;
        }

        items[size] = item;
        moveUp(size);
        size++;
    }

    // Removes and returns the smallest item. O(log n)
    public T removeMin() {
        if (isEmpty()) {
            throw new IllegalStateException("Heap is empty");
        }

        T min = items[0];
        size--;

        // The last item takes the empty place at the top and moves down.
        items[0] = items[size];
        items[size] = null;
        moveDown(0);

        return min;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    private void moveUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (items[i].compareTo(items[parent]) >= 0) {
                return;
            }
            swap(i, parent);
            i = parent;
        }
    }

    private void moveDown(int i) {
        while (2 * i + 1 < size) {
            int smaller = 2 * i + 1;
            int right = smaller + 1;

            if (right < size && items[right].compareTo(items[smaller]) < 0) {
                smaller = right;
            }
            if (items[i].compareTo(items[smaller]) <= 0) {
                return;
            }
            swap(i, smaller);
            i = smaller;
        }
    }

    private void swap(int a, int b) {
        T temp = items[a];
        items[a] = items[b];
        items[b] = temp;
    }
}
