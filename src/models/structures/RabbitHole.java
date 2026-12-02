package models.structures;

import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import models.animals.Rabbit;
import itumulator.world.NonBlocking;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class RabbitHole implements Actor, NonBlocking {
    private final List<Rabbit> rabbits;

    public RabbitHole() {
        this.rabbits = new ArrayList<>();
    }

    @Override
    public void act(World world) {
        if (world.isDay()) {
            this.wakeUpRabbits(world);
        } else if (world.isNight()) {
            this.makeRabbitsSleep();
            this.reproduceRabbits(world);
        }
    }


    public void add(Rabbit rabbit) {
        this.rabbits.add(rabbit);
    }

    public void remove(Rabbit rabbit) {
        this.rabbits.remove(rabbit);
    }

    public void makeRabbitsSleep() {
        for (Rabbit rabbit : this.rabbits) {
            rabbit.sleep();
        }
    }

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

    public void wakeUpRabbits(World world) {
        Location currentLoc = world.getLocation(this);
        for (Rabbit rabbit : new ArrayList<>(this.rabbits)) {
            if (world.isTileEmpty(currentLoc)) {
                rabbit.exitRabbitHole(world, currentLoc);
                this.remove(rabbit);
            }
        }
    }
}
