package models.animals;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.structures.WolfDen;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WolfPackTest {
    private World world;
    private WolfPack wolfPack;
    private Animal prey;

    @BeforeEach
    void setUp() {
        Program program = new Program(10, 800, 200);
        world = program.getWorld();
        wolfPack = new WolfPack();
    }

    @Test
    void checkPrayStatusWhenPreyIsNull() {
        wolfPack.setPrey(null);

        wolfPack.updatePrayStatus(world);

        assertNull(wolfPack.getPrey());
    }

    @Test
    void checkPrayStatusWhenPreyIsOnMap() {
        prey = new Rabbit();
        world.setTile(new Location(1,1), prey);
        wolfPack.setPrey(prey);

        wolfPack.updatePrayStatus(world);

        assertEquals(prey, wolfPack.getPrey());
    }

    @Test
    void checkPrayStatusWhenPreyIsOffMap() {
        prey = new Rabbit();
        world.add(prey);
        wolfPack.setPrey(prey);

        wolfPack.updatePrayStatus(world);

        assertEquals(prey, wolfPack.getPrey());
    }

    @Test
    void checkPrayStatusWhenPreyDoesntExist() {
        prey = new Rabbit();
        wolfPack.setPrey(prey);

        wolfPack.updatePrayStatus(world);

        assertNull(wolfPack.getPrey());
    }

    @Test
    void addWolfWhenNoWolfs() {
        Wolf wolf = new Wolf();

        wolfPack.addWolf(wolf);

        assertEquals(1, wolfPack.getWolfs().size());
        assertEquals(wolfPack, wolf.getBoundPack());
    }

    @Test
    void addWolfWhenOneWolf() {
        Wolf wolf = new Wolf();
        Wolf wolf2 = new Wolf();

        wolfPack.addWolf(wolf);
        wolfPack.addWolf(wolf2);

        assertEquals(2, wolfPack.getWolfs().size());
        assertEquals(wolfPack, wolf2.getBoundPack());
        assertEquals(wolf.getBoundPack(), wolf2.getBoundPack());
    }

    @Test
    void addWolfWhenTwoWolfs() {
        Wolf wolf = new Wolf();
        Wolf wolf2 = new Wolf();
        Wolf wolf3 = new Wolf();

        wolfPack.addWolf(wolf);
        wolfPack.addWolf(wolf2);
        wolfPack.addWolf(wolf3);

        assertEquals(3, wolfPack.getWolfs().size());
        assertEquals(wolfPack, wolf3.getBoundPack());
        assertEquals(wolf.getBoundPack(), wolf3.getBoundPack());
        assertEquals(wolf2.getBoundPack(), wolf3.getBoundPack());
    }

    @Test
    void removeWolfWhenNoWolfs() {
        Wolf wolf = new Wolf();

        String message = null;
        try {
            wolfPack.removeWolf(wolf);
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
        }

        assertEquals("Cannot remove wolf as it is not a part of this wolfpack", message);
        assertTrue(wolfPack.getWolfs().isEmpty());

    }

    @Test
    void removeWolfWhenOneWolf() {
        Wolf wolf = new Wolf();
        wolfPack.addWolf(wolf);

        wolfPack.removeWolf(wolf);

        assertTrue(wolfPack.getWolfs().isEmpty());
        assertFalse(wolfPack.getWolfs().contains(wolf));
    }

    @Test
    void removeWolfWhenTwoWolfs() {
        Wolf wolf = new Wolf();
        Wolf wolf2 = new Wolf();
        wolfPack.addWolf(wolf);
        wolfPack.addWolf(wolf2);

        wolfPack.removeWolf(wolf);

        assertFalse(wolfPack.getWolfs().isEmpty());
        assertFalse(wolfPack.getWolfs().contains(wolf));
        assertTrue(wolfPack.getWolfs().contains(wolf2));
        assertEquals(1, wolfPack.getWolfs().size());
    }

    @Test
    void getWolfsWhenEmpty() {
        List<Wolf> wolfList = wolfPack.getWolfs();

        assertTrue(wolfList.isEmpty());
    }

    @Test
    void getWolfsWhenContainsOne() {
        Wolf wolf = new Wolf();
        wolfPack.addWolf(wolf);

        List<Wolf> wolfList = wolfPack.getWolfs();

        assertFalse(wolfList.isEmpty());
        assertEquals(1, wolfList.size());
    }

    @Test
    void getWolfsWhenContainsTwo() {
        Wolf wolf = new Wolf();
        Wolf wolf2 = new Wolf();
        wolfPack.addWolf(wolf);
        wolfPack.addWolf(wolf2);
        List<Wolf> wolfList = wolfPack.getWolfs();

        assertFalse(wolfList.isEmpty());
        assertEquals(2, wolfList.size());
    }

    @Test
    void getWolfDenWhenNull() {
        WolfDen wolfDen = wolfPack.getWolfDen();

        assertNull(wolfDen);
    }

    @Test
    void getWolfDenWhenNotNull() {
        WolfDen wolfDen = new WolfDen();
        wolfPack.setWolfDen(wolfDen);

        WolfDen wolfDen2 = wolfPack.getWolfDen();

        assertNotNull(wolfDen2);
        assertEquals(wolfDen, wolfDen2);
    }

    @Test
    void setWolfDenToNull() {
        wolfPack.setWolfDen(null);

        assertNull(wolfPack.getWolfDen());
    }

    @Test
    void setWolfDenToNotNull() {
        WolfDen wolfDen = new WolfDen();

        wolfPack.setWolfDen(wolfDen);

        assertNotNull(wolfPack.getWolfDen());
        assertEquals(wolfDen, wolfPack.getWolfDen());
    }

    @Test
    void getPreyWhenNull() {
        Animal prey = wolfPack.getPrey();

        assertNull(prey);
    }

    @Test
    void getPreyWhenNotNull() {
        Animal prey = new Rabbit();
        wolfPack.setPrey(prey);

        Animal prey2 = wolfPack.getPrey();

        assertNotNull(prey2);
        assertEquals(prey, prey2);
    }

    @Test
    void setPreyToNull() {
        wolfPack.setPrey(null);

        assertNull(wolfPack.getPrey());
    }

    @Test
    void setPreyToNotNull() {
        Animal prey = new Rabbit();
        wolfPack.setPrey(prey);

        assertNotNull(wolfPack.getPrey());
        assertEquals(prey, wolfPack.getPrey());
    }
}