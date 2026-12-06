package models.utils;

import itumulator.world.Location;

public class ThemeReaderEntity {
    private String name;
    private Integer count;
    private Location location;
    private String variant;

    /**
     * Initialize a ThemeReaderEntity with its class parameters
     * @param name The name of the entity
     * @param count The count which defines how many of an entity should be spawned per entity entry
     * @param location The starting {@link Location} of the entity, may be null.
     * @param variant The variant of the entity, may be null.
     */
    public ThemeReaderEntity(String name, Integer count, Location location, String variant) {
        this.name = name;
        this.count = count;
        this.location = location;
        this.variant = variant;
    }

    /**
     * Returns the name of the entity
     * @return The name of the entity
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the count which defines how many of an entity to spawn in one pass
     * @return The to-be-spawned count per entity entry
     */
    public Integer getCount() {
        return count;
    }

    /**
     * Returns the starting location of the entity
     * @return A nullable starting {@link Location}
     */
    public Location getLocation() {
        return location;
    }

    /**
     * Returns the variant of the entity
     * @return A nullable variant string
     */
    public String getVariant() {
        return variant;
    }

}
