package models.plants;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.structures.Carcass;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FungiTest {
    private World world;
    private Fungi fungi;

    @BeforeEach
    void setUp() {
        Program p = new Program(7, 800, 200);
        world = p.getWorld();
        world.setCurrentLocation(new Location(3,3));

    }

    @Test
    void startingEnergyBasedOnCarcassEnergy(){
        Carcass carcass0 = new Carcass(50);
        Carcass carcass1 = new Carcass(100);
        carcass0.setInfected();
        carcass1.setInfected();
        world.setTile(new Location(0,0), carcass0);
        world.setTile(new Location(1,0), carcass1);
        carcass0.destroy(world);
        carcass1.destroy(world);
        Fungi fungi0 = (Fungi) world.getTile(new Location(0,0));
        Fungi fungi1 = (Fungi) world.getTile(new Location(1,0));

        assertEquals(40, fungi0.getEnergy());
        assertEquals(80, fungi1.getEnergy());
    }

    @Test
    void decreaseEnergyWhenNoCarcassesNearby() {
        fungi = new Fungi(50);
        world.setTile(world.getCurrentLocation(), fungi);

        fungi.decreaseEnergy(world);

        assertEquals(39, fungi.getEnergy());
    }

    @Test
    void decreaseEnergyWhenCarcassesNearby() {
        fungi = new Fungi(50);
        world.setTile(world.getCurrentLocation(), fungi);
        world.setTile(new Location(0,0), new Carcass(50));

        fungi.decreaseEnergy(world);

        assertEquals(39.67, fungi.getEnergy());
    }

    @Test
    void decreaseEnergyToZero() {
        fungi = new Fungi(10);
        world.setTile(world.getCurrentLocation(), fungi);

        for (int i = 0; i < 8; i++){
            fungi.decreaseEnergy(world);
        }

        assertEquals(0, fungi.getEnergy());
    }

    @Test
    void decreaseEnergyToUnderZero() {
        fungi = new Fungi(10);
        world.setTile(world.getCurrentLocation(), fungi);

        for (int i = 0; i < 9; i++){
            fungi.decreaseEnergy(world);
        }

        assertEquals(0, fungi.getEnergy());
        assertFalse(world.contains(fungi));
    }

    @Test
    void infectWhenNoCarcassesNearby() {
        fungi = new Fungi(10);
        world.setTile(world.getCurrentLocation(), fungi);
        Set<Location> map = new HashSet<>();
        for (int x = 0; x < world.getSize(); x++){
            for (int y = 0; y < world.getSize(); y++){
                map.add(new Location(x,y));
            }
        }

        fungi.infect(world);

        assertTrue(world.getAll(Carcass.class, map).isEmpty());
    }

    @Test
    void infectWhenOneCarcassNearby() {
        fungi = new Fungi(10);
        world.setTile(world.getCurrentLocation(), fungi);
        Carcass carcass = new Carcass(50);
        world.setTile(new Location(0,0), carcass);

        Set<Location> map = new HashSet<>();
        for (int x = 0; x < world.getSize(); x++){
            for (int y = 0; y < world.getSize(); y++){
                map.add(new Location(x,y));
            }
        }

        for (int i = 0; i < 1000000; i++){
            fungi.infect(world);
        }

        assertEquals(1, world.getAll(Carcass.class, map).size());
        assertTrue(carcass.isInfected());
    }

    @Test
    void infectWhenTwoCarcassNearby() {
        fungi = new Fungi(10);
        world.setTile(world.getCurrentLocation(), fungi);
        Carcass carcass1 = new Carcass(50);
        world.setTile(new Location(0,0), carcass1);
        Carcass carcass2 = new Carcass(50);
        world.setTile(new Location(6,6), carcass2);

        Set<Location> map = new HashSet<>();
        for (int x = 0; x < world.getSize(); x++){
            for (int y = 0; y < world.getSize(); y++){
                map.add(new Location(x,y));
            }
        }

        for (int i = 0; i < 1000000; i++){
            fungi.infect(world);
        }

        assertEquals(2, world.getAll(Carcass.class, map).size());
        assertTrue(carcass1.isInfected());
        assertTrue(carcass2.isInfected());
    }
}