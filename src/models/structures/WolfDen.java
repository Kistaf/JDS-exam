package models.structures;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.NonBlocking;
import models.animals.Wolf;
import models.animals.WolfPack;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * A Wolfden is the hole where wolfs go to sleep and reproduce.
 * Only one wolfden is appointed to a wolfpack.
 */
public class WolfDen implements NonBlocking, DynamicDisplayInformationProvider {
    private List<Wolf> occupyingWolfs;

    /**
     * Initializes a wolfden
     */
    public WolfDen(){
        occupyingWolfs = new ArrayList<>();
    }

    /**
     * Gets the list of wolfs in the wolfden
     *
     * @return the list of occupying wolfs
     */
    public List<Wolf> getOccupyingWolfs() {
        return occupyingWolfs;
    }

    /**
     * Makes a givin wolf enter the wolfden.
     *
     * @param wolf the wolf to enter the den.
     */
    public void enter(Wolf wolf){
        if (occupyingWolfs.contains(wolf)) throw new IllegalArgumentException("Cannot enter when already inside");
        occupyingWolfs.add(wolf);
    }

    /**
     * Makes a givin wolf exit the wolfden.
     *
     * @param wolf the wolf to exit the den
     */
    public void exit(Wolf wolf){
        if (!occupyingWolfs.contains(wolf)) throw new IllegalArgumentException("Cannot exit when already outside");
        occupyingWolfs.remove(wolf);
    }

    /**
     * The method controlling the image of the rabbit on the map
     *
     * @return An abstraction used to determine the visual appearance of objects within the simulation.
     */
    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.DARK_GRAY, "hole");
    }
}
