package utils;

import itumulator.world.World;

import java.util.*;
import java.util.stream.Collectors;

public class CollectionUtils {
    /**
     * Randomly select an element from a provided set
     * @param <T> The type of elements contained in the set
     * @param set The set from which to select a random element
     * @return A random element of type {@code T} from the set
     */
    public static <T> T randomSetElement(Set<T> set) {
        if (set == null || set.isEmpty()) return null;
        Random random = new Random();

        List<T> list = new ArrayList<>(set);
        return list.get(random.nextInt(list.size()));
    }

    /**
     * Randomly select an element from a provided list
     * @param <T> The type of elements contained in the list
     * @param list The list from which to select a random element
     * @return A random element of type {@code T} from the list
     */
    public static <T> T randomListElement(List<T> list){
        if (list == null || list.isEmpty()) return null;

        Random random = new Random();
        return list.get(random.nextInt(list.size()));
    }

    /**
     * Retrieve all entities of type {@code T} part of a world in a set
     * @param world The world in which to retrieve the entities from
     * @param <T> The type of entities targetted in the retrieval
     * @param type The Class type to filter by
     * @return A set containing all entities matching the Class type {@code T}
     */
    public static <T> Set<T> allEntitiesOfType(World world, Class<T> type) {
        return world.getEntities().keySet().stream()
                .filter(type::isInstance)
                .map(type::cast)
                .collect(Collectors.toSet());
    }

}
