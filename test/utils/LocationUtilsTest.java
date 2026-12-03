package utils;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.animals.Rabbit;
import models.plants.Grass;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LocationUtilsTest {
    private World world;

    @BeforeEach
    void setUp() {
        Program p = new Program(10, 800, 800);
        world = p.getWorld();
        world.setCurrentLocation(new Location(5, 5));
    }

    @Test
    void randomSurroundingFreeTileDoesNotThrow() {
        assertDoesNotThrow(() -> LocationUtils.randomSurroundingFreeTile(world));
    }

    @Test
    void randomSurroundingFreeTileReturnsAValidLocation() {
        List<Location> surroundingLocations = List.of(
                new Location(4, 5),
                new Location(6, 5),
                new Location(4, 4),
                new Location(6, 4),
                new Location(4, 6),
                new Location(6, 6),
                new Location(5, 4),
                new Location(5, 6)
        );
        assertTrue(surroundingLocations.contains(
                LocationUtils.randomSurroundingFreeTile(world)
        ));
    }



    @Test
    void randomSurroundingFreeTileWithLocationPresetDoesNotThrow() {
        assertDoesNotThrow(() -> LocationUtils.randomSurroundingFreeTile(world, new Location(3, 3)));
    }

    @Test
    void randomSurroundingFreeTileWithLocationPresetReturnsAValidLocation() {
        List<Location> surroundingLocations = List.of(
                new Location(2, 3),
                new Location(4, 3),
                new Location(2, 2),
                new Location(4, 2),
                new Location(2, 4),
                new Location(4, 4),
                new Location(3, 2),
                new Location(3, 4)
        );
        assertTrue(surroundingLocations.contains(
                LocationUtils.randomSurroundingFreeTile(world, new Location(3, 3))
        ));
    }

    @Test
    void randomSurroundingNonBlockingFreeTileReturnsOnlyOption() {
        world.setTile(new Location(4, 5), new Grass(2));
        world.setTile(new Location(6, 5), new Grass(2));

        world.setTile(new Location(4, 4), new Grass(2));
        world.setTile(new Location(6, 4), new Grass(2));

        world.setTile(new Location(4, 6), new Grass(2));
        world.setTile(new Location(6, 6), new Grass(2));

        world.setTile(new Location(5, 6), new Grass(2));

        /*
            # #
            #C#
            ###
         */
        assertEquals(new Location(5, 4), LocationUtils.randomSurroundingNonBlockingFreeTile(world));
    }

    @Test
    void randomSurroundingNonBlockingFreeTileReturnsNull() {
        world.setTile(new Location(4, 5), new Grass(2));
        world.setTile(new Location(6, 5), new Grass(2));

        world.setTile(new Location(4, 4), new Grass(2));
        world.setTile(new Location(6, 4), new Grass(2));

        world.setTile(new Location(4, 6), new Grass(2));
        world.setTile(new Location(6, 6), new Grass(2));

        world.setTile(new Location(5, 6), new Grass(2));
        world.setTile(new Location(5, 4), new Grass(2));

        /*
            ###
            #C#
            ###
         */
        assertNull(LocationUtils.randomSurroundingNonBlockingFreeTile(world));
    }


    @Test
    void completeFreeSurroundingTilesReturnOnlyOptions() {
        world.setTile(new Location(4, 5), new Grass(2));
        world.setTile(new Location(6, 5), new Grass(2));

        world.setTile(new Location(4, 4), new Rabbit());
        world.setTile(new Location(6, 4), new Grass(2));

        world.setTile(new Location(4, 6), new Grass(2));
        world.setTile(new Location(6, 6), new Rabbit());


        assertNull(world.getNonBlocking(new Location(5, 4)));
        assertNull(world.getNonBlocking(new Location(5, 6)));

        assertNull(world.getTile(new Location(5, 4)));
        assertNull(world.getTile(new Location(5, 6)));

         /*
            # #
            #C#
            # #
         */
        Set<Location> expected = Set.of(new Location(5, 4), new Location(5, 6));
        assertEquals(expected, LocationUtils.completeFreeSurroundingTiles(world));

    }

    @Test
    void randomCompletelyFreeTileDoesNotThrow() {
        assertDoesNotThrow(() -> LocationUtils.randomCompletelyFreeTile(world));
    }

    @Test
    void slowRandomFreeTileDoesNotThrow() {
        assertDoesNotThrow(() -> LocationUtils.slowRandomFreeTile(world));
    }

    @Test
    void greedyBestReturnsExpectedLocation() {
        Location a = new Location(2, 0);
        Location b = new Location(3, 2);
        assertEquals(new Location(3, 1), LocationUtils.greedyBest(
                world, a, b
        ));
    }

    @Test
    void dist2ReturnsExpectedValue() {
        Location a = new Location(2, 0);
        Location b = new Location(3, 2);
        assertEquals(5, LocationUtils.dist2(a, b));
    }

    @Test
    void computeNextBestTileThrowsAtInvalidLocations() {
        Location a = new Location(10, 10);
        Location b = new Location(20, 10);
        assertThrows(IllegalArgumentException.class, () -> LocationUtils.computeNextBestTile(world, a, b));
    }
}