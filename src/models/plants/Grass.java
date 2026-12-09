package models.plants;

import interfaces.Consumable;
import interfaces.NonBlockingDestroyable;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import models.animals.Bear;
import models.animals.Rabbit;
import utils.LocationUtils;
import utils.NumberUtils;

import java.awt.*;
import java.util.List;

public class Grass implements Actor, Consumable, NonBlockingDestroyable, DynamicDisplayInformationProvider {
    private double energy;

    /**
     * Initializes grass with a given amount of energy.
     * @param initialEnergy The energy received by an animal consuming the grass
     */
    public Grass(int initialEnergy) {
        this.energy = initialEnergy;
    }

    /**
     * Attempts to spread grass on each tick during the day.
     * @param world The world in which the grass acts
     */
    @Override
    public void act(World world) {
        if (world.isDay()) {
            attemptSpread(world);
        }
    }

    /**
     * Attempts to spread grass with a 20% chance if grass covers less than 20% of the world.
     * @param world The world in which the grass spreads
     */
    private void attemptSpread(World world) {
        // save some memory by limiting how much grass the world can hold.
        double currentGrassAmount = world.getEntities().keySet().stream()
                .filter(e -> e.getClass() == Grass.class)
                .count();

        int worldSize = world.getSize();
        double grassTakingUpPercentage = (currentGrassAmount / (worldSize * worldSize));
        if (grassTakingUpPercentage >= 0.20) return;
        boolean success = NumberUtils.chancePercentage(20);
        if (success) spread(world);
    }

    /**
     * Spreads a new grass with 2 energy to a random surrounding tile if it contains no entities.
     * @param world The world in which the grass spreads
     */
    public void spread(World world) {
        Location spreadLoc = LocationUtils.randomSurroundingNonBlockingFreeTile(world);
        if (spreadLoc == null) return;
        if (world.isTileEmpty(spreadLoc)) {
            Grass grass = new Grass(2);
            world.setTile(spreadLoc, grass);
        }
    }

    @Override
    public double getEnergyValue() {
        return this.energy;
    }

    /**
     * Deletes the grass from the world when consumed.
     * @param world The world in which the grass exists
     */
    @Override
    public void consume(World world) {
        world.delete(this);
    }

    /**
     * Specifies which animals are allowed to consume grass.
     * @return A list containing the Rabbit class
     */
    @Override
    public List<Object> consumableBy() {
        return List.of(Rabbit.class, Bear.class);
    }

    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.GREEN, "grass");
    }
}

