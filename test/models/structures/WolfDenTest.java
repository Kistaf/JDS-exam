package models.structures;

import models.animals.Wolf;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WolfDenTest {
    WolfDen wolfDen;

    @BeforeEach
    void setUp() {
        wolfDen = new WolfDen();
    }

    @Test
    void getOccupyingWolfsWhenEmpty() {
        List<Wolf> wolfList = wolfDen.getOccupyingWolfs();

        assertTrue(wolfList.isEmpty());
    }

    @Test
    void getOccupyingWolfsWhenOneWolf() {
        wolfDen.enter(new Wolf());

        List<Wolf> wolfList = wolfDen.getOccupyingWolfs();

        assertFalse(wolfList.isEmpty());
        assertEquals(1, wolfList.size());
    }

    @Test
    void getOccupyingWolfsWhenTwoWolfs() {
        wolfDen.enter(new Wolf());
        wolfDen.enter(new Wolf());

        List<Wolf> wolfList = wolfDen.getOccupyingWolfs();

        assertFalse(wolfList.isEmpty());
        assertEquals(2, wolfList.size());
    }

    @Test
    void enterWhenEmpty() {
        Wolf wolf = new Wolf();

        wolfDen.enter(wolf);

        assertTrue(wolfDen.getOccupyingWolfs().contains(wolf));
        assertEquals(1, wolfDen.getOccupyingWolfs().size());
    }

    @Test
    void enterWhenOneWolf() {
        Wolf wolf = new Wolf();
        Wolf wolf2 = new Wolf();
        wolfDen.enter(wolf);

        wolfDen.enter(wolf2);

        assertTrue(wolfDen.getOccupyingWolfs().contains(wolf));
        assertTrue(wolfDen.getOccupyingWolfs().contains(wolf2));
        assertEquals(2, wolfDen.getOccupyingWolfs().size());
    }

    @Test
    void enterWhenTwoWolfs() {
        Wolf wolf = new Wolf();
        Wolf wolf2 = new Wolf();
        Wolf wolf3 = new Wolf();
        wolfDen.enter(wolf);
        wolfDen.enter(wolf2);

        wolfDen.enter(wolf3);

        assertTrue(wolfDen.getOccupyingWolfs().contains(wolf));
        assertTrue(wolfDen.getOccupyingWolfs().contains(wolf2));
        assertTrue(wolfDen.getOccupyingWolfs().contains(wolf3));
        assertEquals(3, wolfDen.getOccupyingWolfs().size());
    }

    @Test
    void enterWhenAlreadyInside() {
        Wolf wolf = new Wolf();
        wolfDen.enter(wolf);

        String message = null;
        try {
            wolfDen.enter(wolf);
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
        }

        assertEquals("Cannot enter when already inside", message);
        assertTrue(wolfDen.getOccupyingWolfs().contains(wolf));
    }

    @Test
    void exitWhenAlreadyOutside() {
        Wolf wolf = new Wolf();

        String message = null;
        try {
            wolfDen.exit(wolf);
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
        }

        assertEquals("Cannot exit when already outside", message);
        assertFalse(wolfDen.getOccupyingWolfs().contains(wolf));
    }

    @Test
    void exitWhenOneWolf() {
        Wolf wolf = new Wolf();
        Wolf wolf2 = new Wolf();
        wolfDen.enter(wolf);
        wolfDen.enter(wolf2);

        wolfDen.exit(wolf2);

        assertFalse(wolfDen.getOccupyingWolfs().contains(wolf2));
        assertEquals(1, wolfDen.getOccupyingWolfs().size());
    }

    @Test
    void exitWhenTwoWolfs() {
        Wolf wolf = new Wolf();
        Wolf wolf2 = new Wolf();
        Wolf wolf3 = new Wolf();
        wolfDen.enter(wolf);
        wolfDen.enter(wolf2);
        wolfDen.enter(wolf3);

        wolfDen.exit(wolf3);

        assertFalse(wolfDen.getOccupyingWolfs().contains(wolf3));
        assertEquals(2, wolfDen.getOccupyingWolfs().size());
    }
}