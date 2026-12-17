// Our own queue. The first item added is the first one removed.
// BFS and bidirectional BFS use it to keep the actors they will visit.

public class MyQueue<T> {

    // Each node stores a value and a reference to the next node.
    private static class Node<T> {
        T value;
        Node<T> next;

        Node(T value) {
            this.value = value;
        }
    }

    private Node<T> front;
    private Node<T> rear;
    private int size;

    // Adds a value to the end of the queue. O(1)
    public void enqueue(T value) {
        Node<T> node = new Node<>(value);

        if (rear == null) {
            // The first node is both the front and the rear.
            front = node;
        } else {
            rear.next = node;
        }

        rear = node;
        size++;
    }

    // Removes and returns the value at the front. O(1)
    public T dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty");
        }

        T value = front.value;
        front = front.next;
        size--;

        // If the last item was removed, the rear must be cleared too.
        if (front == null) {
            rear = null;
        }

        return value;
    }

    // Returns true if the queue is empty.
    public boolean isEmpty() {
        return size == 0;
    }

    // Returns the number of items in the queue.
    public int size() {
        return size;
    }
}
