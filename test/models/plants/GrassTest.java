package models.plants;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.animals.Animal;
import models.animals.Rabbit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import registry.Registry;
import utils.CollectionUtils;
import utils.ThemeReader;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GrassTest {
    private World world;
    private Grass grass;
    private Location location;

    @BeforeEach
    void setUp() {
        world = new World(10);
        location = new Location(5, 5);
        grass = new Grass(10);
        world.setTile(location, grass);
        world.setCurrentLocation(location);
    }

    @Test
    void placement() throws IOException {
        ThemeReader reader = new ThemeReader("resources/tema/tema1/week-1/t1-1a.txt");

        Program p = new Program(reader.getWorldSize(), 800, 500);
        world = p.getWorld();

        Registry.load(world, reader.getEntities());

        assertTrue(3 <= world.getEntities().size());

        for(Object object : world.getEntities().keySet()){
            assertNotNull(world.getEntities().get(object));
            assertEquals(Grass.class, object.getClass());
        }
    }

    @Test
    void animalOnSameLocation(){
        Animal testAnimal = new Rabbit();
        world.setTile(location, testAnimal);

        assertSame(grass, world.getNonBlocking(location));
        assertSame(testAnimal, world.getTile(location));
    }

    @Test
    void actWhenDay() {
        world.setDay();
        for (int i = 0; i < 200; i++) grass.act(world);
        assertTrue(CollectionUtils.allEntitiesOfType(world, Grass.class).size() > 1);
    }

    @Test
    void actWhenNight() {
        world.setNight();
        for (int i = 0; i < 200; i++) grass.act(world);
        assertEquals(1, CollectionUtils.allEntitiesOfType(world, Grass.class).size());
    }

    @Test
    void actWhenGrassLimitReached() {
        for (int x = 0; x < 2; x++) {
            for (int y = 0; y < 10; y++) {
                if (x == 1 && y == 9) continue;
                world.setTile(new Location(x, y), new Grass(2));
            }
        }
        for (int i = 0; i < 200; i++) grass.act(world);
        assertEquals(20, CollectionUtils.allEntitiesOfType(world, Grass.class).size());
    }

    @Test
    void spreadWhenNotSurrounded() {
        grass.spread(world);
        assertEquals(2, CollectionUtils.allEntitiesOfType(world, Grass.class).size());
        for (Grass newGrass : CollectionUtils.allEntitiesOfType(world, Grass.class)) {
            if (newGrass == grass) continue;
            assertTrue(world.getSurroundingTiles(location).contains(world.getLocation(newGrass)));
            assertEquals(2, newGrass.getEnergyValue());
        }
    }

    @Test
    void spreadWhenSurroundedByGrass() {
        for (Location tile : world.getSurroundingTiles(location)) {
            world.setTile(tile, new Grass(2));
        }
        grass.spread(world);
        assertEquals(9, CollectionUtils.allEntitiesOfType(world, Grass.class).size());
    }

    @Test
    void spreadWhenSurroundedByRabbits() {
        for (Location tile : world.getSurroundingTiles(location)) {
            world.setTile(tile, new Rabbit());
        }
        grass.spread(world);
        assertEquals(1, CollectionUtils.allEntitiesOfType(world, Grass.class).size());
    }

    @Test
    void consume() {
        grass.consume(world);
        assertFalse(world.contains(grass));
        assertFalse(world.containsNonBlocking(location));
    }

    @Test
    void consumeWhenRabbitOnGrass() {
        Rabbit rabbit = new Rabbit();
        world.setTile(location, rabbit);
        grass.consume(world);
        assertFalse(world.contains(grass));
        assertEquals(rabbit, world.getTile(location));
    }
}
