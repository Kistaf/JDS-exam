package models.animals;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.plants.Grass;
import models.structures.Carcass;
import models.structures.WolfDen;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import registry.Registry;
import utils.CollectionUtils;
import utils.LocationUtils;
import utils.ThemeReader;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class WolfTest {
    private World world;
    private Wolf wolf;

    @BeforeEach
    void setUp() {
        Program p = new Program(10, 800, 200);
        world = p.getWorld();
        wolf = new Wolf(new WolfPack());
        world.setTile(new Location(1, 1), wolf);
    }

    @Test
    void performEatWhenCarcassNearby() {
        Carcass carcass = new Carcass(100);
        world.setTile(new Location(1,2), carcass);
        wolf.energy = 25;
        wolf.performEat(world);

        assertEquals(30, wolf.energy);
    }

    @Test
    void performEatWhenCarcassOffMap() {
        Carcass carcass = new Carcass(100);
        world.add(carcass);
        wolf.energy = 25;
        wolf.performEat(world);

        assertEquals(25, wolf.energy);
    }

    @Test
    void performEatWhenNoCarcass() {
        wolf.energy = 25;
        wolf.performEat(world);

        assertEquals(25, wolf.energy);
    }

    @Test
    void performEatWhenCarcassOffMapAndWolfOffMap() {
        Carcass carcass = new Carcass(100);
        world.add(carcass);
        wolf.energy = 25;
        world.remove(wolf);
        wolf.performEat(world);

        assertEquals(25, wolf.energy);
    }

    @Test
    void performEatWhenNoCarcassAndWolfOffMap() {
        wolf.energy = 25;
        world.remove(wolf);
        wolf.performEat(world);

        assertEquals(25, wolf.energy);
    }

    @Test
    void performMoveWhenNotSurrounded() {
        Location locationBeforeMove = world.getLocation(wolf);
        wolf.performMove(world);
        Location locationAfterMove = world.getLocation(wolf);

        assertTrue(locationAfterMove != locationBeforeMove);
    }

    @Test
    void performMoveWhenSurrounded() {
        for (Location location : world.getSurroundingTiles(world.getLocation(wolf))){
            world.setTile(location, new Wolf());
        }

        Location locationBeforeMove = world.getLocation(wolf);
        wolf.performMove(world);
        Location locationAfterMove = world.getLocation(wolf);

        assertTrue(locationAfterMove == locationBeforeMove);
    }

    @Test
    void performMoveWhenOffMap() {
        world.remove(wolf);
        String message = null;
        try {
            wolf.performMove(world);
        }
        catch (RuntimeException e){
            message = e.getMessage();
        }

        assertEquals("Cannot move wolf when off map", message);
        assertNull(world.getEntities().get(wolf));
    }

    @Test
    void performFollowPackWhenNotSurrounded() {
        Location wolf2Loc = new Location(9,1);
        Wolf wolf2 = new Wolf(wolf.getBoundPack());
        world.setTile(wolf2Loc, wolf2);

        for(int i = 0; i < 5; i++){
            Location locationBeforeMove = world.getLocation(wolf);
            double distanceBeforeMove = LocationUtils.dist2(locationBeforeMove, wolf2Loc);

            wolf.performFollowPack(world);

            Location locationAfterMove = world.getLocation(wolf);
            double distanceAfterMove = LocationUtils.dist2(locationAfterMove, wolf2Loc);

            assertTrue(locationAfterMove != locationBeforeMove);
            assertTrue(distanceAfterMove < distanceBeforeMove);
        }
    }

    @Test
    void performFollowPackWhenSurrounded() {
        for (Location location : world.getSurroundingTiles(world.getLocation(wolf))){
            world.setTile(location, new Wolf());
        }

        Location wolf2Loc = new Location(9,1);
        Wolf wolf2 = new Wolf(wolf.getBoundPack());
        world.setTile(wolf2Loc, wolf2);

        for(int i = 0; i < 5; i++){
            Location locationBeforeMove = world.getLocation(wolf);
            double distanceBeforeMove = LocationUtils.dist2(locationBeforeMove, wolf2Loc);

            wolf.performFollowPack(world);

            Location locationAfterMove = world.getLocation(wolf);
            double distanceAfterMove = LocationUtils.dist2(locationAfterMove, wolf2Loc);

            assertTrue(locationAfterMove == locationBeforeMove);
            assertTrue(distanceAfterMove == distanceBeforeMove);
        }
    }

    @Test
    void performFollowPackWhenTargetIsSurrounded() {
        Location wolf2Loc = new Location(9,1);
        Wolf wolf2 = new Wolf(wolf.getBoundPack());
        world.setTile(wolf2Loc, wolf2);

        for (Location location : world.getSurroundingTiles(world.getLocation(wolf2))){
            world.setTile(location, new Wolf());
        }

        for(int i = 0; i < 5; i++){
            Location locationBeforeMove = world.getLocation(wolf);
            double distanceBeforeMove = LocationUtils.dist2(locationBeforeMove, wolf2Loc);

            wolf.performFollowPack(world);

            Location locationAfterMove = world.getLocation(wolf);
            double distanceAfterMove = LocationUtils.dist2(locationAfterMove, wolf2Loc);

            assertTrue(locationAfterMove != locationBeforeMove);
            assertTrue(distanceAfterMove < distanceBeforeMove);
        }
    }

    @Test
    void performFollowPackWhenPackIsNull() {
        wolf.setBoundPack(null);

        for(int i = 0; i < 5; i++){
            String message = null;
            Location locationBeforeMove = world.getLocation(wolf);

            try {
                wolf.performFollowPack(world);
            } catch (RuntimeException e) {
                message = e.getMessage();
            }

            Location locationAfterMove = world.getLocation(wolf);

            assertTrue(locationAfterMove == locationBeforeMove);
            assertEquals("Cannot follow wolfpack when wolfpack is null", message);
        }
    }

    @Test
    void performHuntWhenNotSurrounded() {
        Rabbit rabbit = new Rabbit();
        Location rabbitLoc = new Location(9, 1);
        world.setTile(rabbitLoc, rabbit);
        wolf.getBoundPack().setPrey(rabbit);

        for(int i = 0; i < 5; i++){
            Location locationBeforeMove = world.getLocation(wolf);
            double distanceBeforeMove = LocationUtils.dist2(locationBeforeMove, rabbitLoc);

            wolf.performHunt(world);

            Location locationAfterMove = world.getLocation(wolf);
            double distanceAfterMove = LocationUtils.dist2(locationAfterMove, rabbitLoc);

            assertTrue(locationAfterMove != locationBeforeMove);
            assertTrue(distanceAfterMove < distanceBeforeMove);
        }
    }

    @Test
    void performHuntWhenSurrounded() {
        Rabbit rabbit = new Rabbit();
        Location rabbitLoc = new Location(9, 1);
        world.setTile(rabbitLoc, rabbit);
        wolf.getBoundPack().setPrey(rabbit);

        for (Location location : world.getSurroundingTiles(world.getLocation(wolf))){
            world.setTile(location, new Wolf());
        }

        for(int i = 0; i < 5; i++){
            Location locationBeforeMove = world.getLocation(wolf);
            double distanceBeforeMove = LocationUtils.dist2(locationBeforeMove, rabbitLoc);

            wolf.performHunt(world);

            Location locationAfterMove = world.getLocation(wolf);
            double distanceAfterMove = LocationUtils.dist2(locationAfterMove, rabbitLoc);

            assertTrue(locationAfterMove == locationBeforeMove);
            assertTrue(distanceAfterMove == distanceBeforeMove);
        }
    }

    @Test
    void performHuntWhenPreyIsSurrounded() {
        Rabbit rabbit = new Rabbit();
        Location rabbitLoc = new Location(9, 1);
        world.setTile(rabbitLoc, rabbit);
        wolf.getBoundPack().setPrey(rabbit);

        for (Location location : world.getSurroundingTiles(world.getLocation(rabbit))){
            world.setTile(location, new Wolf());
        }

        for(int i = 0; i < 5; i++){
            Location locationBeforeMove = world.getLocation(wolf);
            double distanceBeforeMove = LocationUtils.dist2(locationBeforeMove, rabbitLoc);

            wolf.performHunt(world);

            Location locationAfterMove = world.getLocation(wolf);
            double distanceAfterMove = LocationUtils.dist2(locationAfterMove, rabbitLoc);

            assertTrue(locationAfterMove != locationBeforeMove);
            assertTrue(distanceAfterMove < distanceBeforeMove);
        }
    }

    @Test
    void performHuntWhenPreyIsOffMap() {
        Rabbit rabbit = new Rabbit();
        Location rabbitLoc = new Location(9, 1);
        world.add(rabbit);
        wolf.getBoundPack().setPrey(rabbit);

        for(int i = 0; i < 5; i++){
            Location locationBeforeMove = world.getLocation(wolf);
            double distanceBeforeMove = LocationUtils.dist2(locationBeforeMove, rabbitLoc);

            wolf.performHunt(world);

            Location locationAfterMove = world.getLocation(wolf);
            double distanceAfterMove = LocationUtils.dist2(locationAfterMove, rabbitLoc);

            assertTrue(locationAfterMove == locationBeforeMove);
            assertTrue(distanceAfterMove == distanceBeforeMove);
        }
    }

    @Test
    void performHuntWhenPreyDoesntExistInWorld() {
        Rabbit rabbit = new Rabbit();
        Location rabbitLoc = new Location(9, 1);
        wolf.getBoundPack().setPrey(rabbit);

        for(int i = 0; i < 5; i++){
            Location locationBeforeMove = world.getLocation(wolf);
            double distanceBeforeMove = LocationUtils.dist2(locationBeforeMove, rabbitLoc);

            wolf.performHunt(world);

            Location locationAfterMove = world.getLocation(wolf);
            double distanceAfterMove = LocationUtils.dist2(locationAfterMove, rabbitLoc);

            assertTrue(locationAfterMove == locationBeforeMove);
            assertTrue(distanceAfterMove == distanceBeforeMove);
        }
    }

    @Test
    void performHuntWhenPreyIsNull() {
        wolf.getBoundPack().setPrey(null);

        for(int i = 0; i < 5; i++){
            String message = null;
            Location locationBeforeMove = world.getLocation(wolf);

            try {
                wolf.performHunt(world);
            } catch (RuntimeException e) {
                message = e.getMessage();
            }

            Location locationAfterMove = world.getLocation(wolf);

            assertTrue(locationAfterMove == locationBeforeMove);
            assertEquals("Cannot hunt prey when prey is null", message);
        }
    }

    @Test
    void performHuntWhenCloseToRabbitPrey(){
        Rabbit rabbit = new Rabbit();
        Location rabbitLoc = new Location(2, 1);
        world.setTile(rabbitLoc, rabbit);
        wolf.getBoundPack().setPrey(rabbit);

        for(int i = 1; i < 4; i++){
            Location locationBeforeMove = world.getLocation(wolf);
            double distanceBeforeMove = LocationUtils.dist2(locationBeforeMove, rabbitLoc);

            wolf.performHunt(world);

            Location locationAfterMove = world.getLocation(wolf);
            double distanceAfterMove = LocationUtils.dist2(locationAfterMove, rabbitLoc);

            assertTrue(locationAfterMove == locationBeforeMove);
            assertTrue(distanceAfterMove == distanceBeforeMove);
            assertEquals(30 - 10 * i, rabbit.energy);
        }
    }

    @Test
    void performHuntWhenCloseToWolfPrey(){
        Wolf wolf2 = new Wolf();
        Location rabbitLoc = new Location(2, 1);
        world.setTile(rabbitLoc, wolf2);
        wolf.getBoundPack().setPrey(wolf2);

        for(int i = 1; i < 4; i++){
            Location locationBeforeMove = world.getLocation(wolf);
            double distanceBeforeMove = LocationUtils.dist2(locationBeforeMove, rabbitLoc);

            wolf.performHunt(world);

            Location locationAfterMove = world.getLocation(wolf);
            double distanceAfterMove = LocationUtils.dist2(locationAfterMove, rabbitLoc);

            assertTrue(locationAfterMove == locationBeforeMove);
            assertTrue(distanceAfterMove == distanceBeforeMove);
            assertEquals(42.5 - 10 * i, wolf2.energy);
        }
    }
    @Test
    void performHuntWhenCloseToBearPrey(){
        Bear bear = new Bear();
        Location rabbitLoc = new Location(2, 1);
        world.setTile(rabbitLoc, bear);
        wolf.getBoundPack().setPrey(bear);

        for(int i = 1; i < 4; i++){
            Location locationBeforeMove = world.getLocation(wolf);
            double distanceBeforeMove = LocationUtils.dist2(locationBeforeMove, rabbitLoc);

            wolf.performHunt(world);

            Location locationAfterMove = world.getLocation(wolf);
            double distanceAfterMove = LocationUtils.dist2(locationAfterMove, rabbitLoc);

            assertTrue(locationAfterMove == locationBeforeMove);
            assertTrue(distanceAfterMove == distanceBeforeMove);
            assertEquals(85 - 10 * i, bear.energy);
        }
    }


    @Test
    void performMakeDenOnEmptyTile() {
        wolf.performMakeDen(world);

        assertEquals(WolfDen.class, world.getNonBlocking(world.getLocation(wolf)).getClass());
    }

    @Test
    void performMakeDenOnNonBlockingDestructableTile() {
        world.setTile(world.getLocation(wolf), new Grass(1));
        wolf.performMakeDen(world);

        assertEquals(WolfDen.class, world.getNonBlocking(world.getLocation(wolf)).getClass());
    }

    @Test
    void performMakeDenOnNonBlockingTile() {
        WolfDen wolfDen = new WolfDen();
        Location wolfdenLoc = world.getLocation(wolf);
        world.setTile(wolfdenLoc, wolfDen);
        wolf.performMakeDen(world);

        assertEquals(wolfDen, world.getNonBlocking(wolfdenLoc));
        assertNotEquals(wolfdenLoc, world.getLocation(wolf));
    }

    @Test
    void performEnterDenWhenOnDen() {
        WolfDen wolfDen = new WolfDen();
        wolf.getBoundPack().setWolfDen(wolfDen);
        world.setTile(new Location(1,1), wolfDen);

        wolf.performEnterDen(world);

        assertTrue(wolfDen.getOccupyingWolfs().contains(wolf));
        assertFalse(world.isOnTile(wolf));
        assertEquals(1, wolfDen.getOccupyingWolfs().size());
    }

    @Test
    void performEnterDenWhenDenIsNull() {
        wolf.getBoundPack().setWolfDen(null);
        String message = null;

        try {
            wolf.performEnterDen(world);
        }
        catch (NullPointerException e){
            message = e.getMessage();
        }

        assertEquals("Cannot enter wolfden when wolfden is null",message);
        assertTrue(world.isOnTile(wolf));
    }

    @Test
    void performEnterDenWhenDenIsOffMap() {
        WolfDen wolfDen = new WolfDen();
        wolf.getBoundPack().setWolfDen(wolfDen);
        world.add(wolfDen);

        String message = null;

        try {
            wolf.performEnterDen(world);
        }
        catch (RuntimeException e){
            message = e.getMessage();
        }

        assertEquals("Cannot enter wolfden when wolfden is off map",message);
        assertFalse(wolfDen.getOccupyingWolfs().contains(wolf));
        assertTrue(world.isOnTile(wolf));
    }

    @Test
    void performEnterDenWhenDenHasOneWolf() {
        WolfDen wolfDen = new WolfDen();
        wolf.getBoundPack().setWolfDen(wolfDen);
        world.setTile(new Location(1,1), wolfDen);
        wolfDen.enter(new Wolf());

        wolf.performEnterDen(world);

        assertTrue(wolfDen.getOccupyingWolfs().contains(wolf));
        assertFalse(world.isOnTile(wolf));
        assertEquals(2, wolfDen.getOccupyingWolfs().size());
    }

    @Test
    void performEnterDenWhenDenHasTwoWolfs() {
        WolfDen wolfDen = new WolfDen();
        wolf.getBoundPack().setWolfDen(wolfDen);
        world.setTile(new Location(1,1), wolfDen);
        wolfDen.enter(new Wolf());
        wolfDen.enter(new Wolf());

        wolf.performEnterDen(world);

        assertTrue(wolfDen.getOccupyingWolfs().contains(wolf));
        assertFalse(world.isOnTile(wolf));
        assertEquals(3, wolfDen.getOccupyingWolfs().size());
    }

    @Test
    void performExitDenWhenNotBlocked() {
        WolfDen wolfDen = new WolfDen();
        Location wolfDenLoc = new Location(1,1);
        world.setTile(wolfDenLoc, wolfDen);
        wolf.getBoundPack().setWolfDen(wolfDen);
        wolf.performEnterDen(world);

        wolf.performExitDen(world);

        assertEquals(wolf, world.getTile(wolfDenLoc));
        assertFalse(wolfDen.getOccupyingWolfs().contains(wolf));
        assertEquals(0, wolfDen.getOccupyingWolfs().size());
    }

    @Test
    void performExitDenWhenBlocked() {
        WolfDen wolfDen = new WolfDen();
        Wolf wolf2 = new Wolf();
        Location wolfDenLoc = new Location(1,1);
        world.setTile(wolfDenLoc, wolfDen);
        wolf.getBoundPack().setWolfDen(wolfDen);
        wolf.performEnterDen(world);
        world.setTile(wolfDenLoc, wolf2);

        wolf.performExitDen(world);

        assertEquals(wolf2, world.getTile(wolfDenLoc));
        assertTrue(wolfDen.getOccupyingWolfs().contains(wolf));
        assertEquals(1, wolfDen.getOccupyingWolfs().size());
    }

    @Test
    void performExitDenWhenOutsideDen() {
        WolfDen wolfDen = new WolfDen();
        Location wolfDenLoc = new Location(2,1);
        world.setTile(wolfDenLoc, wolfDen);
        wolf.getBoundPack().setWolfDen(wolfDen);

        Location locationBeforeMove = world.getLocation(wolf);
        String message = null;
        try {
            wolf.performExitDen(world);
        } catch (RuntimeException e) {
            message = e.getMessage();
        }


        Location locationAfterMove = world.getLocation(wolf);

        assertEquals("Cannot exit den when not inside den", message);
        assertTrue(locationAfterMove == locationBeforeMove);
        assertEquals(0, wolfDen.getOccupyingWolfs().size());
    }

    @Test
    void canExitDenWhenTileEmpty(){
        WolfDen wolfDen = new WolfDen();
        wolf.getBoundPack().setWolfDen(wolfDen);
        world.setTile(new Location(2,1), wolfDen);

        assertTrue(wolf.canExitDen(world));
    }

    @Test
    void canExitDenWhenTileIsNotEmpty(){
        WolfDen wolfDen = new WolfDen();
        wolf.getBoundPack().setWolfDen(wolfDen);
        world.setTile(new Location(1,1), wolfDen);

        assertFalse(wolf.canExitDen(world));
    }


    @Test
    void performReproductionWhenOtherWolfIsNull() {
        WolfDen wolfDen = new WolfDen();
        wolf.getBoundPack().setWolfDen(wolfDen);
        world.setTile(new Location(1,1), wolfDen);
        wolf.performEnterDen(world);

        String message = null;
        try {
            wolf.performReproduction(world, null);
        } catch (NullPointerException e) {
            message = e.getMessage();
        }

        assertEquals("Cannot reproduce with null", message);
        assertEquals(42.5, wolf.energy);
        assertEquals(1, wolfDen.getOccupyingWolfs().size());
    }

    @Test
    void performReproductionWhenOtherWolfIsNotNull() {
        WolfDen wolfDen = new WolfDen();
        wolf.getBoundPack().setWolfDen(wolfDen);
        world.setTile(new Location(1,1), wolfDen);
        wolf.performEnterDen(world);
        Wolf wolf2 = new Wolf();
        wolfDen.enter(wolf2);

        wolf.performReproduction(world, wolf2);

        assertEquals(27.5, wolf.energy);
        assertEquals(3, wolfDen.getOccupyingWolfs().size());
    }

    @Test
    void dieWhenOutsideDen() {
        WolfPack wolfPack = wolf.getBoundPack();
        wolf.performDeath(world);

        assertFalse(world.contains(wolf));
        assertFalse(wolfPack.getWolfs().contains(wolf));
    }

    @Test
    void dieWhenInsideDen() {
        WolfPack wolfPack = wolf.getBoundPack();
        WolfDen wolfDen = new WolfDen();
        wolf.getBoundPack().setWolfDen(wolfDen);
        world.setTile(new Location(1,1), wolfDen);
        wolf.performEnterDen(world);

        wolf.performDeath(world);

        assertFalse(world.contains(wolf));
        assertFalse(wolfPack.getWolfs().contains(wolf));
        assertFalse(wolfDen.getOccupyingWolfs().contains(wolf));
    }

    @Test
    void placementOfOneWolf() throws IOException {
        ThemeReader reader = new ThemeReader("resources/tema/tema2/week-2/t2-1ab.txt");

        Program p2 = new Program(reader.getWorldSize(), 800, 500);
        World w = p2.getWorld();

        Registry.load(w, reader.getEntities());

        Set<Location> map = new HashSet<>();
        for (int x = 0; x < w.getSize(); x++){
            for (int y = 0; y < w.getSize(); y++){
                map.add(new Location(x,y));
            }
        }

        assertEquals(1, w.getEntities().size());
        assertEquals(1, w.getAll(Wolf.class, map).size());
    }

    @Test
    void placementOfThreeWolfsInSamePack() throws IOException {
        ThemeReader reader = new ThemeReader("resources/tema/tema2/week-2/t2-2a.txt");

        Program p = new Program(reader.getWorldSize(), 800, 500);
        World w = p.getWorld();

        Registry.load(w, reader.getEntities());

        Set<Location> map = new HashSet<>();
        for (int x = 0; x < w.getSize(); x++){
            for (int y = 0; y < w.getSize(); y++){
                map.add(new Location(x,y));
            }
        }

        List<Wolf> wolfList = w.getAll(Wolf.class, map).stream().toList();
        WolfPack wolfPack = wolfList.get(0).getBoundPack();

        assertEquals(3, wolfList.size());
        for (Wolf wolf : wolfList){
            assertEquals(wolfPack, wolf.getBoundPack());
        }
    }

    @Test
    void placementOfSixWolfsInTwoDifferentPacks() throws IOException {
        ThemeReader reader = new ThemeReader("resources/tema/tema2/week-2/t2-3a.txt");

        Program p = new Program(reader.getWorldSize(), 800, 500);
        World w = p.getWorld();

        Registry.load(w, reader.getEntities());

        Set<Location> map = new HashSet<>();
        for (int x = 0; x < w.getSize(); x++){
            for (int y = 0; y < w.getSize(); y++){
                map.add(new Location(x,y));
            }
        }

        List<Wolf> wolfList = w.getAll(Wolf.class, map).stream().toList();
        Set<WolfPack> wolfPackSet = new HashSet<>();
        for (Wolf wolf : wolfList){
            wolfPackSet.add(wolf.getBoundPack());
        }
        List<WolfPack> wolfPackList = wolfPackSet.stream().toList();
        WolfPack wolfPack0 = wolfPackList.get(0);
        WolfPack wolfPack1 = wolfPackList.get(1);
        int wolfsInPack0 = 0;
        int wolfsInPack1 = 0;
        for (Wolf wolf : wolfList){
            if (wolf.getBoundPack() == wolfPack0){
                wolfsInPack0 += 1;
            }
            else if (wolf.getBoundPack() == wolfPack1){
                wolfsInPack1 += 1;
            }
        }

        assertEquals(6, wolfList.size());
        assertEquals(2, wolfPackList.size());
        assertEquals(3, wolfsInPack0);
        assertEquals(3, wolfsInPack1);

    }

}