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

        rabbit = new Rabbit(9.75, 20, 1);
        Location loc = new Location(5, 5);
        world.setTile(loc, rabbit);
        world.setCurrentLocation(loc);
    }

    @Test
    void maxEnergyReturnsExpectedValue() {
        double expectedValue = 20.25;
        assertEquals(expectedValue, rabbit.maxEnergy());

        Rabbit rabbit2 = new Rabbit(30, 40, 20);
        assertEquals(10, rabbit2.maxEnergy()); // Hit minimum energy
    }

    @Test
    void actingChangesMaxEnergy() {
        assertEquals(20.25, rabbit.maxEnergy());
        rabbit.act(world);
        assertEquals(20, rabbit.maxEnergy());

        Rabbit rabbit2 = new Rabbit(0, 40, 20);
        assertEquals(30, rabbit2.maxEnergy()); // Hit maximum energy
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
        Grass grass = new Grass(2);
        Location loc = world.getLocation(rabbit);
        world.setTile(loc, grass);

        rabbit.performEat(world);

        assertFalse(world.containsNonBlocking(loc));
    }

    @Test
    void eatingChangesEnergyLevel() {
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
    void canDigHoleOnEmptyTile() {
        Location currLocation = world.getCurrentLocation();
        rabbit.digHole(world);
        assertEquals(RabbitHole.class, world.getNonBlocking(currLocation).getClass());
    }

    @Test
    void prioritizesOwnRabbitHoleAtNight() {
        rabbit.digHole(world);
        rabbit.exitRabbitHole(world, world.getCurrentLocation());
        Location tempLoc = new Location(1, 5);
        world.move(rabbit, tempLoc);
        world.setCurrentLocation(tempLoc);

        world.setTile(new Location(1, 6), new RabbitHole());

        world.setNight();

        assertEquals(new Location(1, 5), world.getLocation(rabbit));
        rabbit.act(world);
        assertEquals(new Location(2, 5), world.getLocation(rabbit));
        rabbit.act(world);
        assertEquals(new Location(3, 5), world.getLocation(rabbit));
        rabbit.act(world);
        assertEquals(new Location(4, 5), world.getLocation(rabbit));
    }

    @Test
    void canOnlyBeBoundToOneRabbitHole() {
        assertTrue(rabbit.getCanDigHole());
        rabbit.digHole(world);
        rabbit.exitRabbitHole(world, world.getCurrentLocation());
        Location tempLoc = new Location(1, 5);
        world.move(rabbit, tempLoc);
        world.setCurrentLocation(tempLoc);
        assertFalse(rabbit.getCanDigHole());
    }

    @Test
    void isRemovedFromTheMapOnDeath() {
        Location currLoc = world.getCurrentLocation();
        assertEquals(rabbit, world.getTile(currLoc));
        rabbit.performDeath(world);
        assertFalse(world.contains(rabbit));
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
        assertEquals(1, rabbit.getReproductionCooldown());
        rabbit.reproduceExhaust();
        assertEquals(20, rabbit.getReproductionCooldown());
    }

    @Test
    void canReproduceReturnsExpectedValue() {
        assertFalse(rabbit.getCanReproduce());
        rabbit.act(world);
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
        double oldEnergyLevel = rabbit.energy;
        rabbit.sleep();
        assertTrue(rabbit.energy > oldEnergyLevel);
    }

    @Test
    void getReproductionEnergyRequiredReturnsExpectedValue() {
        assertEquals(4.05, rabbit.getReproductionEnergyRequired());
    }

    @Test
    void getSleepingEnergyRegainValueReturnsExpectedValue() {
        assertEquals(0.2025, rabbit.getSleepingEnergyRegainValue());
    }

    @Test
    void actingChangesGetReproductionEnergyRequired() {
        assertEquals(4.05, rabbit.getReproductionEnergyRequired());
        rabbit.act(world);
        assertEquals(4.0, rabbit.getReproductionEnergyRequired());
    }

    @Test
    void actingChangesGetSleepingEnergyRegainValue() {
        assertEquals(0.2025, rabbit.getSleepingEnergyRegainValue());
        rabbit.act(world);
        assertEquals(0.2, rabbit.getSleepingEnergyRegainValue());
    }
}