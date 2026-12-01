package com.parallel;

import java.util.concurrent.ForkJoinPool;

public class Main {

    private static final int ARRAY_SIZE = 1_000_000;
    private static final int MIN_VALUE = 0;
    private static final int MAX_VALUE = 100;

    public static void main(String[] args) {
        int[] array = ArrayGenerator.generate(ARRAY_SIZE, MIN_VALUE, MAX_VALUE);

        ForkJoinPool pool = new ForkJoinPool(); // Створюємо новий пул потоків
        long forkJoinSum;
        long forkJoinTimeMs;

        try {
            long startTime = System.nanoTime();
            ArraySumTask rootTask = new ArraySumTask(array, 0, array.length); // Коренева задача
            forkJoinSum = pool.invoke(rootTask); // Відправляємо в пул
            long endTime = System.nanoTime();
            forkJoinTimeMs = (endTime - startTime) / 1_000_000; // Нано в мілісек
        } finally {
            pool.shutdown();
        }

        long seqStartTime = System.nanoTime();
        long sequentialSum = calculateSequentially(array);
        long seqEndTime = System.nanoTime();
        long seqTimeMs = (seqEndTime - seqStartTime) / 1_000_000;

        System.out.println("Array size: " + ARRAY_SIZE);
        System.out.println("Value range: [" + MIN_VALUE + ", " + MAX_VALUE + "]");
        System.out.println("Available processors: " + Runtime.getRuntime().availableProcessors());
        System.out.println("----------------------------------------");
        System.out.println("ForkJoin sum:   " + forkJoinSum + " (time: " + forkJoinTimeMs + " ms)");
        System.out.println("Sequential sum: " + sequentialSum + " (time: " + seqTimeMs + " ms)");
        System.out.println("----------------------------------------");
        System.out.println("Results match:  " + (forkJoinSum == sequentialSum));
    }

    private static long calculateSequentially(int[] array) {
        long sum = 0;
        for (int value : array) {
            sum += value;
        }
        return sum;
    }
}
