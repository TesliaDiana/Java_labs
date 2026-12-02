package task2;

public class CircularBuffer<T> {
    private final T[] buffer;
    private int head;
    private int tail;

    @SuppressWarnings("unchecked")
    public CircularBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Buffer capacity must be positive.");
        }
        // Allocate capacity + 1 slots so that (head == tail) uniquely represents an empty buffer
        this.buffer = (T[]) new Object[capacity + 1];
        this.head = 0;
        this.tail = 0;
    }

    public synchronized boolean isEmpty() {
        return head == tail;
    }

    public synchronized boolean isFull() {
        return (tail + 1) % buffer.length == head;
    }

    public synchronized void put(T item) throws InterruptedException {
        while (isFull()) {
            wait();
        }
        buffer[tail] = item;
        tail = (tail + 1) % buffer.length;
        notifyAll();
    }

    public synchronized T take() throws InterruptedException {
        while (isEmpty()) {
            wait();
        }
        T item = buffer[head];
        buffer[head] = null; // Help garbage collection
        head = (head + 1) % buffer.length;
        notifyAll();
        return item;
    }
}
