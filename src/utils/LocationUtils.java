package utils;

import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

public class LocationUtils {

    /**
     * Returns a location surrounding the current world location
     * @param world The world in which to look for surrounding locations
     * @return A Location that's surrounding to the current world location, null if no surrounding
     * locations were available
     */
    public static Location randomSurroundingFreeTile(World world) {
        Location currentLoc = world.getCurrentLocation();
        Set<Location> emptySurroundings = world.getEmptySurroundingTiles(currentLoc);
        return CollectionUtils.randomSetElement(emptySurroundings);
    }

    /**
     *
     * @param world The world in which to look for surrounding locations
     * @param location A pre-defined location that should be the center of the search
     * @return A Location that's surrounding to the pre-defined location, null if no surrounding
     * locations were available
     */
    public static Location randomSurroundingFreeTile(World world, Location location) {
        world.setCurrentLocation(location);
        Set<Location> emptySurroundings = world.getEmptySurroundingTiles(world.getCurrentLocation());
        return CollectionUtils.randomSetElement(emptySurroundings);
    }

    /**
     *
     * @param world The world in which to look for surrounding locations
     * @return A Location that's surrounding to the current world location & contains no {@link NonBlocking} entity,
     * null if no surrounding locations were available
     */
    public static Location randomSurroundingNonBlockingFreeTile(World world) {
        Location currentLoc = world.getCurrentLocation();
        Set<Location> emptyNonBlockingLocations = world.getSurroundingTiles(currentLoc).stream()
                .filter(loc -> world.getNonBlocking(loc) == null)
                .collect(Collectors.toSet());
        return CollectionUtils.randomSetElement(emptyNonBlockingLocations);
    }

    /**
     *
     * @param world The world in which to look for surrounding locations
     * @return A Location that's surrounding to the current world location & contains no entity at all,
     * null if no surrounding locations were available
     */
    public static Set<Location> completeFreeSurroundingTiles(World world) {
        Location currentLoc = world.getCurrentLocation();
        Set<Location> surroundingTiles = world.getSurroundingTiles(currentLoc);
        return surroundingTiles.stream()
                .filter(tile -> world.isTileEmpty(tile) && !world.containsNonBlocking(tile))
                .collect(Collectors.toSet());
    }

    /**
     *
     * @param world The world in which to find a random completely free tile
     * @return A location of a completely free tile that contains no entity at all,
     * null if no tile is available
     */
    public static Location randomCompletelyFreeTile(World world) {
        int size = world.getSize();
        Random random = new Random();

        // random coordinates as a smaller scan
        for (int i = 0; i < size * size * 10; i++) {
            Location loc = new Location(random.nextInt(size), random.nextInt(size));
            if (world.isTileEmpty(loc) && !world.containsNonBlocking(loc)) return loc;
        }

        // full scan
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                Location loc = new Location(x, y);
                if (world.isTileEmpty(loc) && !world.containsNonBlocking(loc)) return loc;
            }
        }
        return null;
    }

    /**
     * Finds a free tile in a controlled slow way.
     * @param world The world in which to find a random free tile
     * @return A Location of a free tile, null if none exists.
     */
    public static Location slowRandomFreeTile(World world){
        List<Location> possibleLocations = new ArrayList<>();
        int worldSize = world.getSize();

        for(int x = 0; x < worldSize; x++){
            for(int y = 0; y < worldSize; y++){
                possibleLocations.add(new Location(x, y));
            }
        }

        for(Location location : world.getEntities().values()){
            possibleLocations.remove(location);
        }

        return  CollectionUtils.randomListElement(possibleLocations);
    }

    /**
     * Computes the next best tile move based on two locations
     * @param world The world in which to search for the next best tile
     * @param from The original location
     * @param to The location that's the target
     * @return A Location defining the next best move from point A to B
     */
    // Source: Google search for pathfinding algorithms commonly used in game-development
    //         and adapted to our own project's location format.
    //.        https://www.geeksforgeeks.org/artificial-intelligence/greedy-best-first-search-in-ai/
    public static Location greedyBest(World world, Location from, Location to) {
        Location best = null;
        double bestDist = Double.MAX_VALUE;

        for (Location loc : world.getEmptySurroundingTiles(from)) {
            double dist = dist2(loc, to);
            if (dist < bestDist) {
                bestDist = dist;
                best = loc;
            }
        }
        return best;
    }

    /**
     * Compute the distance between two locations
     * @param from The original location
     * @param to The target location
     * @return A double representing the grid distance between two locations
     */
    // Source: Google search for pathfinding algorithms commonly used in game-development
    //         and adapted to our own project's location format.
    //         https://www.geeksforgeeks.org/artificial-intelligence/greedy-best-first-search-in-ai/
    public static double dist2(Location from, Location to) {
        int dx = from.getX() - to.getX();
        int dy = from.getY() - to.getY();
        return dx * dx + dy * dy;
    }

    /**
     * Compute the next best tile between two locations and make sure no entity is already occupying that tile
     * @param world The world in which to compute the next best tile
     * @param from The original location
     * @param to The target location
     * @throws IllegalArgumentException if the provided location coordinates are invalid
     * @return A verified location that's the next best move
     */
    public static Location computeNextBestTile(World world, Location from, Location to) {
        Location bestNextTile = greedyBest(world, from, to);
        if (bestNextTile == null) throw new IllegalArgumentException("The tile is invalid and out of bounds");
        return bestNextTile;
    }
}
