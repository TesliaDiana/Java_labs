package task2;

public class ProducerTask implements Runnable {
    private final int producerId;
    private final CircularBuffer<String> targetBuffer;

    public ProducerTask(int producerId, CircularBuffer<String> targetBuffer) {
        this.producerId = producerId;
        this.targetBuffer = targetBuffer;
    }

    @Override
    public void run() {
        int messageNumber = 1;
        try {
            while (!Thread.currentThread().isInterrupted()) {
                String message = "Thread #" + producerId + " generated message #" + messageNumber++;
                targetBuffer.put(message);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
