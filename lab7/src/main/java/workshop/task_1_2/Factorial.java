package workshop.task_1_2;

import java.util.stream.LongStream;

/**
 * Computes factorial in a non-recursive way using LongStream.
 */
public class Factorial {

    public static long factorial(long i) {
        if (i < 0) {
            throw new IllegalArgumentException("Input must be non-negative");
        }

        return LongStream.rangeClosed(1, i)
                .reduce(1L, (a, b) -> a * b);
    }
}
