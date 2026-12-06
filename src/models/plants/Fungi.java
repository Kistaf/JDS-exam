package models.plants;

import interfaces.NonBlockingDestroyable;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import models.structures.Carcass;
import utils.NumberUtils;

import java.awt.*;
import java.util.List;

/**
 * Fungi is an object on the map which is spawned after a carcass infected with spores is decomposed.
 * Fungi survive for longer if there exists nearby carcasses and it them with spores.
 */
public class Fungi implements Actor, DynamicDisplayInformationProvider {
    private double energy;
    private final int SEARCH_RADIUS = 3;

    /**
     * Initializes a Fungi with energy equal to 80% of the given energy.
     *
     * @param carcassMaxEnergy the energy of the infected carcass which will spawn fungi.
     */
    public Fungi(int carcassMaxEnergy) {
        this.energy = carcassMaxEnergy * 0.8;
    }

    /**
     * The method called during each step of the simulation. The fungi's energy decreases and it tries to infect nearby carcasses.
     *
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {
        this.decreaseEnergy(world);
        this.infect(world);
    }

    /**
     * Decreases the energy of the fungi by 1 if no carcasses are nearby or 0.33 if there are carcasses nearby.
     *
     * @param world the world in which the fungi exist.
     */
    public void decreaseEnergy(World world) {
        if (this.energy <= 0) {
            world.delete(this);
            return;
        }

        List<Location> nearbyCarcassLocations = this.detectNearbyCarcassLocations(world);

        if (nearbyCarcassLocations.isEmpty()) this.energy -= 1;
        else this.energy -= 0.33;
    }

    /**
     * Detects nearby carcasses and has a 5% chance to infect them with spores.
     *
     * @param world the world in which the fungi exist.
     */
    public void infect(World world) {
        List<Location> nearbyCarcassLocations = this.detectNearbyCarcassLocations(world);
        if (nearbyCarcassLocations.isEmpty()) return;

        if (NumberUtils.chancePercentage(5)) {
            nearbyCarcassLocations.forEach(loc -> ((Carcass) world.getTile(loc)).setInfected());
        }

    }

    /**
     * Detects nearby carcasses within a radius of 3 tiles and returns the location of said carcasses.
     *
     * @param world the world in which the fungi exist.
     * @return A list of locations.
     */
    private List<Location> detectNearbyCarcassLocations(World world) {
        Location currLocation = world.getCurrentLocation();
        return world.getSurroundingTiles(currLocation, this.SEARCH_RADIUS).stream()
                .filter(loc -> !world.isTileEmpty(loc))
                .filter(loc -> world.getTile(loc).getClass().equals(Carcass.class))
                .toList();
    }

    /**
     * Gets the energy of the fungi.
     *
     * @return the energy of the fungi.
     */
    public double getEnergy() {
        return energy;
    }

    /**
     * The method controlling the image of the rabbit on the map
     *
     * @return An abstraction used to determine the visual appearance of objects within the simulation.
     */
    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.GREEN, "fungi");
    }
}
