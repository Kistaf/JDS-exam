package models.structures;

import interfaces.Consumable;
import itumulator.simulator.Actor;
import itumulator.world.World;
import models.animals.Bear;
import models.animals.Wolf;
import models.plants.Fungi;
import utils.NumberUtils;

import java.util.List;

public class Carcass implements Actor, Consumable {
    private int maxEnergy;
    private int energy;
    private int spoilRate;
    private final int consumeEnergy = 10;
    private boolean isInfected;

    public Carcass(int startEnergy){
        energy = startEnergy;
        this.maxEnergy = startEnergy;
        spoilRate = 1;
    }

    public Carcass(int startEnergy, int spoilRate){
        energy = startEnergy;
        this.maxEnergy = startEnergy;
        this.spoilRate = spoilRate;
    }


    @Override
    public void act(World world)
    {
        decreaseEnergy(spoilRate);
        consume(world);
    }

    private void decreaseEnergy(int decreaseBy){
        this.energy = Math.max(0, this.energy - decreaseBy);
    }


    public void setInfected() {
        this.isInfected = true;
    }

    @Override
    public double getEnergyValue() {
        int temp = energy;
        decreaseEnergy(consumeEnergy);
        return Math.min(temp, consumeEnergy);
    }

    @Override
    public void consume(World world) {
        if(energy <= 0){
            world.delete(this);
            if (NumberUtils.chancePercentage(20) || this.isInfected) {
                Fungi fungi = new Fungi(this.maxEnergy);
                world.setTile(world.getCurrentLocation(), fungi);
            }
        }
    }

    @Override
    public List<Object> consumableBy() {
        return List.of(Wolf.class, Bear.class);
    }
}
