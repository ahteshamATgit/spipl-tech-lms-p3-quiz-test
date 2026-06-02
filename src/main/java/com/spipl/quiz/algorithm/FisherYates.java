package com.spipl.quiz.algorithm;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FisherYates {
    private final Random random;

    public FisherYates() {
        this.random = new Random();
    }

    public <T> List<T> pickRandomItems(List<T> source, int count) {
        List<T> copy = new ArrayList<>(source);
        shuffle(copy);

        int limit = Math.min(count, copy.size());
        List<T> picked = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            picked.add(copy.get(i));
        }
        return picked;
    }

    public <T> void shuffle(List<T> items) {
        for (int i = items.size() - 1; i > 0; i--) {
            int randomIndex = random.nextInt(i + 1);
            T temp = items.get(i);
            items.set(i, items.get(randomIndex));
            items.set(randomIndex, temp);
        }
    }
}
