package interfaces;

import itumulator.world.World;

import java.util.List;

/**
 * By implementing this interface an entity can specify that it
 * maybe consumed by other entities.
 */
public interface Consumable {
    double getEnergyValue();
    void consume(World world);
    List<Object> consumableBy();
}
