package models.structures;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import models.animals.Rabbit;
import itumulator.world.NonBlocking;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The RabbitHole is a utility of Rabbits, which randomly
 * may create a RabbitHole if they don't already have one assigned.
 * RabbitHoles provide shelter for the rabbits during the night
 * and is also the place where they reproduce.
 */
public class RabbitHole implements Actor, NonBlocking, DynamicDisplayInformationProvider {
    private final List<Rabbit> rabbits;

    /**
     * Initialize a RabbitHole
     */
    public RabbitHole() {
        this.rabbits = new ArrayList<>();
    }

    /**
     * Act on each tick of the world simulation
     * @param world The world in which the RabbitHole needs to act in
     */
    @Override
    public void act(World world) {
        if (world.isDay()) {
            this.wakeUpRabbits(world);
        } else if (world.isNight()) {
            this.makeRabbitsSleep();
            this.reproduceRabbits(world);
        }
    }

    /**
     * Perform an add action, which adds a Rabbit to the list collection of the RabbitHole
     * @param rabbit The rabbit which should be added to the RabbitHole's List collection.
     */
    public void add(Rabbit rabbit) {
        this.rabbits.add(rabbit);
    }

    /**
     * Perform a remove action, which removes a Rabbit from the list collection of the RabbitHole
     * @param rabbit The rabbit which should be removed from the RabbitHole's List collection.
     */
    public void remove(Rabbit rabbit) {
        this.rabbits.remove(rabbit);
    }

    /**
     * Make every rabbit currently in the RabbitHole's list collection sleep
     */
    public void makeRabbitsSleep() {
        for (Rabbit rabbit : this.rabbits) {
            rabbit.sleep();
        }
    }

    /**
     * Make the rabbits currently in the RabbitHole, which are able to, reproduce
     */
    public void reproduceRabbits(World world) {
        Set<Rabbit> reproducibleRabbits = this.rabbits.stream()
                .filter(Rabbit::getCanReproduce)
                .collect(Collectors.toSet());
        if (reproducibleRabbits.size() <= 1) return;
        int reproductionCount = (int) Math.floor((double) reproducibleRabbits.size() / 2);
        for (int i = 0; i < reproductionCount; i++) {
            Rabbit rabbit = new Rabbit();
            world.add(rabbit);
            this.add(rabbit);
        }

        reproducibleRabbits.forEach(Rabbit::reproduceExhaust);
    }

    /**
     * Make the rabbits currently in the RabbitHole wake up and exit the RabbitHole one by one.
     */
    public void wakeUpRabbits(World world) {
        Location currentLoc = world.getLocation(this);
        for (Rabbit rabbit : new ArrayList<>(this.rabbits)) {
            if (world.isTileEmpty(currentLoc)) {
                rabbit.exitRabbitHole(world, currentLoc);
                this.remove(rabbit);
            }
        }
    }

    /**
     * Returns the list of rabbits currently sleeping in the Rabbit Hole
     * @return A list of {@link Rabbit}'s sleeping in the rabbit hole
     */
    public List<Rabbit> getRabbits() {
        return List.copyOf(this.rabbits);
    }

    /**
     * The method controlling the image of the rabbit hole on the map
     * @return An abstraction used to determine the visual appearance of objects within the simulation.
     */
    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.blue, "hole-small");
    }
}
