package registry;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.utils.ThemeReaderEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RegistryTest {
    private World world;

    @BeforeEach
    void setUp() {
        Program program = new Program(10, 800, 800);
        world = program.getWorld();
    }

    @Test
    void loadLoadsExpectedAmountOfEntities() {
        List<ThemeReaderEntity> entities = new ArrayList<>() {{
            add(new ThemeReaderEntity("rabbit", 5, null, null));
            add(new ThemeReaderEntity("wolf", 2, null, null));
            add(new ThemeReaderEntity("grass", 1, null, null));
        }};

        Registry.load(world, entities);
        assertEquals(8, world.getEntities().size());
    }

    @Test
    void loadCanHandleEmptyListEntries() {
        Registry.load(world, new ArrayList<>());
        assertEquals(0, world.getEntities().size());
    }

    @Test
    void loadThrowsOnInvalidEntries() {
        List<ThemeReaderEntity> entities = new ArrayList<>() {{
            add(new ThemeReaderEntity("invalid-entry-1", 5, null, null));
            add(new ThemeReaderEntity("invalid-entry-2", 2, null, null));
            add(new ThemeReaderEntity("grass", 1, null, null));
        }};
        assertThrows(IllegalArgumentException.class, () -> Registry.load(world, entities));
    }
}