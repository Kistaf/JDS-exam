package models.animals;

import itumulator.world.World;
import models.structures.WolfDen;

import java.util.ArrayList;
import java.util.List;

/**
 * A Wolfpack is a group of wolfs who are on the same team.
 * Wolfs in the same wolfpack follows, reproduces and hunts with each other.
 */
public class WolfPack {
    private List<Wolf> wolfs;
    private WolfDen wolfDen;
    private Animal prey;

    /**
     * initializes a Wolfpack.
     */
    public WolfPack() {
        wolfs = new ArrayList<>();
        wolfDen = null;
        prey = null;
    }

    /**
     * Updates the status of the prey. Used to set prey to null when they die.
     *
     * @param world the world in which the prey exists.
     */
    public void updatePrayStatus(World world){
        if (prey != null && !world.contains(prey)){
            setPrey(null);
        }
    }

    /**
     * Adds a wolf to this wolfpack.
     *
     * @param wolf the wolf which is to be added.
     */
    public void addWolf(Wolf wolf){
        wolfs.add(wolf);
        wolf.setBoundPack(this);
    }

    /**
     * Removes a specific wolf from this wolfpack.
     *
     * @param wolf the wolf which is to be removed.
     */
    public void removeWolf(Wolf wolf){
        if (!wolfs.contains(wolf)) throw new IllegalArgumentException("Cannot remove wolf as it is not a part of this wolfpack");
        wolfs.remove(wolf);
        wolf.setBoundPack(null);
    }

    /**
     * Gets the list of wolfs in this wolfpack
     *
     * @return the list of wolfs in this wolfpack
     */
    public List<Wolf> getWolfs() {
        return wolfs;
    }

    /**
     * Gets the wolfden of this wolfpack
     *
     * @return the wolfden of this wolfpack
     */
    public WolfDen getWolfDen() {
        return wolfDen;
    }

    /**
     * Sets the wolfden of this wolfpack
     */
    public void setWolfDen(WolfDen wolfDen) {
        this.wolfDen = wolfDen;
    }

    /**
     * Gets the prey of this wolfpack
     *
     * @return the prey of this wolfpack
     */
    public Animal getPrey() {
        return prey;
    }

    /**
     * Sets the prey of this wolfpack
     */
    public void setPrey(Animal prey) {
        this.prey = prey;
    }

}
