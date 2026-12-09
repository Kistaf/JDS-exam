package registry;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.animals.*;
import models.plants.Grass;
import models.plants.berries.BerryBush;
import models.structures.Carcass;
import models.structures.RabbitHole;
import models.utils.ThemeReaderEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class RegistryTest {
    private World world;

    @BeforeEach
    void setUp() {
        Program program = new Program(20, 800, 800);
        world = program.getWorld();
    }

    @Test
    void loadLoadsExpectedAmountOfEntities() {
        Location bearPreLocation = new Location(5, 5);
        List<ThemeReaderEntity> entities = new ArrayList<>() {{
            add(new ThemeReaderEntity("rabbit", 1, null, null));
            add(new ThemeReaderEntity("wolf", 2, null, null));
            add(new ThemeReaderEntity("wolf", 3, null, null));
            add(new ThemeReaderEntity("wolf", 1, null, null));
            add(new ThemeReaderEntity("grass", 1, null, null));
            add(new ThemeReaderEntity("burrow", 2, null, null));
            add(new ThemeReaderEntity("carcass", 1, null, "fungi"));
            add(new ThemeReaderEntity("carcass", 1, null, null));
            add(new ThemeReaderEntity("berry", 1, null, null));
            add(new ThemeReaderEntity("bear", 1, bearPreLocation, null));
            add(new ThemeReaderEntity("bear", 1, null, null));
        }};

        Registry.load(world, entities);

        Set<Rabbit> rabbits = CollectionUtils.allEntitiesOfType(world, Rabbit.class);
        Set<Bear> bears = CollectionUtils.allEntitiesOfType(world, Bear.class);
        Set<Carcass> carcasses = CollectionUtils.allEntitiesOfType(world, Carcass.class);
        Set<BerryBush> berryBushes = CollectionUtils.allEntitiesOfType(world, BerryBush.class);
        Set<Grass> grass = CollectionUtils.allEntitiesOfType(world, Grass.class);
        Set<RabbitHole> rabbitHoles = CollectionUtils.allEntitiesOfType(world, RabbitHole.class);

        Set<WolfPack> wolfpacks = world.getEntities().keySet().stream()
                .filter(Wolf.class::isInstance)
                .map(wolf -> ((Wolf) wolf).getBoundPack())
                .collect(Collectors.toSet());

        assertEquals(15, world.getEntities().size());
        assertEquals(3, wolfpacks.size());
        assertEquals(6, wolfpacks.stream().mapToInt(w -> w.getWolfs().size()).sum());
        assertEquals(2, bears.size());
        assertEquals(Bear.class, world.getTile(bearPreLocation).getClass());
        assertEquals(1, rabbits.size());
        assertEquals(2, carcasses.size());
        assertEquals(1, carcasses.stream().filter(Carcass::isInfected).collect(Collectors.toSet()).size());
        assertEquals(1, berryBushes.size());
        assertEquals(1, grass.size());
        assertEquals(2, rabbitHoles.size());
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