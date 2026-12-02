package models.plants;

import interfaces.NonBlockingDestroyable;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import models.structures.Carcass;
import utils.NumberUtils;

import java.awt.*;
import java.util.List;

public class Fungi implements Actor, DynamicDisplayInformationProvider, NonBlocking, NonBlockingDestroyable {
    private double energy;
    private final int SEARCH_RADIUS = 3;

    public Fungi(int carcassMaxEnergy) {
        this.energy = carcassMaxEnergy * 0.8;
    }

    @Override
    public void act(World world) {
        this.decreaseEnergy(world);
        this.infect(world);
    }

    public void decreaseEnergy(World world) {
        if (this.energy <= 0) {
            world.delete(this);
            return;
        }

        List<Location> nearbyCarcassLocations = this.detectNearbyCarcassLocations(world);

        if (nearbyCarcassLocations.isEmpty()) this.energy -= 1;
        else this.energy -= 0.33;
    }

    public void infect(World world) {
        List<Location> nearbyCarcassLocations = this.detectNearbyCarcassLocations(world);
        if (nearbyCarcassLocations.isEmpty()) return;

        if (NumberUtils.chancePercentage(5)) {
            nearbyCarcassLocations.forEach(loc -> ((Carcass) world.getTile(loc)).setInfected());
        }

    }


    private List<Location> detectNearbyCarcassLocations(World world) {
        Location currLocation = world.getCurrentLocation();
        return world.getSurroundingTiles(currLocation, this.SEARCH_RADIUS).stream()
                .filter(loc -> !world.isTileEmpty(loc))
                .filter(loc -> world.getTile(loc).getClass().equals(Carcass.class))
                .toList();
    }

    @Override
    public DisplayInformation getInformation() {
        StringBuilder builder = new StringBuilder("fungi");
        return new DisplayInformation(Color.GREEN, builder.toString());
    }
}
