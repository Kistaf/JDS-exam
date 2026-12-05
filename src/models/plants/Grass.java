package models.plants;

import interfaces.Consumable;
import interfaces.NonBlockingDestroyable;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import models.animals.Rabbit;
import utils.LocationUtils;
import utils.NumberUtils;

import java.awt.*;
import java.util.List;

public class Grass implements Actor, Consumable, NonBlockingDestroyable, DynamicDisplayInformationProvider {
    private double energy;

    public Grass(int initialEnergy) {
        this.energy = initialEnergy;
    }

    @Override
    public void act(World world) {
        if (world.isDay()) {
            attemptSpread(world);
        }
    }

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

    @Override
    public void consume(World world) {
        world.delete(this);
    }

    @Override
    public List<Object> consumableBy() {
        return List.of(Rabbit.class);
    }

    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.GREEN, "grass");
    }
}

