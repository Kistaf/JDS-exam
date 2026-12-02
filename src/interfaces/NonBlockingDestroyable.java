package interfaces;

import itumulator.world.NonBlocking;

/*
    Extends on the NonBlocking Interface to allow for certain actions to break a nonBlocking
    entity such as Rabbit's & Wolf's digging holes, which should be allowed to happen to on e.g grass.
 */
public interface NonBlockingDestroyable extends NonBlocking {
}
