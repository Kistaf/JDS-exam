package utils;

import itumulator.world.Location;
import models.utils.ThemeReaderEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ThemeReaderTest {
    private ThemeReader themeReader;

    @BeforeEach
    void setUp() throws IOException {
        themeReader = new ThemeReader("resources/tema/tema1/week-1/t1-1a.txt");
    }

    @Test
    void parseEntityCorrectlyHandlesNonVariantEntity() {
        ThemeReaderEntity parsed = themeReader.parseEntity("rabbit 1", new Random());
        assertEquals("rabbit", parsed.getName());
    }

    @Test
    void parseEntityCorrectlyHandlesVariantEntity() {
        ThemeReaderEntity parsed1 = themeReader.parseEntity("rabbit cordyceps 1", new Random());
        ThemeReaderEntity parsed2 = themeReader.parseEntity("fungi carcass 1", new Random());
        assertEquals("cordyceps", parsed1.getVariant());
        assertEquals("fungi", parsed2.getVariant());
    }

    @Test
    void parseEntityThrowsOnIncorrectLine() {
        assertThrows(IllegalArgumentException.class,
                () -> themeReader.parseEntity("test1 test2 test3 test4 test5", new Random()));

        assertThrows(IllegalArgumentException.class,
                () -> themeReader.parseEntity("test1 test5", new Random()));
    }

    @Test
    void parseCountCorrectlyHandlesSingleCounts() {
        int parsed = themeReader.parseCount("5", new Random());
        assertEquals(5, parsed);
    }

    @Test
    void parseCountCorrectlyHandlesRangeCounts() {
        int parsed = themeReader.parseCount("3-8", new Random());
        assertTrue(8 >= parsed && parsed >= 3);
    }

    @Test
    void parseLocationCorrectlyHandlesLocationString() {
        Location parsed = themeReader.parseLocation("(2,2)");
        assertEquals(new Location(2, 2), parsed);
    }

    @Test
    void parseLocationCorrectlyThrowsOnInvalidLocationString() {
        assertThrows(IllegalArgumentException.class, () -> themeReader.parseLocation("test123"));
        assertDoesNotThrow(() -> themeReader.parseLocation("(2,2)"));
    }

    @Test
    void getWorldSizeReturnsExpectedValue() {
        assertEquals(5, themeReader.getWorldSize());
    }

    @Test
    void getEntitiesReturnsExpectedSize() {
        assertEquals(1, themeReader.getEntities().size());
    }
}