package models.structures;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.animals.Wolf;
import models.plants.Fungi;
import models.plants.Grass;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import registry.Registry;
import utils.ThemeReader;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CarcassTest {
    private World world;
    private Carcass carcass;

    @BeforeEach
    void setUp() {
        Program p = new Program(3, 800, 200);
        world = p.getWorld();
        world.setCurrentLocation(new Location(1,1));
    }

    @Test
    void placement() throws IOException {
        ThemeReader reader = new ThemeReader("resources/tema/tema3/week-3/t3-1a.txt");

        Program p = new Program(reader.getWorldSize(), 800, 500);
        world = p.getWorld();

        Registry.load(world, reader.getEntities());

        for(Object object : world.getEntities().keySet()){
            assertNotNull(world.getEntities().get(object));
        }

        assertTrue(2 <= world.getEntities().size() && world.getEntities().size() <= 5);
    }

    @Test
    void slowlySpoilWhenEnergyIsZero() {
        carcass = new Carcass(0);
        world.setTile(new Location(1,1), carcass);

        carcass.slowlySpoil(world);

        assertEquals(0, carcass.getEnergy());
    }

    @Test
    void slowlySpoilWhenEnergyIsPositive() {
        carcass = new Carcass(50);
        world.setTile(new Location(1,1), carcass);

        carcass.slowlySpoil(world);

        assertEquals(45, carcass.getEnergy());
    }

    @Test
    void destroyWhenOffMap() {
        carcass = new Carcass(50);
        world.add(carcass);

        Set<Location> map = new HashSet<>();
        for (int x = 0; x < world.getSize(); x++){
            for (int y = 0; y < world.getSize(); y++){
                map.add(new Location(x,y));
            }
        }

        carcass.destroy(world);

        assertFalse(world.contains(carcass));
        assertTrue(world.getAll(Fungi.class, map).isEmpty());
    }

    @Test
    void destroyWhenOnEmptyTile() {
        carcass = new Carcass(50);
        world.setTile(new Location(1,1), carcass);

        carcass.destroy(world);

        assertFalse(world.contains(carcass));
        assertTrue(world.isTileEmpty(new Location(1,1)) || world.getTile(new Location(1,1)).getClass() == Fungi.class);
    }

    @Test
    void destroyWhenOnNonBlockingTile() {
        carcass = new Carcass(50);
        world.setTile(new Location(1,1), carcass);
        WolfDen wolfDen = new WolfDen();
        world.setTile(new Location(1,1), wolfDen);

        carcass.destroy(world);

        assertFalse(world.contains(carcass));
        assertTrue(world.isTileEmpty(new Location(1,1)) || world.getTile(new Location(1,1)).getClass() == Fungi.class);
    }

    @Test
    void destroyWhenOnNonBlockingDestroyableTile() {
        carcass = new Carcass(50);
        world.setTile(new Location(1,1), carcass);
        Grass grass = new Grass(1);
        world.setTile(new Location(1,1), grass);

        carcass.destroy(world);

        assertFalse(world.contains(carcass));
        assertTrue(world.isTileEmpty(new Location(1,1)) || world.getTile(new Location(1,1)).getClass() == Fungi.class);
    }

    @Test
    void destroyWhenOffMapAndInfected() {
        carcass = new Carcass(50);
        carcass.setInfected();
        world.add(carcass);

        Set<Location> map = new HashSet<>();
        for (int x = 0; x < world.getSize(); x++){
            for (int y = 0; y < world.getSize(); y++){
                map.add(new Location(x,y));
            }
        }

        carcass.destroy(world);

        assertFalse(world.contains(carcass));
        assertTrue(world.getAll(Fungi.class, map).isEmpty());
    }

    @Test
    void destroyWhenOnEmptyTileAndInfected() {
        carcass = new Carcass(50);
        world.setTile(new Location(1,1), carcass);
        carcass.setInfected();

        carcass.destroy(world);

        assertFalse(world.contains(carcass));
        assertSame(Fungi.class, world.getTile(new Location(1, 1)).getClass());
    }

    @Test
    void destroyWhenOnNonBlockingTileAndInfected() {
        carcass = new Carcass(50);
        world.setTile(new Location(1,1), carcass);
        carcass.setInfected();
        WolfDen wolfDen = new WolfDen();
        world.setTile(new Location(1,1), wolfDen);

        carcass.destroy(world);

        assertFalse(world.contains(carcass));
        assertSame(Fungi.class, world.getTile(new Location(1, 1)).getClass());
    }

    @Test
    void destroyWhenOnNonBlockingDestroyableTileAndInfected() {
        carcass = new Carcass(50);
        world.setTile(new Location(1,1), carcass);
        carcass.setInfected();
        Grass grass = new Grass(1);
        world.setTile(new Location(1,1), grass);

        carcass.destroy(world);

        assertFalse(world.contains(carcass));
        assertSame(Fungi.class, world.getTile(new Location(1, 1)).getClass());
    }

    @Test
    void getEnergyValueWhenEnergyIsHigh() {
        carcass = new Carcass(50);
        world.setTile(new Location(1,1), carcass);

        double energyValue = carcass.getEnergyValue();

        assertEquals(50, carcass.getEnergy());
        assertEquals(5, energyValue);
    }

    @Test
    void getEnergyValueWhenEnergyIsLow() {
        carcass = new Carcass(3);
        world.setTile(new Location(1,1), carcass);

        double energyValue = carcass.getEnergyValue();

        assertEquals(3, carcass.getEnergy());
        assertEquals(3, energyValue);
    }

    @Test
    void consumeWhenEnergyIsHigh() {
        carcass = new Carcass(50);
        world.setTile(new Location(1,1), carcass);

        carcass.consume(world);

        assertEquals(45, carcass.getEnergy());
    }

    @Test
    void consumeWhenEnergyIsLow() {
        carcass = new Carcass(3);
        world.setTile(new Location(1,1), carcass);

        carcass.consume(world);

        assertEquals(0, carcass.getEnergy());
    }
}