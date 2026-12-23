// Our own stack. The last item added is the first one removed.
// DFS uses it to keep the actors it will visit.

public class MyStack {

    private int[] items;
    private int size;

    // Creates an empty stack with a capacity of 16.
    public MyStack() {
        items = new int[16];
        size = 0;
    }

    // Creates an empty stack with the given capacity.
    public MyStack(int capacity) {
        if (capacity <= 0) {
            capacity = 1;
        }

        items = new int[capacity];
        size = 0;
    }

    // Adds a value to the top. Doubles the array size if it is full.
    public void push(int value) {
        if (size == items.length) {

            int[] bigger = new int[items.length * 2];

            for (int i = 0; i < size; i++) {
                bigger[i] = items[i];
            }

            items = bigger;
        }

        items[size] = value;
        size++;
    }

    // Removes and returns the top value.
    public int pop() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack is empty");
        }

        size--;
        return items[size];
    }

    // Returns the top value without removing it.
    public int peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack is empty");
        }

        return items[size - 1];
    }

    // Returns true if the stack is empty.
    public boolean isEmpty() {
        return size == 0;
    }
}
