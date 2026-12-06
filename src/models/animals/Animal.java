package models.animals;

import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import models.structures.Carcass;
import utils.CollectionUtils;
import utils.LocationUtils;
import utils.NumberUtils;

import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public abstract class Animal implements Actor {
    protected double age = 0;
    protected double energy;

    @Override
    public void act(World world) {
        if (!world.contains(this)) return;

        if (world.isDay()) this.performDayTasks(world);
        else this.performNightTasks(world);

        age += 0.25;
        this.decreaseEnergy(0.35);
        if (age >= this.maxAge() || energy <= 0) this.die(world);
    }

    protected abstract void performDayTasks(World world);

    protected abstract void performNightTasks(World world);

    protected abstract void performEat(World world);

    protected void performRandomMove(World world) {
        Location newLocation = LocationUtils.randomSurroundingFreeTile(world);
        if (newLocation == null) return;
        world.move(this, newLocation);
        world.setCurrentLocation(newLocation);
    }

    protected void performMoveTowardsTarget(World world, Location targetLoc) {
        try {
            Location nextLoc = LocationUtils.computeNextBestTile(world, world.getLocation(this), targetLoc);
            world.move(this, nextLoc);
            world.setCurrentLocation(nextLoc);
        } catch (RuntimeException e) {
            this.performRandomMove(world);
        }
    }

    protected void decreaseEnergy(double decreaseBy) {
        this.energy = Math.max(0, this.energy - decreaseBy);
    }

    protected void increaseEnergy(double increaseBy) {
        this.energy = Math.min(this.maxEnergy(), this.energy + increaseBy);
    }

    protected void die(World world) {
        world.delete(this);
        spawnCarcass(world, (int) this.maxEnergy(), world.getCurrentLocation());
    }

    protected Set<Animal> sameSpeciesNearby(World world, Location location, int radius) {
        Set<Animal> same = new HashSet<>();
        for (Animal animal : world.getAll(Animal.class, world.getSurroundingTiles(location, radius))) {
            if (animal != this && animal.getClass() == getClass()) same.add(animal);
        }
        return same;
    }

    protected Set<Animal> differentSpeciesNearby(World world, Location location) {
        Set<Animal> same = new HashSet<>();
        for (Animal animal : world.getAll(Animal.class, world.getSurroundingTiles(location))) {
            if (animal != this && animal.getClass() != getClass()) same.add(animal);
        }
        return same;
    }

    private void spawnCarcass(World world, int startingEnergy, Location location){
        if(location == null) return;
        Carcass carcass = new Carcass(startingEnergy);
        if (NumberUtils.chancePercentage(20)) {
            carcass.setInfected();
        }
        world.setTile(location, carcass);
    }

    public abstract double maxEnergy();

    public abstract double maxAge();

    public abstract double adultAge();


}
