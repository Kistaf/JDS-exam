package models.animals;

import exceptions.MissingTargetException;
import interfaces.Consumable;
import interfaces.NonBlockingDestroyable;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.Location;
import itumulator.world.World;
import models.plants.Grass;
import models.structures.RabbitHole;
import utils.CollectionUtils;
import utils.LocationUtils;
import utils.NumberUtils;

import java.awt.*;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Rabbits are an animal of the world simulation.
 * It wanders around the world looking for grass to eat,
 * dig holes and reproduce with other rabbits sharing the same RabbitHole.
 */
public class Rabbit extends Animal implements DynamicDisplayInformationProvider {
    private RabbitHole boundRabbitHole;
    private Object nightMovementTarget;
    private Object dayMovementTarget;
    private final double BASE_ENERGY = 30;
    private final double MIN_ENERGY = 10;
    private int reproductionCooldown = 20;

    /**
     * Initialize a base Rabbit
     */
    public Rabbit() {
        this.energy = BASE_ENERGY;
    }

    /**
     * Initialize a Rabbit with a pre-defined age, energy & reproduction cooldown
     */
    public Rabbit(double age, double energy, int reproductionCooldown) {
        this.age = age;
        this.energy = energy;
        this.reproductionCooldown = reproductionCooldown;
    }

    /**
     * Act on each tick of the world simulation
     * @param world The world in which the Rabbit needs to act in
     */
    @Override
    public void act(World world) {
        this.reproductionCooldown = Math.max(0, this.reproductionCooldown - 1);
        super.act(world);
    }

    /**
     * The method performs a rabbits daily tasks
     * @param world The world in which the rabbit acts
     */
    @Override
    protected void performDayTasks(World world) {
        if (!world.isOnTile(this)) return;
        this.nightMovementTarget = null;

        if (this.dayMovementTarget == null) {
            boolean searchForGrass = NumberUtils.chancePercentage(60);
            if (searchForGrass) {
                Set<Grass> grassSet = CollectionUtils.allEntitiesOfType(world, Grass.class);
                this.dayMovementTarget = CollectionUtils.randomSetElement(grassSet);
            } else { // stay close to desired mate for reproduction during the night
                Set<Rabbit> rabbitSet = CollectionUtils.allEntitiesOfType(world, Rabbit.class);
                this.dayMovementTarget = CollectionUtils.randomSetElement(rabbitSet);
            }
        }

        Location currentLoc = world.getLocation(this);

        try {
            if (this.dayMovementTarget == null) throw new MissingTargetException("The DayMovementTarget is null");
            Location targetLoc = world.getLocation(this.dayMovementTarget);
            Location nextLoc = LocationUtils.computeNextBestTile(world, currentLoc, targetLoc);
            world.move(this, nextLoc);
            world.setCurrentLocation(nextLoc);
        } catch (RuntimeException e) {
            this.performRandomMove(world);
        }

        this.performEat(world);
    }

    /**
     * The method performs a rabbits nightly tasks
     * @param world The world in which the rabbit acts
     */
    @Override
    protected void performNightTasks(World world) {
        if (!world.isOnTile(this)) return;

        this.dayMovementTarget = null;

        if (this.handleRabbitHoles(world)) return;

        // determine target for the night
        if (this.nightMovementTarget == null) {
            if (this.boundRabbitHole != null) this.nightMovementTarget = this.boundRabbitHole;
            else {
                Set<RabbitHole> holes = CollectionUtils.allEntitiesOfType(world, RabbitHole.class);
                this.nightMovementTarget = CollectionUtils.randomSetElement(holes);
            }
        }

        try {
            if (this.nightMovementTarget == null) throw new MissingTargetException("The NightMovementTarget is null");
            Location targetLoc = world.getLocation(this.nightMovementTarget);
            Location nextLoc = LocationUtils.computeNextBestTile(world, world.getCurrentLocation(), targetLoc);
            world.move(this, nextLoc);
            world.setCurrentLocation(nextLoc);
        } catch (RuntimeException e) {
            this.performRandomMove(world);
        }
    }


    /**
     * The method returns a rabbits current energy level
     * @return The energy level of the rabbit
     */
    public double getEnergy() {
        return this.energy;
    }

    /**
     * The method returns a rabbits max energy based on its current age
     * @return The max energy of the rabbit
     */
    @Override
    protected double maxEnergy() {
        return Math.max(this.MIN_ENERGY, this.BASE_ENERGY - this.age);
    }

    /**
     * The method returns the max age of the rabbit
     * @return The max age of the rabbit
     */
    @Override
    protected double maxAge() {
        return 50;
    }

    /**
     * Checks what is considered the adult-age for the rabbit
     * @return The age from which a rabbit is considered an adult.
     */
    @Override
    protected double adultAge() {
        return this.maxAge() * 0.20;
    }

    /**
     * Performs an eat attempt at the location of the rabbit.
     * @param world The world in which the rabbit acts in.
     */
    @Override
    public void performEat(World world) {
        if (this.energy >= this.maxEnergy()) return;

        Location currentLoc = world.getCurrentLocation();
        Object nonBlockingObj = world.getNonBlocking(currentLoc);
        if (nonBlockingObj == null) return;
        if (nonBlockingObj instanceof Consumable food) {
            double energyGain = food.getEnergyValue();
            if (!food.consumableBy().contains(Rabbit.class)) return;
            food.consume(world);
            this.increaseEnergy(energyGain);
        }
    }

    /**
     * Performs a hole-digging action at the location of the rabbit.
     * @param world The world in which the rabbit acts in.
     */
    public void digHole(World world) {
        Location currentLoc = world.getLocation(this);
        if (world.containsNonBlocking(currentLoc)) {
            Object existingNonBlocking = world.getNonBlocking(currentLoc);
            if (existingNonBlocking instanceof NonBlockingDestroyable)  {
                world.delete(existingNonBlocking);
            }
        }

        RabbitHole rabbitHole = new RabbitHole();
        world.setTile(currentLoc, rabbitHole);
        this.boundRabbitHole = rabbitHole;
        this.enterRabbitHole(world, rabbitHole);
    }

    /**
     * Performs a rabbit-hole entering action.
     * @param world The world in which the rabbit acts in.
     * @param hole The rabbit hole which the rabbit is to enter
     */
    public void enterRabbitHole(World world, RabbitHole hole) {
        hole.add(this);
        world.remove(this);
    }

    /**
     * Performs a rabbit-hole exiting action.
     * @param world The world in which the rabbit acts in.
     * @param loc The location where the rabbit should spawn after exiting the hole.
     */
    public void exitRabbitHole(World world, Location loc) {
        world.setTile(loc, this);
        world.setCurrentLocation(loc);
    }

    /**
     * Performs a reproduction exhaust for the rabbit decreasing its energy & setting it on cooldown.
     */
    public void reproduceExhaust() {
        this.decreaseEnergy(5);
        this.reproductionCooldown = 20;
    }

    /**
     * Checks if a rabbit is able to reproduce at this moment
     * @return True if the rabbit is able to reproduce at the moment, otherwise False.
     */
    public boolean getCanReproduce() {
        return this.MIN_ENERGY <= (this.energy - this.getReproductionEnergyRequired())
                && this.reproductionCooldown == 0
                && this.age >= this.adultAge();
    }

    /**
     * Checks the reproduction cooldown of the rabbit at this moment
     * @return The reproduction cooldown of the rabbit
     */
    public int getReproductionCooldown() {
        return this.reproductionCooldown;
    }

    /**
     * Checks if a rabbit is standing on top of a rabbit hole at its current location
     * @param world The world in which the rabbit acts
     * @return True if the rabbit is standing on a rabbit hole at the current location, False otherwise.
     */
    public boolean isStandingOnRabbitHole(World world) {
        Location currentLoc = world.getLocation(this);
        return world.getNonBlocking(currentLoc) instanceof RabbitHole;
    }

    /**
     * Performs a sleep action which results in some energy recovery
     */
    public void sleep() {
        double regainedEnergy = this.getSleepingEnergyRegainValue();
        this.increaseEnergy(regainedEnergy);
    }

    /**
     * Checks what energy level is required for the rabbit to be able to reproduce based on the rabbits maxEnergy
     * @return The energy level which is required for the rabbit to reproduce
     */
    public double getReproductionEnergyRequired() {
        return this.maxEnergy() * 0.2;
    }

    /**
     * Checks how much energy a rabbit will regain per tick its sleeping
     * @return The energy value which will be added to a rabbits energy pool per sleeping tick
     */
    public double getSleepingEnergyRegainValue() {
        return this.maxEnergy() * 0.01;
    }


    /**
     * Handles {@link RabbitHole} interactions during the night at the rabbits current location
     * @param world The world in which the rabbit acts
     * @return True if the rabbit has entered a {@link RabbitHole}, False otherwise
     */
    private boolean handleRabbitHoles(World world) {
        Location currentLoc = world.getLocation(this);

        if (isStandingOnRabbitHole(world)) {
            RabbitHole hole = (RabbitHole) world.getNonBlocking(currentLoc);
            this.enterRabbitHole(world, hole);
            return true;
        }

        if (this.boundRabbitHole == null && NumberUtils.chancePercentage(10)) {
            this.attemptRabbitHoleDigging(world);
            return this.boundRabbitHole != null;
        }

        return false;
    }


    /**
     * Performs a rabbit-hole digging attempt which has a chance of being successful
     * @param world The world in which the rabbit acts
     */
    private void attemptRabbitHoleDigging(World world) {
        boolean shouldDig = NumberUtils.chancePercentage(40);
        if (!shouldDig) return;
        this.digHole(world);
    }

    /**
     * The method controlling the image of the rabbit on the map
     * @return An abstraction used to determine the visual appearance of objects within the simulation.
     */
    @Override
    public DisplayInformation getInformation() {
        StringBuilder builder = new StringBuilder("rabbit");
        if (this.age >= this.adultAge()) builder.append("-large");
        else builder.append("-small");
        return new DisplayInformation(Color.GREEN, builder.toString());
    }

}
