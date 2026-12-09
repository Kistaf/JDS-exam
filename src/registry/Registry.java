package registry;

import itumulator.world.Location;
import itumulator.world.World;
import models.animals.Bear;
import models.animals.Rabbit;
import models.animals.Wolf;
import models.animals.WolfPack;
import models.plants.Grass;
import models.plants.berries.BlueberryBush;
import models.plants.berries.RaspberryBush;
import models.structures.Carcass;
import models.structures.RabbitHole;
import models.utils.ThemeReaderEntity;
import utils.LocationUtils;
import utils.NumberUtils;
import utils.ThemeReader;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class Registry {

    /**
     * A set of strings representing the entities available in the world
     */
    public static final Set<String> ENTITIES = Set.of(
            "grass",
            "rabbit",
            "burrow",
            "carcass",
            "wolf",
            "bear",
            "berry"
    );

    /**
     * A set of strings representing the different variants entities can take in the world
     */
    public static final Set<String> VARIANTS = Set.of(
            "fungi",
            "cordyceps"
    );


    /**
     * Method called for loading a list of {@link ThemeReaderEntity}'s into a given world
     * @param world The world in which to load the entities into
     * @param entities A List of {@link ThemeReader} entries representing input lines mapped to {@link ThemeReaderEntity}'s
     */
    public static void load(World world, List<ThemeReaderEntity> entities) {

        for (ThemeReaderEntity entity : entities) {
            loadEntity(world, entity);
        }
    }

    /**
     * Handle loading an individual entity into the world
     * @param world The world in which to spawn the entity
     * @param entity A {@link  ThemeReader} entry representing an input line
     */
    private static void loadEntity(World world, ThemeReaderEntity entity) {
        if (entity == null) return;

        switch (entity.getName()) {
            case "wolf" -> spawnWolfPack(world, entity);
            case "bear" -> spawnBears(world, entity);
            default -> spawnRandomly(world, entity.getName(), entity);
        }
    }

    /**
     * Map a {@link ThemeReaderEntity} entity to an entity object representing the entity
     * @param entity A {@link ThemeReader} entry representing an input line
     * @return Returns an {@link Object} representing the mapped {@link ThemeReaderEntity} entity
     */
    private static Object createEntityObject(ThemeReaderEntity entity) {
        String name = entity.getName();
        
        return switch (name) {
            case "rabbit" -> new Rabbit();
            case "burrow" -> new RabbitHole();
            case "grass" -> new Grass(2);
            case "berry" -> NumberUtils.chancePercentage(60)
                    ? new BlueberryBush(3)
                    : new RaspberryBush(6);
            case "carcass" -> {
                Carcass carcass = new Carcass(50);
                if (entity.getVariant() != null && entity.getVariant().equalsIgnoreCase("fungi")) {
                    carcass.setInfected();
                }
                yield carcass;
            }
            default -> throw new IllegalArgumentException("Unknown entity: " + name);
        };
    }

    /**
     * Handle spawning an entity at a random location in the world
     * @param world The world in which to spawn the entity in
     * @param name The name of the entity which will internally be mapped to an entity object
     * @param entity A {@link  ThemeReader} entry representing an input line
     */
    private static void spawnRandomly(World world, String name, ThemeReaderEntity entity) {
        for (int i = 0; i < entity.getCount(); i++) {
            Location loc = LocationUtils.randomCompletelyFreeTile(world);
            if (loc != null) {
                Object createdEntity = createEntityObject(entity);
                world.setTile(loc, createdEntity);
            }
        }
    }

    /**
     * Spawn a bear either at a pre-defined location or at a randomly selected location
     * @param world The world in which to spawn the bear in
     * @param entity A {@link  ThemeReader} entry representing an input line
     */
    private static void spawnBears(World world, ThemeReaderEntity entity) {
        for (int i = 0; i < entity.getCount(); i++) {
            Location loc = (entity.getLocation() != null)
                    ? entity.getLocation()
                    : LocationUtils.randomCompletelyFreeTile(world);

            if (loc != null) {
                world.setTile(loc, new Bear(loc));
            }

        }
    }

    /**
     * Spawm a WolfPack & its associated wolves
     * @param world The world in which to spawn the wolves in
     * @param entity A {@link  ThemeReader} entry representing an input line
     */
    private static void spawnWolfPack(World world, ThemeReaderEntity entity) {
        Location startLoc = LocationUtils.randomCompletelyFreeTile(world);
        WolfPack wolfPack = new WolfPack();
        for (int i = 0; i < entity.getCount(); i++) {
            Location randomLoc = LocationUtils.randomSurroundingFreeTile(world, startLoc);
            while(randomLoc == null){
                randomLoc = LocationUtils.slowRandomFreeTile(world);
            }
            startLoc = randomLoc;
            world.setTile(randomLoc, new Wolf(wolfPack));
        }
    }
}
