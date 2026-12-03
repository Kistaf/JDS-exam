package models.plants.berries;

import enums.Berry;
import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.animals.Bear;
import models.animals.Rabbit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BerryBushTest {
    private World world;
    private BerryBush berryBush;

    @BeforeEach
    void setUp() {
        Program program = new Program(10, 800, 200);
        world = program.getWorld();

        berryBush = new BerryBush(10);
        world.setTile(new Location(1, 1), berryBush);
    }

    @Test
    void isRipeReturnsExpectedValue() {
        assertFalse(berryBush.isRipe());
        for (int i = 0; i < 21; i++) {
            berryBush.act(world);
        }
        assertTrue(berryBush.isRipe());
    }

    @Test
    void getEnergyValueReturnsExpectedValue() {
        assertEquals(10, berryBush.getEnergyValue());
    }

    @Test
    void consumeSetsBerryBushAsDormant() {
        for (int i = 0; i < 21; i++) {
            berryBush.act(world);
        }
        assertTrue(berryBush.isRipe());
        berryBush.consume(world);
        assertEquals(Berry.DORMANT, berryBush.stage);
        assertEquals(20, berryBush.ripeCooldown);
    }

    @Test
    void consumableByReturnsCorrectList() {
        assertEquals(List.of(Bear.class), berryBush.consumableBy());
    }
}