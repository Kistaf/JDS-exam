package models.structures;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.animals.Rabbit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class RabbitHoleTest {
    private World world;
    private RabbitHole hole;
    private Rabbit dummyRabbit1;
    private Rabbit dummyRabbit2;
    private Program program;

    @BeforeEach
    void setUp() {
        program = new Program(10, 800, 200);
        world = program.getWorld();

        hole = new RabbitHole();
        dummyRabbit1 = new Rabbit(10, 15, 0);
        dummyRabbit2 = new Rabbit(10, 15, 0);
        world.add(dummyRabbit1);
        world.add(dummyRabbit2);
        hole.add(dummyRabbit1);
        hole.add(dummyRabbit2);
        world.setTile(new Location(1, 1), hole);
    }

    @Test
    void getRabbitsReturnsExpectedSize() {
        assertEquals(2, hole.getRabbits().size());
    }

    @Test
    void addingARabbitIncreasesTheSize() {
        assertEquals(2, hole.getRabbits().size());
        hole.add(new Rabbit());
        assertEquals(3, hole.getRabbits().size());
    }

    @Test
    void removingARabbitDecreasesTheSize() {
        assertEquals(2, hole.getRabbits().size());
        hole.remove(dummyRabbit1);
        assertEquals(1, hole.getRabbits().size());
    }

    @Test
    void makingRabbitsSleepAffectsTheRabbits() {
        double preSleepSum = hole.getRabbits().stream().mapToDouble(Rabbit::getEnergy).sum();
        hole.makeRabbitsSleep();
        double postSleepSum = hole.getRabbits().stream().mapToDouble(Rabbit::getEnergy).sum();
        assertTrue(postSleepSum > preSleepSum);
    }

    @Test
    void reproducingCreatesTheCorrectAmountOfRabbits() {
        Rabbit rabbitThatCantReproduce = new Rabbit();
        world.add(rabbitThatCantReproduce);
        hole.add(rabbitThatCantReproduce);

        assertEquals(3, hole.getRabbits().size());
        hole.reproduceRabbits(world);
        assertEquals(4, hole.getRabbits().size());
    }

    @Test
    void wakingUpRabbitsReleasesASlotEachActingTick() {
        assertEquals(2, hole.getRabbits().size());

        hole.wakeUpRabbits(world);
        assertEquals(1, hole.getRabbits().size());
        program.simulate();

        hole.wakeUpRabbits(world);
        assertTrue(hole.getRabbits().isEmpty());
    }
}