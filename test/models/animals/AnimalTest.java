package models.animals;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.structures.Carcass;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class AnimalTest {
    private World world;

    /*
        As Animal is abstract, we use a class that inherits from Animal
        to test the functionality of the built methods Animal ships
     */
    private Rabbit testAnimal;
    private Bear testBear;

    @BeforeEach
    void setUp() {
        Program program = new Program(10, 800, 800);
        world = program.getWorld();

        testAnimal = new Rabbit();
        Location currLocation = new Location(5, 5);
        world.add(testAnimal);
        world.setCurrentLocation(currLocation);
        world.setTile(currLocation, testAnimal);
    }

    @Test
    void actChangesCoreValuesAsExpected() {
        assertEquals(30, testAnimal.maxEnergy());
        assertEquals(0, testAnimal.getAge());
        assertEquals(30, testAnimal.getEnergy());
        testAnimal.act(world);
        assertEquals(29.75, testAnimal.maxEnergy());
        assertEquals(0.25, testAnimal.getAge());
        assertEquals(29.65, testAnimal.getEnergy());
    }

    @Test
    void performRandomMoveMovesTheAnimalToAFreeSurroundingTile() {
        Set<Location> freeSurroundingTiles = world.getEmptySurroundingTiles();
        testAnimal.performRandomMove(world);
        Location animalNewLocation = world.getLocation(testAnimal);
        assertTrue(freeSurroundingTiles.contains(animalNewLocation));
    }

    @Test
    void performRandomMoveDoesntMoveIfNoAvailableTiles() {
        Location currLocation = world.getLocation(testAnimal);
        world.setTile(new Location(4, 5), new Rabbit());
        world.setTile(new Location(6, 5), new Rabbit());
        world.setTile(new Location(4, 4), new Rabbit());
        world.setTile(new Location(5, 4), new Rabbit());
        world.setTile(new Location(6, 4), new Rabbit());
        world.setTile(new Location(4, 6), new Rabbit());
        world.setTile(new Location(5, 6), new Rabbit());
        world.setTile(new Location(6, 6), new Rabbit());
        testAnimal.performRandomMove(world);
        Location animalNewLocation = world.getLocation(testAnimal);
        assertEquals(currLocation, animalNewLocation);
    }

    @Test
    void performMoveTowardsTargetMovesTheAnimalCloserToTheTarget() {
        Location target = new Location(5, 7);
        testAnimal.performMoveTowardsTarget(world, target);
        Location animalNewLocation = world.getLocation(testAnimal);
        assertEquals(new Location(5, 6), animalNewLocation);
    }

    @Test
    void performMoveTowardsTargetDoesntMoveIfNoAvailableTiles() {
        world.setTile(new Location(4, 5), new Rabbit());
        world.setTile(new Location(6, 5), new Rabbit());
        world.setTile(new Location(4, 4), new Rabbit());
        world.setTile(new Location(5, 4), new Rabbit());
        world.setTile(new Location(6, 4), new Rabbit());
        world.setTile(new Location(4, 6), new Rabbit());
        world.setTile(new Location(5, 6), new Rabbit());
        world.setTile(new Location(6, 6), new Rabbit());

        Location target = new Location(5, 7);
        testAnimal.performMoveTowardsTarget(world, target);

        Location animalNewLocation = world.getLocation(testAnimal);
        assertEquals(new Location(5, 5), animalNewLocation);
    }

    @Test
    void decreaseEnergyDoesntMakeEnergyGoNegative() {
        assertEquals(30, testAnimal.getEnergy());
        testAnimal.decreaseEnergy(40);
        assertEquals(0, testAnimal.getEnergy());
    }

    @Test
    void increaseEnergyDoesntExceedMaxEnergy() {
        assertEquals(30, testAnimal.getEnergy());
        testAnimal.increaseEnergy(40);
        assertEquals(30, testAnimal.getEnergy());
    }

    @Test
    void dieLeavesACarcass() {
        Location currLocation = world.getLocation(testAnimal);
        testAnimal.performDeath(world);
        assertEquals(Carcass.class, world.getTile(currLocation).getClass());
    }

    @Test
    void dieLeavesACarcassWithDifferentEnergy() {
        Location currLocation = new Location(6, 5);
        testBear = new Bear(currLocation);
        world.setCurrentLocation(currLocation);
        world.setTile(currLocation, testBear);

        testAnimal.performDeath(world);
        testBear.performDeath(world);

        Carcass rabbitCarcass = (Carcass) world.getTile(new Location(5,5));
        Carcass bearCarcass = (Carcass) world.getTile(new Location(6,5));

        assertEquals(30, rabbitCarcass.getEnergy());
        assertEquals(100, bearCarcass.getEnergy());
    }

    @Test
    void sameSpeciesNearbyReturnsExpectedValueWithRadius() {
        Location currLocation = world.getLocation(testAnimal);
        Rabbit dummyAnimal2 = new Rabbit();
        Rabbit dummyAnimal3 = new Rabbit();
        Wolf dummyWolf = new Wolf();

        world.add(dummyAnimal2);
        world.setTile(new Location(5, 6), dummyAnimal2);

        world.add(dummyAnimal3);
        world.setTile(new Location(7, 5), dummyAnimal3);

        world.add(dummyWolf);
        world.setTile(new Location(5, 4), dummyWolf);

        Set<Animal> nearbyDummies = testAnimal.sameSpeciesNearby(world, currLocation, 1);
        assertEquals(1, nearbyDummies.size());
    }

    @Test
    void differentSpeciesNearbyReturnsExpectedValue() {
        Location currLocation = world.getLocation(testAnimal);
        Rabbit dummyAnimal2 = new Rabbit();
        Wolf dummyWolf1 = new Wolf();
        Wolf dummyWolf2 = new Wolf();
        Wolf dummyWolf3 = new Wolf();
        Wolf dummyWolf4 = new Wolf();

        world.add(dummyAnimal2);
        world.setTile(new Location(5, 6), dummyAnimal2);

        world.add(dummyWolf1);
        world.setTile(new Location(5, 4), dummyWolf1);

        world.add(dummyWolf2);
        world.setTile(new Location(4, 6), dummyWolf2);

        world.add(dummyWolf3);
        world.setTile(new Location(4, 5), dummyWolf3);

        world.add(dummyWolf4);
        world.setTile(new Location(7, 5), dummyWolf4);

        Set<Animal> nearbyDummies = testAnimal.differentSpeciesNearby(world, currLocation);
        assertEquals(3, nearbyDummies.size());
    }

    @Test
    void getAgeReturnsExpectedValue() {
        assertEquals(0, testAnimal.getAge());
        testAnimal.act(world);
        assertEquals(0.25, testAnimal.getAge());
    }

    @Test
    void getEnergyReturnsExpectedValue() {
        assertEquals(30, testAnimal.getEnergy());
        testAnimal.act(world);
        assertEquals(29.65, testAnimal.getEnergy());
    }
}