package utils;

import java.util.Random;

public class NumberUtils {
    /**
     * Randomly determine whether an event can occur based on a percentage chance.
     * @param percentage A lowerbound for a successful chance
     * @return True if the randomized double is less than the lowerbound provided
     * @throws IllegalArgumentException if percentage is outside the 0-100 range
     */
    public static boolean chancePercentage(double percentage) {
        if (percentage < 0 || percentage > 100) throw new IllegalArgumentException("Percentage must be between 0 & 100");
        Random random = new Random();
        return random.nextDouble() < percentage / 100.0;
    }
}
