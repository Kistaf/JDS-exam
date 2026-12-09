package models.animals;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.plants.berries.BlueberryBush;
import models.plants.berries.RaspberryBush;
import models.structures.Carcass;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import registry.Registry;
import utils.ThemeReader;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BearTest {
    private World world;
    private Bear bear;
    private Location center;

    @BeforeEach
    void setUp() {
        world = new World(15);
        center = new Location(5, 5);
        bear = new Bear(center);
        world.setTile(center, bear);
        world.setCurrentLocation(center);
    }

    @Test
    void placement() throws IOException {
        ThemeReader reader = new ThemeReader("resources/tema/tema2/week-2/t2-4a.txt");

        Program p = new Program(reader.getWorldSize(), 800, 500);
        world = p.getWorld();

        Registry.load(world, reader.getEntities());

        Set<Location> map = new HashSet<>();
        for (int x = 0; x < world.getSize(); x++){
            for (int y = 0; y < world.getSize(); y++){
                map.add(new Location(x,y));
            }
        }

        List<Bear> bearList = world.getAll(Bear.class, map).stream().toList();

        assertEquals(1, bearList.size());
    }

    @Test
    void constructorSetsInitialValues() {
        assertEquals(85, bear.energy);
        assertEquals(0, bear.age);
        Bear otherBear = new Bear();
        assertEquals(85, otherBear.energy);
        assertEquals(0, otherBear.age);
    }

    @Test
    void performDayTasksWhenBearOffMap() {
        world.remove(bear);
        bear.performDayTasks(world);
        assertFalse(world.isOnTile(bear));
        assertEquals(85, bear.energy);
    }

    @Test
    void performDayTasksWhenNoFoodNearby() {
        bear.performDayTasks(world);
        assertTrue(world.getSurroundingTiles(center).contains(world.getLocation(bear)));
    }

    @Test
    void performDayTasksWhenSurrounded() {
        for (Location location : world.getSurroundingTiles(center)) {
            world.setTile(location, new Bear());
        }
        bear.performDayTasks(world);
        assertEquals(center, world.getLocation(bear));
    }

    @Test
    void performDayTasksWhenOutsideTerritory() {
        world.move(bear, new Location(10, 5));
        bear.performDayTasks(world);
        assertEquals(9, world.getLocation(bear).getX());
    }

    @Test
    void performDayTasksWhenRabbitNearby() {
        Rabbit rabbit = new Rabbit();
        rabbit.energy = 20;
        world.setTile(new Location(5, 6), rabbit);
        bear.energy = 50;
        bear.performDayTasks(world);
        assertFalse(world.contains(rabbit));
        assertTrue(world.getTile(new Location(5, 6)) instanceof Carcass);
        assertEquals(55, bear.energy);
    }

    @Test
    void performDayTasksWhenWolfNearby() {
        Wolf wolf = new Wolf(new WolfPack());
        wolf.energy = 60;
        world.setTile(new Location(5, 6), wolf);
        bear.performDayTasks(world);
        assertEquals(30, wolf.energy);
        assertEquals(center, world.getLocation(bear));
    }

    @Test
    void performDayTasksWhenPreyIsFarAway() {
        Rabbit rabbit = new Rabbit();
        Location preyLocation = new Location(8, 8);
        world.setTile(preyLocation, rabbit);
        bear.performDayTasks(world);
        assertEquals(new Location(6, 6), world.getLocation(bear));
    }

    @Test
    void performDayTasksWhenMultiplePreyNearby() {
        Wolf near = new Wolf(new WolfPack());
        Wolf far = new Wolf(new WolfPack());
        near.energy = 60;
        far.energy = 60;
        world.setTile(new Location(5, 6), near);
        world.setTile(new Location(8, 5), far);
        bear.performDayTasks(world);
        assertEquals(30, near.energy);
        assertEquals(60, far.energy);
    }

    @Test
    void performDayTasksWhenOtherBearNearby() {
        Bear otherBear = new Bear();
        world.setTile(new Location(5, 6), otherBear);
        bear.performDayTasks(world);
        assertEquals(85, otherBear.energy);
    }

    @Test
    void performDayTasksWhenPreyOutsideTerritory() {
        world.move(bear, new Location(9, 5));
        Wolf wolf = new Wolf(new WolfPack());
        wolf.energy = 60;
        world.setTile(new Location(10, 5), wolf);
        bear.performDayTasks(world);
        assertEquals(60, wolf.energy);
    }

    @Test
    void performDayTasksWhenCarcassIsFarAway() {
        world.setTile(new Location(8, 8), new Carcass(50));
        bear.performDayTasks(world);
        assertEquals(new Location(6, 6), world.getLocation(bear));
    }

    @Test
    void performDayTasksWhenRipeBushIsFarAway() {
        BlueberryBush bush = new BlueberryBush(3);
        world.setTile(new Location(8, 8), bush);
        for (int i = 0; i < 21; i++) bush.act(world);
        bear.performDayTasks(world);
        assertEquals(new Location(6, 6), world.getLocation(bear));
    }

    @Test
    void performDayTasksWhenCarcassNearby() {
        Carcass carcass = new Carcass(50);
        world.setTile(new Location(5, 6), carcass);
        bear.performDayTasks(world);
        assertEquals(90, bear.energy);
        assertEquals(center, world.getLocation(bear));
    }

    @Test
    void performDayTasksWhenRipeBushNearby() {
        BlueberryBush bush = new BlueberryBush(3);
        world.setTile(new Location(5, 6), bush);
        for (int i = 0; i < 21; i++) bush.act(world);
        bear.performDayTasks(world);
        assertEquals(88, bear.energy);
        assertFalse(bush.isRipe());
    }

    @Test
    void performDayTasksWhenMovingAlongTerritoryBorder() {
        world.move(bear, new Location(9, 5));
        world.setTile(new Location(9, 8), new Rabbit());
        bear.performDayTasks(world);
        Location newLocation = world.getLocation(bear);
        assertTrue(newLocation.getX() <= 9);
        assertEquals(6, newLocation.getY());
    }

    @Test
    void performDayTasksWhenPathToPreyIsBlocked() {
        for (Location location : world.getSurroundingTiles(center)) {
            world.setTile(location, new Bear());
        }
        world.setTile(new Location(8, 8), new Rabbit());
        bear.performDayTasks(world);
        assertEquals(center, world.getLocation(bear));
    }

    @Test
    void performNightTasksWhenInsideTerritory() {
        bear.energy = 50;
        bear.performNightTasks(world);
        assertEquals(51, bear.energy);
        assertEquals(center, world.getLocation(bear));
    }

    @Test
    void performNightTasksWhenEnergyIsFull() {
        bear.energy = 100;
        bear.performNightTasks(world);
        assertEquals(100, bear.energy);
    }

    @Test
    void performNightTasksWhenOutsideTerritory() {
        world.move(bear, new Location(10, 5));
        bear.performNightTasks(world);
        assertEquals(9, world.getLocation(bear).getX());
        assertEquals(85, bear.energy);
    }

    @Test
    void performNightTasksWhenBearOffMap() {
        world.remove(bear);
        bear.performNightTasks(world);
        assertFalse(world.isOnTile(bear));
        assertEquals(85, bear.energy);
    }

    @Test
    void performNightTasksWhenTerritoryCenterIsNull() {
        Bear otherBear = new Bear();
        world.setTile(new Location(2, 2), otherBear);
        otherBear.performNightTasks(world);
        world.move(otherBear, new Location(7, 2));
        otherBear.performNightTasks(world);
        assertEquals(6, world.getLocation(otherBear).getX());
        assertEquals(86, otherBear.energy);
    }

    @Test
    void performEatWhenCarcassNearby() {
        Carcass carcass = new Carcass(50);
        world.setTile(new Location(5, 6), carcass);
        bear.energy = 50;
        bear.performEat(world);
        assertEquals(55, bear.energy);
        assertEquals(45, carcass.getEnergy());
    }

    @Test
    void performEatWhenCarcassOutsideTerritory() {
        world.move(bear, new Location(9, 5));
        Carcass carcass = new Carcass(50);
        world.setTile(new Location(10, 5), carcass);
        bear.performEat(world);
        assertEquals(85, bear.energy);
        assertEquals(50, carcass.getEnergy());
    }

    @Test
    void performEatWhenNoFoodNearby() {
        world.setTile(new Location(8, 8), new Carcass(50));
        bear.performEat(world);
        assertEquals(85, bear.energy);
    }

    @Test
    void performEatWhenEnergyIsFull() {
        Carcass carcass = new Carcass(50);
        world.setTile(new Location(5, 6), carcass);
        bear.energy = 100;
        bear.performEat(world);
        assertEquals(100, bear.energy);
        assertEquals(50, carcass.getEnergy());
    }

    @Test
    void performEatWhenEnergyIsAlmostFull() {
        world.setTile(new Location(5, 6), new Carcass(50));
        bear.energy = 98;
        bear.performEat(world);
        assertEquals(100, bear.energy);
    }

    @Test
    void performEatWhenRipeBlueberriesNearby() {
        BlueberryBush bush = new BlueberryBush(3);
        world.setTile(new Location(5, 6), bush);
        for (int i = 0; i < 21; i++) bush.act(world);
        bear.performEat(world);
        assertEquals(88, bear.energy);
        assertFalse(bush.isRipe());
        assertTrue(world.contains(bush));
    }

    @Test
    void performEatWhenRipeRaspberriesNearby() {
        RaspberryBush bush = new RaspberryBush(6);
        world.setTile(new Location(5, 6), bush);
        for (int i = 0; i < 21; i++) bush.act(world);
        bear.performEat(world);
        assertEquals(91, bear.energy);
        assertFalse(bush.isRipe());
    }

    @Test
    void performEatWhenBerriesAreNotRipe() {
        BlueberryBush bush = new BlueberryBush(3);
        world.setTile(new Location(5, 6), bush);
        bear.performEat(world);
        assertEquals(85, bear.energy);
        assertFalse(bush.isRipe());
    }

    @Test
    void performEatWhenBerriesRegrow() {
        BlueberryBush bush = new BlueberryBush(3);
        world.setTile(new Location(5, 6), bush);
        for (int i = 0; i < 21; i++) bush.act(world);
        bear.performEat(world);
        bear.performEat(world);
        assertEquals(88, bear.energy);
        for (int i = 0; i < 21; i++) bush.act(world);
        bear.performEat(world);
        assertEquals(91, bear.energy);
    }

    @Test
    void performEatWhenBothFoodTypesNearby() {
        Carcass carcass = new Carcass(50);
        BlueberryBush bush = new BlueberryBush(3);
        world.setTile(new Location(6, 5), carcass);
        world.setTile(new Location(5, 6), bush);
        for (int i = 0; i < 21; i++) bush.act(world);
        bear.performEat(world);
        assertEquals(90, bear.energy);
        assertEquals(45, carcass.getEnergy());
        assertTrue(bush.isRipe());
    }
}
