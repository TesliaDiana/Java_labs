package task2;

public class ProducerConsumerRunner {
    private static final int BUFFER_CAPACITY = 10;
    private static final int PRODUCER_COUNT = 5;
    private static final int TRANSLATOR_COUNT = 2;
    private static final int MESSAGES_TO_READ = 100;

    public static void main(String[] args) throws InterruptedException {
        CircularBuffer<String> firstBuffer = new CircularBuffer<>(BUFFER_CAPACITY);
        CircularBuffer<String> secondBuffer = new CircularBuffer<>(BUFFER_CAPACITY);

        // Start 5 producer daemon threads
        for (int i = 1; i <= PRODUCER_COUNT; i++) {
            Thread producerThread = new Thread(new ProducerTask(i, firstBuffer), "Producer-" + i);
            producerThread.setDaemon(true);
            producerThread.start();
        }

        // Start 2 translator daemon threads
        for (int i = 1; i <= TRANSLATOR_COUNT; i++) {
            Thread transferThread = new Thread(
                    new TransferTask(i, firstBuffer, secondBuffer),
                    "Translator-" + i
            );
            transferThread.setDaemon(true);
            transferThread.start();
        }

        // Main thread reads and prints 100 messages from the second buffer
        for (int i = 1; i <= MESSAGES_TO_READ; i++) {
            String message = secondBuffer.take();
            System.out.printf("%3d. %s%n", i, message);
        }

        System.out.println("Main thread finished reading " + MESSAGES_TO_READ + " messages.");
    }
}
