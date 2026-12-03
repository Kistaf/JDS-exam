package interfaces;

import itumulator.world.NonBlocking;

/**
 * By implementing this interface, an entity specifies that it may be destroyed by another entity inorder
 * to make space for that entity.
 * Extends on the {@link NonBlocking} interface to allow for certain actions to break a nonBlocking
 * entity such as Rabbit's & Wolf's digging holes, which should be allowed to happen on grass.
 */
public interface NonBlockingDestroyable extends NonBlocking {
}
