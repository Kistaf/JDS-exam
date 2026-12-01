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

    public Bear() {
        this(null);
    }

    public Bear(Location territoryCenter) {
        this.territoryCenter = territoryCenter;
        energy = MAX_ENERGY * 0.85;
        age = 0;
        imageKey = "bear";
    }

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

    private void performHunt(World world, Animal prey) {
        Location preyLocation = world.getLocation(prey);
        if (distance(world.getLocation(this), preyLocation) <= 1) {
            prey.decreaseEnergy(atkDmg);
            if (prey.energy <= 0) {
                prey.die(world);
                world.setCurrentLocation(world.getLocation(this));
                performEat(world);
            }
        } else {
            performTerritoryMove(world, preyLocation);
        }
    }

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

    private boolean isInsideTerritory(Location location) {
        return territoryCenter == null || distance(territoryCenter, location) <= TERRITORY_RADIUS;
    }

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

    @Override
    public DisplayInformation getInformation() {
        StringBuilder builder = new StringBuilder(imageKey);
        if (age < adultAge()) builder.append("-small");
        return new DisplayInformation(Color.GREEN, builder.toString(), true);
    }
}
