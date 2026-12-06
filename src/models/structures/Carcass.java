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
import utils.NumberUtils;
import java.awt.*;
import java.util.List;

/**
 * A Carcass is the remains of dead animals and can be eaten by carnivores to replenish energy.
 */
public class Carcass implements Actor, Consumable, DynamicDisplayInformationProvider {
    private int maxEnergy;
    private int energy;
    private final int consumeEnergy = 5;
    private boolean isInfected;

    /**
     * Initializes a carcass with a given amount of energy.
     *
     * @param startEnergy the energy which the carcass starts with.
     */
    public Carcass(int startEnergy){
        energy = startEnergy;
        this.maxEnergy = startEnergy;
    }

    /**
     * The method called every step of the simulation.
     *
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {
        this.slowlySpoil(world);
    }

    /**
     * Decreases energy by a given amount until energy reaches 0.
     *
     * @param decreaseBy the amount of energy to decrease by.
     */
    private void decreaseEnergy(int decreaseBy){
        this.energy = Math.max(0, this.energy - decreaseBy);
    }

    /**
     * Sets the carcass to be infected and therefore spawn a fungi after decomposing.
     */
    public void setInfected() {
        this.isInfected = true;
    }

    /**
     * Decreases the energy of the carcass until it is less than or equal to zero in which case it is destroyed.
     *
     * @param world the world in which the carcass exists.
     */
    public void slowlySpoil(World world) {
        if (energy <= 0) {
            this.destroy(world);
        } else {
            this.decreaseEnergy(consumeEnergy);
        }
    }

    /**
     * Deletes the carcass from the world and spawns a fungi if infected, or with a 20% chance if not infected, and the carcass was on the map.
     *
     * @param world the world in which the carcass exists.
     */
    public void destroy(World world) {
        Location currLocation = null;
        if (world.isOnTile(this)) currLocation = world.getLocation(this);
        world.delete(this);
        if ((NumberUtils.chancePercentage(20) || this.isInfected) && currLocation != null) {
            Fungi fungi = new Fungi(this.maxEnergy);
            world.setTile(currLocation, fungi);
        }
    }

    /**
     * Gets the energy for eating the carcass.
     *
     * @return the consumption energy or the carcasses current energy. Whichever is the smallest value.
     */
    @Override
    public double getEnergyValue() {
        int temp = energy;
        return Math.min(temp, consumeEnergy);
    }

    /**
     * Decreases the energy of the carcass when eaten and then destroys the carcass if energy is less than or equal to zero.
     *
     * @param world the world in which the carcass exists.
     */
    @Override
    public void consume(World world) {
        this.decreaseEnergy(consumeEnergy);
        if(energy <= 0){
            this.destroy(world);
        }
    }

    /**
     * Gets a list of the animals who can consume this carcass.
     *
     * @return a list consisting of wolf and bear class types.
     */
    @Override
    public List<Object> consumableBy() {
        return List.of(Wolf.class, Bear.class);
    }

    /**
     * Gets the current energy of the carcass.
     *
     * @return the energy of the carcass.
     */
    public int getEnergy() {
        return energy;
    }

    /**
     * Gets the infected status of the carcass.
     *
     * @return True if infected and False if not.
     */
    public boolean isInfected() {
        return isInfected;
    }

    /**
     * The method controlling the image of the rabbit on the map
     *
     * @return An abstraction used to determine the visual appearance of objects within the simulation.
     */
    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.BLACK, "carcass");
    }
}
