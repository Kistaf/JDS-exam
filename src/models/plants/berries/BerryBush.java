package models.plants.berries;

import enums.Berry;
import interfaces.Consumable;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;
import models.animals.Bear;

import java.awt.*;
import java.util.List;

/**
 * BerryBushes are a food type for specific animals.
 * They provide å renewable source of energy.
 */
public abstract class BerryBush implements Actor, Consumable, DynamicDisplayInformationProvider {
    protected Berry stage = Berry.DORMANT;
    protected int ripeCooldown = 20;
    protected double energy;

    /**
     * Initializes a BerryBush
     * @param energy The amount of energy a bush should reward an entity consuming it
     */
    public BerryBush(double energy) {
        this.energy = energy;
    }

    /**
     * Act on each tick of the world simulation
     * @param world the world in which the rabbit needs to act
     */
    @Override
    public void act(World world) {
        if (this.stage == Berry.DORMANT && world.isDay()) {
            if (this.ripeCooldown == 0) this.stage = Berry.RIPE;
            else this.ripeCooldown = Math.max(0, this.ripeCooldown - 1);
        }
    }

    /**
     * Checks if a BerryBush is currently ripe
     * @return True if the BerryBush is ripe, otherwise False
     */
    public boolean isRipe() {
        return this.stage == Berry.RIPE;
    }

    /**
     * Checks the energy level which the BerryBush is worth
     * @return The energy level of the BerryBush
     */
    @Override
    public double getEnergyValue() {
        return this.energy;
    }

    /**
     * Performs a consume action changing the state of the BerryBush & setting it on cooldown
     */
    @Override
    public void consume(World world) {
        this.stage = Berry.DORMANT;
        this.ripeCooldown = 20;
    }

    /**
     * Checks which classes may consume a BerryBush
     * @return A list collection of all classes which may consume a BerryBush
     */
    @Override
    public List<Object> consumableBy() {
        return List.of(Bear.class);
    }

    /**
     * The method controlling the image of the rabbit on the map
     * @return An abstraction used to determine the visual appearance of objects within the simulation.
     */
    @Override
    public DisplayInformation getInformation() {
        StringBuilder builder = new StringBuilder("bush");
        if (this.stage == Berry.RIPE) builder.append("-berries");
        return new DisplayInformation(Color.GREEN, builder.toString());
    }
}
