package com.parallel;

import java.util.concurrent.ThreadLocalRandom;

public class ArrayGenerator {

    public static int[] generate(int size, int minInclusive, int maxInclusive) {
        int[] array = new int[size];
        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(minInclusive, maxInclusive + 1);
        }

        return array;
    }
}
