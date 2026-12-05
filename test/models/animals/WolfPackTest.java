package models.animals;

import itumulator.executable.Program;
import itumulator.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WolfPackTest {
    private Program program;
    private World world;
    private WolfPack wolfPack;

    @BeforeEach
    void setUp() {
        program = new Program(10, 800, 200);
        world = program.getWorld();
        wolfPack = new WolfPack();
    }

    @Test
    void checkPrayStatusWhenPreyIsNull() {
    }

    @Test
    void checkPrayStatusWhenPreyIsOnMap() {
    }

    @Test
    void checkPrayStatusWhenPreyIsOffMap() {
    }

    @Test
    void addWolfWhenNoWolfs() {
    }

    @Test
    void addWolfWhenOneWolf() {
    }

    @Test
    void addWolfWhenTwoWolfs() {
    }

    @Test
    void removeWolfWhenNoWolfs() {
    }

    @Test
    void removeWolfWhenOneWolf() {
    }

    @Test
    void removeWolfWhenTwoWolfs() {
    }

    @Test
    void getWolfsWhenNull() {
    }

    @Test
    void getWolfsWhenEmpty() {
    }

    @Test
    void getWolfsWhenContainsOne() {
    }

    @Test
    void getWolfsWhenContainsTwo() {
    }

    @Test
    void getWolfDenWhenNull() {
    }

    @Test
    void getWolfDenWhenNotNull() {
    }

    @Test
    void setWolfDenToNull() {
    }

    @Test
    void setWolfDenToNotNull() {
    }

    @Test
    void getPreyWhenNull() {
    }

    @Test
    void getPreyWhenNotNull() {
    }

    @Test
    void setPreyToNull() {
    }

    @Test
    void setPreyToNotNull() {
    }
}