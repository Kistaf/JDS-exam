package models.animals;

import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.structures.Carcass;
import models.structures.WolfDen;
import org.junit.jupiter.api.Test;
import registry.Registry;
import utils.LocationUtils;
import utils.ThemeReader;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class WolfTest {

    static void setUp(Program p, World w, ThemeReader r) throws IOException {
        DisplayInformation d4 = new DisplayInformation(Color.gray, "wolf-small");
        DisplayInformation d5 = new DisplayInformation(Color.DARK_GRAY, "hole");
        DisplayInformation d6 = new DisplayInformation(Color.orange, "carcass");

        p.setDisplayInformation(Wolf.class, d4);
        p.setDisplayInformation(WolfDen.class, d5);
        p.setDisplayInformation(Carcass.class, d6);

        Registry.load(w, r.getEntities());
    }

    static void setUp(Program p) {
        DisplayInformation d4 = new DisplayInformation(Color.gray, "wolf-small");
        DisplayInformation d5 = new DisplayInformation(Color.DARK_GRAY, "hole");
        DisplayInformation d6 = new DisplayInformation(Color.orange, "carcass");

        p.setDisplayInformation(Wolf.class, d4);
        p.setDisplayInformation(WolfDen.class, d5);
        p.setDisplayInformation(Carcass.class, d6);
    }

    @Test
    void singleWolfMapPlacement() throws IOException {
        ThemeReader r = new ThemeReader("resources/tema/tema2/week-2/SingleWolfTestFile.txt");
        Program p = new Program(r.getWorldSize(), 800, 200);
        World w = p.getWorld();
        setUp(p, w, r);

        assertEquals(Wolf.class, w.getTile(new Location(0,0)).getClass());
    }

    @Test
    void die() throws IOException {
        ThemeReader r = new ThemeReader("resources/tema/tema2/week-2/SingleWolfTestFile.txt");
        Program p = new Program(r.getWorldSize(), 800, 200);
        World w = p.getWorld();
        setUp(p, w, r);

        Wolf wolf = (Wolf) w.getTile(new Location(0,0));
        wolf.performDeath(w);

        assertEquals(Carcass.class, w.getTile(new Location(0, 0)).getClass());
        assertFalse(w.getEntities().containsKey(Wolf.class));
    }

    @Test
    void performHunt() {
        Program p = new Program(10, 800, 200);
        setUp(p);

        World w = p.getWorld();
        Wolf wolf = new Wolf(new WolfPack());
        Rabbit rabbit = new Rabbit();
        Location wolfLoc = new Location(0,0);
        w.setCurrentLocation(wolfLoc);
        Location rabbitLoc = new Location(9,0);
        w.setTile(wolfLoc, wolf);
        w.setTile(rabbitLoc, rabbit);
        wolf.getBoundPack().setPrey(rabbit);

        for(int i = 0; i < 8; i++){
            Location previousLoc = w.getLocation(wolf);
            double prevDist = LocationUtils.dist2(previousLoc, w.getLocation(rabbit));
            wolf.performHunt(w);
            double dist = LocationUtils.dist2(w.getLocation(wolf), w.getLocation(rabbit));

            assertTrue(dist != prevDist);
        }

        double prevEnergy = rabbit.energy;
        wolf.performHunt(w);

        assertTrue(rabbit.energy != prevEnergy);

    }

    @Test
    void performEat() {
        Program p = new Program(2, 800, 200);
        setUp(p);

        World w = p.getWorld();
        Wolf wolf = new Wolf(new WolfPack());
        Carcass carcass = new Carcass(100);
        Location wolfLoc = new Location(0,0);
        Location carcassLoc = new Location(1,0);
        w.setTile(wolfLoc, wolf);
        w.setTile(carcassLoc, carcass);

        wolf.decreaseEnergy(wolf.maxEnergy() * 0.9);
        double prevEnergy = wolf.energy;
        wolf.performEat(w);

        assertTrue(wolf.energy > prevEnergy);
    }

    @Test
    void performFollowPack() {
        Program p = new Program(10, 800, 200);
        setUp(p);

        World w = p.getWorld();
        WolfPack wolfpack = new WolfPack();
        Wolf wolf1 = new Wolf(wolfpack);
        Wolf wolf2 = new Wolf(wolfpack);
        Location wolf1Loc = new Location(0,0);
        Location wolf2Loc = new Location(1,9);
        w.setTile(wolf1Loc, wolf1);
        w.setTile(wolf2Loc, wolf2);

        for(int i = 0; i < 8; i++){
            w.setCurrentLocation(w.getLocation(wolf2));
            wolf2.performMoveTowardsTarget(w, new Location(9,9));

            Location previousLoc = w.getLocation(wolf1);
            double prevDist = LocationUtils.dist2(previousLoc, w.getLocation(wolf2));
            wolf1.performFollowPack(w);
            double dist = LocationUtils.dist2(w.getLocation(wolf1), w.getLocation(wolf2));

            assertTrue(dist != prevDist);
        }
    }

    @Test
    void sameWolfPack() throws IOException {
        ThemeReader r = new ThemeReader("resources/tema/tema2/week-2/MultipleWolfTestFile.txt");
        Program p = new Program(r.getWorldSize(), 800, 200);
        World w = p.getWorld();
        setUp(p, w, r);

        Set<WolfPack> wolfPackSet = new HashSet<>();
        List<WolfPack> wolfPackList = new ArrayList<>();

        for (Object object : w.getEntities().keySet()){
            if(object instanceof Wolf){
                wolfPackSet.add(((Wolf) object).getBoundPack());
            }
        }

        for (WolfPack wolfPack : wolfPackSet){
            wolfPackList.add(wolfPack);
        }

        WolfPack wolfPack0 = wolfPackList.get(0);
        WolfPack wolfPack1 = wolfPackList.get(1);

        assertEquals(2, wolfPackSet.size());
        assertTrue(wolfPack0.getWolfs().size() > 0);
        assertTrue(wolfPack1.getWolfs().size() > 0);
        assertTrue(wolfPack0.getWolfs().size() != wolfPack1.getWolfs().size());

    }

    @Test
    void performMakeDen() {
        Program p = new Program(1, 800, 200);
        setUp(p);

        World w = p.getWorld();
        WolfPack wolfPack = new WolfPack();
        Wolf wolf1 = new Wolf(wolfPack);
        w.setCurrentLocation(new Location(0,0));
        w.setTile(w.getCurrentLocation(), wolf1);
        wolf1.performMakeDen(w);

        assertTrue(w.containsNonBlocking(w.getCurrentLocation()));
        assertTrue(wolfPack.getWolfDen() != null);
    }

    @Test
    void performReproduction() {
        Program p = new Program(1, 800, 200);
        setUp(p);
        World w = p.getWorld();

        WolfPack wolfPack = new WolfPack();

        Wolf wolf1 = new Wolf(wolfPack);
        wolf1.energy = wolf1.maxEnergy();
        wolf1.age = wolf1.maxAge() * 0.3;

        Wolf wolf2 = new Wolf(wolfPack);
        wolf2.energy = wolf2.maxEnergy();
        wolf2.age = wolf2.maxAge() * 0.3;

        w.setCurrentLocation(new Location(0,0));

        w.setTile(w.getCurrentLocation(), wolf1);
        wolf1.performMakeDen(w);
        wolf1.performEnterDen(w);

        w.setTile(w.getCurrentLocation(), wolf2);
        wolf2.performEnterDen(w);

        wolf1.performReproduction(w);

        assertEquals(wolf1.maxEnergy() * 0.75, wolf1.energy);
        assertEquals(wolf2.maxEnergy() * 0.75, wolf2.energy);
        assertFalse(wolf1.canReproduce());
        assertFalse(wolf2.canReproduce());
        assertEquals(3, wolfPack.getWolfDen().getOccupyingWolfs().size());

    }


    @Test
    void wolfVSWolf() {
        Program p = new Program(5, 800, 200);
        setUp(p);
        World w = p.getWorld();

        WolfPack redWolfPack = new WolfPack();
        WolfPack blueWolfPack = new WolfPack();

        Wolf redWolf = new Wolf(redWolfPack);
        redWolf.energy = redWolf.maxEnergy();

        Wolf blueWolf0 = new Wolf(blueWolfPack);
        blueWolf0.energy = blueWolf0.maxEnergy();

        Wolf blueWolf1 = new Wolf(blueWolfPack);
        blueWolf1.energy = blueWolf1.maxEnergy();

        Wolf blueWolf2 = new Wolf(blueWolfPack);
        blueWolf2.energy = blueWolf2.maxEnergy();

        w.setCurrentLocation(new Location(0,0));
        w.setTile(new Location(0,0), redWolf);
        w.setTile(new Location(1,0), blueWolf0);
        w.setTile(new Location(4,4), blueWolf1);
        w.setTile(new Location(3,4), blueWolf2);

        redWolf.performMakeDen(w);
        blueWolf0.performMakeDen(w);
        redWolf.act(w);
        blueWolf0.act(w);
        blueWolf1.act(w);
        blueWolf2.act(w);

        assertTrue(redWolf.energy < redWolf.maxEnergy());
        assertTrue(blueWolf0.energy < blueWolf0.maxEnergy());
        assertTrue(redWolf.energy == blueWolf0.energy);
        assertTrue(blueWolf1.energy > blueWolf0.energy);
        assertTrue(blueWolf2.energy > blueWolf0.energy);

    }
}