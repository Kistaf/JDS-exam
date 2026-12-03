package utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NumberUtilsTest {

    @Test
    void chancePercentageReturnsFalseAtZeroPercent() {
        assertFalse(NumberUtils.chancePercentage(0));
    }

    @Test
    void chancePercentageReturnsTrueAtHundredPercent() {
        assertTrue(NumberUtils.chancePercentage(100));
    }
}