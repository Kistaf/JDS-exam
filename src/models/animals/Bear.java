package models.animals;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.Location;
import itumulator.world.World;
import models.plants.berries.BerryBush;
import models.structures.Carcass;
import utils.CollectionUtils;
import utils.NumberUtils;

import java.awt.Color;
import java.util.Set;

public class Bear extends Animal implements DynamicDisplayInformationProvider {
    private final int atkDmg = 30;
    private final double MAX_ENERGY = 100;
    private final double MAX_AGE = 500;
    private final double SLEEPING_ENERGY = MAX_ENERGY * 0.01;
    private final int TERRITORY_RADIUS = 4;
    private final int SEARCH_RADIUS = 4;
    private Location territoryCenter;

    /**
     * Initializes a bear whose territory is determined by its first position on the map.
     */
    public Bear() {
        this(null);
    }

    /**
     * Initializes a bear with a given territory center and 85% of its max energy.
     * @param territoryCenter The center of the territory, or null to use the first position
     */
    public Bear(Location territoryCenter) {
        this.territoryCenter = territoryCenter;
        energy = MAX_ENERGY * 0.85;
        age = 0;
    }

    /**
     * Performs the bear's day tasks, including searching for food, hunting and moving within its territory.
     * @param world The world in which the bear acts
     */
    @Override
    protected void performDayTasks(World world) {
        if (!world.isOnTile(this)) return;
        Location current = world.getLocation(this);
        if (territoryCenter == null) territoryCenter = current;
        world.setCurrentLocation(current);

        if (!isInsideTerritory(current)) {
            performMoveTowardsTarget(world, territoryCenter);
            return;
        }

        if (energy < MAX_ENERGY) {
            Carcass carcass = findCarcass(world, 1);
            BerryBush bush = findBerryBush(world, 1);
            if (carcass != null || bush != null) {
                performEat(world);
                return;
            }

            Animal prey = findPrey(world, SEARCH_RADIUS);
            if (prey != null) {
                performHunt(world, prey);
                return;
            }

            carcass = findCarcass(world, SEARCH_RADIUS);
            if (carcass != null) {
                performTerritoryMove(world, world.getLocation(carcass));
                return;
            }

            bush = findBerryBush(world, SEARCH_RADIUS);
            if (bush != null) {
                performTerritoryMove(world, world.getLocation(bush));
                return;
            }
        }

        performMove(world);
    }

    /**
     * Restores energy at night if the bear is inside its territory. Otherwise moves towards the territory center.
     * @param world The world in which the bear acts
     */
    @Override
    protected void performNightTasks(World world) {
        if (!world.isOnTile(this)) return;
        Location current = world.getLocation(this);
        if (territoryCenter == null) territoryCenter = current;
        world.setCurrentLocation(current);
        if (!isInsideTerritory(current)) {
            performMoveTowardsTarget(world, territoryCenter);
        } else {
            increaseEnergy(SLEEPING_ENERGY);
        }
    }

    /**
     * Attacks nearby prey or moves towards it. If the prey dies, the bear attempts to eat it.
     * @param world The world in which the bear hunts
     * @param prey The animal targeted by the bear
     */
    private void performHunt(World world, Animal prey) {
        Location preyLocation = world.getLocation(prey);
        if (distance(world.getLocation(this), preyLocation) <= 1) {
            prey.decreaseEnergy(atkDmg);
            if (prey.energy <= 0) {
                prey.performDeath(world);
                world.setCurrentLocation(world.getLocation(this));
                performEat(world);
            }
        } else {
            performTerritoryMove(world, preyLocation);
        }
    }

    /**
     * Consumes a nearby carcass or ripe berry bush within the territory to restore energy if the bear is not full.
     * @param world The world in which the bear eats
     */
    @Override
    protected void performEat(World world) {
        if (energy >= MAX_ENERGY) return;

        Carcass carcass = findCarcass(world, 1);
        if (carcass != null) {
            increaseEnergy(carcass.getEnergyValue());
            carcass.consume(world);
            return;
        }

        BerryBush bush = findBerryBush(world, 1);
        if (bush != null) {
            increaseEnergy(bush.getEnergyValue());
            bush.consume(world);
        }
    }

    /**
     * Finds the closest animal within the search radius and territory, excluding bears.
     * @param world The world in which to search
     * @param radius The radius in which to search
     * @return The closest prey, or null if none is found
     */
    private Animal findPrey(World world, int radius) {
        Location current = world.getLocation(this);
        Animal closest = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Animal animal : world.getAll(Animal.class, world.getSurroundingTiles(current, radius))) {
            if (animal == this || animal instanceof Bear) continue;
            Location location = world.getLocation(animal);
            int distance = distance(current, location);
            if (isInsideTerritory(location) && distance < bestDistance) {
                closest = animal;
                bestDistance = distance;
            }
        }
        return closest;
    }

    /**
     * Finds the closest carcass within the search radius and territory.
     * @param world The world in which to search
     * @param radius The radius in which to search
     * @return The closest carcass, or null if none is found
     */
    private Carcass findCarcass(World world, int radius) {
        Location current = world.getLocation(this);
        Carcass closest = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Carcass carcass : world.getAll(Carcass.class, world.getSurroundingTiles(current, radius))) {
            Location location = world.getLocation(carcass);
            int distance = distance(current, location);
            if (isInsideTerritory(location) && distance < bestDistance) {
                closest = carcass;
                bestDistance = distance;
            }
        }
        return closest;
    }

    /**
     * Finds the closest ripe berry bush within the search radius and territory.
     * @param world The world in which to search
     * @param radius The radius in which to search
     * @return The closest ripe berry bush, or null if none is found
     */
    private BerryBush findBerryBush(World world, int radius) {
        Location current = world.getLocation(this);
        BerryBush closest = null;
        int bestDistance = Integer.MAX_VALUE;
        for (BerryBush bush : world.getAll(BerryBush.class, world.getSurroundingTiles(current, radius))) {
            Location location = world.getLocation(bush);
            int distance = distance(current, location);
            if (bush.isRipe() && isInsideTerritory(location) && distance < bestDistance) {
                closest = bush;
                bestDistance = distance;
            }
        }
        return closest;
    }

    /**
     * Moves to a random empty surrounding tile within the territory, with a 5% chance of moving without the territory restriction.
     * @param world The world in which the bear moves
     */
    private void performMove(World world) {
        if (NumberUtils.chancePercentage(5)) {
            performRandomMove(world);
            return;
        }
        Set<Location> possibleMoves = world.getEmptySurroundingTiles(world.getLocation(this));
        possibleMoves.removeIf(location -> !isInsideTerritory(location));
        Location next = CollectionUtils.randomSetElement(possibleMoves);
        if (next != null) {
            world.move(this, next);
            world.setCurrentLocation(next);
        }
    }

    /**
     * Moves to the empty surrounding tile within the territory that is closest to the target.
     * @param world The world in which the bear moves
     * @param target The location to move towards
     */
    private void performTerritoryMove(World world, Location target) {
        Location best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Location location : world.getEmptySurroundingTiles(world.getLocation(this))) {
            if (!isInsideTerritory(location)) continue;
            int distance = distance(location, target);
            if (distance < bestDistance) {
                best = location;
                bestDistance = distance;
            }
        }
        if (best != null) {
            world.move(this, best);
            world.setCurrentLocation(best);
        }
    }

    /**
     * Checks if a location is within the bear's territory.
     * @param location The location to check
     * @return True if the location is within the territory or no center is set, otherwise False
     */
    private boolean isInsideTerritory(Location location) {
        return territoryCenter == null || distance(territoryCenter, location) <= TERRITORY_RADIUS;
    }

    /**
     * Computes the grid distance between two locations, allowing diagonal movement.
     * @param from The original location
     * @param to The target location
     * @return The largest absolute difference between the x or y coordinates
     */
    private int distance(Location from, Location to) {
        return Math.max(Math.abs(from.getX() - to.getX()), Math.abs(from.getY() - to.getY()));
    }

    @Override
    protected double maxEnergy() {
        return MAX_ENERGY;
    }

    @Override
    protected double maxAge() {
        return MAX_AGE;
    }

    @Override
    protected double adultAge() {
        return MAX_AGE * 0.2;
    }

    /**
     * Determines the image of the bear based on its age.
     * @return The visual appearance of the bear in the simulation
     */
    @Override
    public DisplayInformation getInformation() {
        StringBuilder builder = new StringBuilder("bear");
        if (age < adultAge()) builder.append("-small");
        return new DisplayInformation(Color.GREEN, builder.toString(), true);
    }
}
