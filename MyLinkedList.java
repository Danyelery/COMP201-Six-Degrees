import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyLinkedList<T> implements Iterable<T> {

    // Each node stores a value and a reference to the next node
    private static class Node<T> {
        T val;
        Node<T> next;

        Node(T val) {
            this.val = val;
            this.next = null;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size = 0;

    // Compare two values safely, including null values
    private boolean areEqual(Object a, Object b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }

    public int size() {
        return size;
    }

    public void add(T item) {

        Node<T> newNode = new Node<>(item);

        // The first node becomes both head and tail
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            // Connect the new node and update the tail
            tail.next = newNode;
            tail = newNode;
        }

        size++;
    }

    public boolean contains(T target) {

        Node<T> curr = head;

        // Traverse the list until the target is found
        while (curr != null) {
            if (areEqual(curr.val, target)) {
                return true;
            }
            curr = curr.next;
        }

        return false;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public Iterator<T> iterator() {

        return new Iterator<T>() {

            private Node<T> itCurr = head;

            public boolean hasNext() {
                return itCurr != null;
            }

            public T next() {

                if (!hasNext()) {
                    throw new NoSuchElementException();
                }

                // Save the current value before moving to the next node
                T result = itCurr.val;
                itCurr = itCurr.next;

                return result;
            }
        };
    }
}