package utils;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import models.animals.Rabbit;
import models.plants.Grass;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CollectionUtilsTest {
    private World world;

    @BeforeEach
    void setUp() {
        Program program = new Program(10, 800, 800);
        world = program.getWorld();

        Rabbit dummyRabbitA = new Rabbit();
        Rabbit dummyRabbitB = new Rabbit();
        world.add(dummyRabbitA);
        world.add(dummyRabbitB);
    }

    @Test
    void randomSetElementReturnsRandomElement() {
        Set<String> testSet = Set.of("Test1", "Test2", "Test3");
        String randomSetElement = CollectionUtils.randomSetElement(testSet);
        assertTrue(testSet.contains(randomSetElement));
    }

    @Test
    void randomSetElementReturnsOnlyElementInSet() {
        Set<String> testSet = Set.of("Test1");
        String randomSetElement = CollectionUtils.randomSetElement(testSet);
        assertEquals("Test1", randomSetElement);
    }

    @Test
    void randomSetElementReturnsNullWithEmptySet() {
        Set<String> testSet = Set.of();
        String randomSetElement = CollectionUtils.randomSetElement(testSet);
        assertNull(randomSetElement);
    }

    @Test
    void randomListElementReturnsRandomElement() {
        List<String> testList = List.of("Test1", "Test2", "Test3");
        String randomListElement = CollectionUtils.randomListElement(testList);
        assertTrue(testList.contains(randomListElement));
    }

    @Test
    void randomListElementReturnsOnlyElementInList() {
        List<String> testList = List.of("Test1");
        String randomListElement = CollectionUtils.randomListElement(testList);
        assertEquals("Test1", randomListElement);
    }

    @Test
    void randomListElementReturnsNullWithEmptyList() {
        List<String> testList = List.of();
        String randomListElement = CollectionUtils.randomListElement(testList);
        assertNull(randomListElement);
    }

    @Test
    void allEntitiesOfTypeReturnsExpectedValue() {
        assertEquals(2, CollectionUtils.allEntitiesOfType(world, Rabbit.class).size());
        assertEquals(0, CollectionUtils.allEntitiesOfType(world, Grass.class).size());
    }
}