package models.structures;

import interfaces.Consumable;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import models.animals.Bear;
import models.animals.Wolf;
import models.plants.Fungi;
import utils.LocationUtils;
import utils.NumberUtils;

import java.awt.*;
import java.util.List;

public class Carcass implements Actor, Consumable, DynamicDisplayInformationProvider {
    private int maxEnergy;
    private int energy;
    private final int consumeEnergy = 5;
    private boolean isInfected;

    public Carcass(int startEnergy){
        energy = startEnergy;
        this.maxEnergy = startEnergy;
    }

    public Carcass(int startEnergy, int spoilRate){
        energy = startEnergy;
        this.maxEnergy = startEnergy;
    }


    @Override
    public void act(World world) {
        this.slowlySpoil(world);
    }

    private void decreaseEnergy(int decreaseBy){
        this.energy = Math.max(0, this.energy - decreaseBy);
    }


    public void setInfected() {
        this.isInfected = true;
    }

    public void slowlySpoil(World world) {
        if (energy <= 0) {
            this.destroy(world);
        } else {
            this.decreaseEnergy(consumeEnergy);
        }
    }

    // TODO: Test that the fungi can't attempt to spawn on a hole
    public void destroy(World world) {
        Location currLocation = world.getCurrentLocation();
        world.delete(this);
        if (NumberUtils.chancePercentage(20) || this.isInfected) {
            Fungi fungi = new Fungi(this.maxEnergy);
            if (world.getNonBlocking(currLocation) != null) {
                currLocation = LocationUtils.randomSurroundingNonBlockingFreeTile(world);
            }
            world.setTile(currLocation, fungi);
        }
    }

    @Override
    public double getEnergyValue() {
        int temp = energy;
        return Math.min(temp, consumeEnergy);
    }

    @Override
    public void consume(World world) {
        this.decreaseEnergy(consumeEnergy);
        if(energy <= 0){
            this.destroy(world);
        }
    }

    @Override
    public List<Object> consumableBy() {
        return List.of(Wolf.class, Bear.class);
    }

    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.BLACK, "carcass");
    }
}
