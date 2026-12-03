package models.animals;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.plants.Grass;
import models.structures.RabbitHole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RabbitTest {
    private World world;
    private Rabbit rabbit;

    @BeforeEach
    void setUp() {
        Program p = new Program(10, 800, 200);
        world = p.getWorld();

        rabbit = new Rabbit();
        world.setTile(new Location(1, 1), rabbit);
    }

    @Test
    void getEnergyReturnsExpectedValue() {
        assertEquals(30, rabbit.getEnergy());
    }

    @Test
    void maxEnergyReturnsExpectedValue() {
        int expectedValue = 30;
        assertEquals(expectedValue, rabbit.maxEnergy());
    }

    @Test
    void actingChangesMaxEnergy() {
        assertEquals(30, rabbit.maxEnergy());
        rabbit.act(world);
        assertEquals(29.75, rabbit.maxEnergy());
    }

    @Test
    void actingDoesNotChangeMaxAge() {
        assertEquals(50, rabbit.maxAge());
        rabbit.act(world);
        assertEquals(50, rabbit.maxAge());
    }

    @Test
    void actingDoesNotChangeAdultAge() {
        assertEquals(10, rabbit.adultAge());
        rabbit.act(world);
        assertEquals(10, rabbit.adultAge());
    }

    @Test
    void canEatGrass() {
        for (int i = 0; i < 10; i++) { // make the rabbit hungry
            rabbit.act(world);
        }

        Grass grass = new Grass(2);
        Location loc = world.getLocation(rabbit);
        world.setTile(loc, grass);

        rabbit.performEat(world);

        assertFalse(world.containsNonBlocking(loc));
    }

    @Test
    void eatingChangesEnergyLevel() {
        for (int i = 0; i < 10; i++) { // make the rabbit hungry
            rabbit.act(world);
        }

        Grass grass = new Grass(2);
        Location loc = world.getLocation(rabbit);
        world.setTile(loc, grass);

        double oldEnergyLevel = rabbit.energy;
        rabbit.performEat(world);
        assertNotSame(oldEnergyLevel, rabbit.energy);
    }

    @Test
    void diggingHoleOnGrassDoesNotError() {
        Grass grass = new Grass(2);
        Location rabbitLoc = world.getLocation(rabbit);
        world.setTile(rabbitLoc, grass);
        assertDoesNotThrow(() -> rabbit.digHole(world));
    }

    @Test
    void canDigHoleOnGrass() {
        Grass grass = new Grass(2);
        Location rabbitLoc = world.getLocation(rabbit);
        world.setTile(rabbitLoc, grass);
        rabbit.digHole(world);
        assertEquals(RabbitHole.class, world.getNonBlocking(rabbitLoc).getClass());
    }

    @Test
    void canEnterRabbitHole() {
        RabbitHole hole = new RabbitHole();
        Location rabbitLoc = world.getLocation(rabbit);
        world.setTile(rabbitLoc, hole);

        assertTrue(world.isOnTile(rabbit));
        rabbit.enterRabbitHole(world, hole);
        assertFalse(world.isOnTile(rabbit));
    }

    @Test
    void canExitRabbitHole() {
        RabbitHole hole = new RabbitHole();
        Location loc = world.getLocation(rabbit);
        world.remove(rabbit);
        hole.add(rabbit);
        world.setTile(loc, hole);

        assertFalse(world.isOnTile(rabbit));
        rabbit.exitRabbitHole(world, loc);
        assertTrue(world.isOnTile(rabbit));
    }

    @Test
    void reproduceExhaustLowersEnergyLevel() {
        double oldEnergyLevel = rabbit.energy;
        rabbit.reproduceExhaust();
        assertTrue(oldEnergyLevel > rabbit.energy);
    }

    @Test
    void reproducingResetsTheReproductionCooldown() {
        for (int i = 0; i < 30; i++) { // make the rabbit hungry
            rabbit.act(world);
        }

        assertEquals(0, rabbit.getReproductionCooldown());
        rabbit.reproduceExhaust();
        assertEquals(30, rabbit.getReproductionCooldown());
    }

    @Test
    void canReproduceReturnsExpectedValue() {
        assertFalse(rabbit.getCanReproduce());
        for (int i = 0; i < 30; i++) { // wait for cooldown
            rabbit.act(world);
        }
        assertTrue(rabbit.getCanReproduce());
    }

    @Test
    void isStandingOnRabbitHoleReturnsExpectedValue() {
        boolean value = rabbit.isStandingOnRabbitHole(world);
        assertFalse(value);
        RabbitHole hole = new RabbitHole();
        Location loc = world.getLocation(rabbit);
        world.setTile(loc, hole);
        value = rabbit.isStandingOnRabbitHole(world);
        assertTrue(value);
    }

    @Test
    void sleepingIncreasesEnergyLevel() {
        for (int i = 0; i < 10; i++) { // make the rabbit hungry
            rabbit.act(world);
        }
        double oldEnergyLevel = rabbit.energy;
        rabbit.sleep();
        assertTrue(rabbit.energy > oldEnergyLevel);
    }

    @Test
    void getReproductionEnergyRequiredReturnsExpectedValue() {
        assertEquals(6, rabbit.getReproductionEnergyRequired());
    }

    @Test
    void getSleepingEnergyRegainValueReturnsExpectedValue() {
        assertEquals(0.3, rabbit.getSleepingEnergyRegainValue());
    }

    @Test
    void actingChangesGetReproductionEnergyRequired() {
        assertEquals(6, rabbit.getReproductionEnergyRequired());
        rabbit.act(world);
        assertEquals(5.95, rabbit.getReproductionEnergyRequired());
    }

    @Test
    void actingChangesGetSleepingEnergyRegainValue() {
        assertEquals(0.3, rabbit.getSleepingEnergyRegainValue());
        rabbit.act(world);
        assertEquals(0.2975, rabbit.getSleepingEnergyRegainValue());
    }
}