package task2;

public class TransferTask implements Runnable {
    private final int translatorId;
    private final CircularBuffer<String> sourceBuffer;
    private final CircularBuffer<String> destinationBuffer;

    public TransferTask(
            int translatorId,
            CircularBuffer<String> sourceBuffer,
            CircularBuffer<String> destinationBuffer
    ) {
        this.translatorId = translatorId;
        this.sourceBuffer = sourceBuffer;
        this.destinationBuffer = destinationBuffer;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                String originalMessage = sourceBuffer.take();
                String transferredMessage = "Thread #" + translatorId
                        + " transferred message: [" + originalMessage + "]";
                destinationBuffer.put(transferredMessage);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
