package models.animals;

import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import models.structures.Carcass;
import utils.LocationUtils;
import utils.NumberUtils;

import java.util.HashSet;
import java.util.Set;

public abstract class Animal implements Actor {
    protected double age = 0;
    protected double energy;

    /**
     * Act on each tick of the world simulation
     * @param world The world in which the Animal needs to act in
     */
    @Override
    public void act(World world) {
        if (!world.contains(this)) return;

        if (world.isDay()) this.performDayTasks(world);
        else this.performNightTasks(world);

        age += 0.25;
        this.decreaseEnergy(0.35);
        if (age >= this.maxAge() || energy <= 0) this.performDeath(world);
    }


    /**
     * Perform a random move to any of the surrounding tiles of the current location of the animal
     * @param world The world in which the Animal acts in
     */
    protected void performRandomMove(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Location newLocation = LocationUtils.randomSurroundingFreeTile(world);
        if (newLocation == null) return;
        world.move(this, newLocation);
        world.setCurrentLocation(newLocation);
    }

    /**
     * Perform a calculated move towards a target location with a fallback to a random move instead
     * @param world The world in which the Animal acts in
     * @param targetLoc The location of the target which the next move should be based on
     */
    protected void performMoveTowardsTarget(World world, Location targetLoc) {
        try {
            Location nextLoc = LocationUtils.computeNextBestTile(world, world.getLocation(this), targetLoc);
            world.move(this, nextLoc);
            world.setCurrentLocation(nextLoc);
        } catch (RuntimeException e) {
            this.performRandomMove(world);
        }
    }

    /**
     * Decrease the energy of the animal by some amount with a guarded minimum of energy to prevent negative energy
     * @param decreaseBy The amount of energy to decrease the animal's energy buffer by
     */
    protected void decreaseEnergy(double decreaseBy) {
        this.energy = Math.max(0, this.energy - decreaseBy);
    }

    /**
     * Increase the energy of the animal by some amount with a guarded maximum of energy based on
     * the animal's {@code maxEnergy} implementation
     * @param increaseBy The amount of energy to increase the animal's energy buffer by
     */
    protected void increaseEnergy(double increaseBy) {
        this.energy = Math.min(this.maxEnergy(), this.energy + increaseBy);
    }

    /**
     * Perform a sequence of death events for the animal, which deletes it from the simulation & spawns a carcass
     * @param world The world in which the Animal acts in
     */
    protected void performDeath(World world) {
        Location currLocation = null;
        if (world.isOnTile(this)) currLocation = world.getLocation(this);
        world.delete(this);
        spawnCarcass(world, (int) this.maxEnergy(), currLocation);
    }

    /**
     * Retrieve all animals of the same specie of the Animal within a certain radius at a given location
     * @param world The world in which the Animal acts
     * @param location The location to base the retrieval on
     * @param radius The radius around the {@code location} to retrieve animals from
     * @return A Set of Animals of the same specie as the Animal.
    */
    protected Set<Animal> sameSpeciesNearby(World world, Location location, int radius) {
        Set<Animal> same = new HashSet<>();
        for (Animal animal : world.getAll(Animal.class, world.getSurroundingTiles(location, radius))) {
            if (animal != this && animal.getClass() == getClass()) same.add(animal);
        }
        return same;
    }

    /**
     * Retrieve all animals of a different specie than the Animal at a given location
     * @param world The world in which the Animal acts
     * @param location The location to base the retrieval on
     * @return A Set of Animals all different species than the Animal
     */
    protected Set<Animal> differentSpeciesNearby(World world, Location location) {
        Set<Animal> same = new HashSet<>();
        for (Animal animal : world.getAll(Animal.class, world.getSurroundingTiles(location))) {
            if (animal != this && animal.getClass() != getClass()) same.add(animal);
        }
        return same;
    }

    /**
     * The method called whenever the Animal must perform its day tasks
     * @param world The world in which the Animal acts
     */
    protected abstract void performDayTasks(World world);

    /**
     * The method called whenever the Animal must perform its night tasks
     * @param world The world in which the Animal acts
     */
    protected abstract void performNightTasks(World world);

    /**
     * The method called whenever the Animal must perform its eating sequence
     * @param world The world in which the Animal acts
     */
    protected abstract void performEat(World world);

    /**
     * The method called whenever the Animal must declare its maximum reachable energy level
     * @return The energy level which an animal cannot exceed
     */
    protected abstract double maxEnergy();

    /**
     * The method called whenever an animal must declare its maximum reachable age
     * @return The age which an animal cannot exceed
     */
    protected abstract double maxAge();

    /**
     * The method called whenever an animal must declare its cut-off point between baby & adult
     * @return The age from which an animal is considered an adult
     */
    protected abstract double adultAge();

    /**
     * The method returns an animals current age
     * @return The age of the animal
     */
    public double getAge() {
        return age;
    }

    /**
     * The method returns an animals current energy level
     * @return The energy level of the animal
     */
    public double getEnergy() {
        return energy;
    }

    /**
     * Spawn a carcass with a pre-defined starting energy and location
     * @param world The world in which the carcass should be spawned
     * @param startingEnergy The energy which the carcass should spawn with
     * @param location The location which the carcass should spawn at
     */
    private void spawnCarcass(World world, int startingEnergy, Location location){
        if(location == null) return;
        Carcass carcass = new Carcass(startingEnergy);
        if (NumberUtils.chancePercentage(20)) {
            carcass.setInfected();
        }
        world.setTile(location, carcass);
    }
}
