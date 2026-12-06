package models.animals;

import interfaces.NonBlockingDestroyable;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import models.structures.Carcass;
import models.structures.WolfDen;
import utils.CollectionUtils;

import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * A Wolf is an animal of the world simulation.
 * It wanders around in the world together with its wolfpack looking for other animals to kill and eat,
 * digs a wolfden for its wolfpack and reproduce with other wolfs from the same wolfpack in their wolfden.
 */
public class Wolf extends Animal implements DynamicDisplayInformationProvider {
    private WolfPack boundPack;
    private final double atkDmg = 10;
    private final double MAX_ENERGY = 50;
    private final double MAX_AGE = 50;
    private final double REPRODUCTION_ENERGY_MIN = MAX_ENERGY * 0.75;
    private  final double REPRODUCTION_ENERGY = MAX_ENERGY * 0.3;
    private final double SLEEPING_ENERGY = MAX_ENERGY * 0.025;

    /**
     * initializes a Wolf with no given wolfpack.
     */
    public Wolf(){
        boundPack = null;
        energy = MAX_ENERGY * 0.85;
        age = 0;
        this.imageKey = "wolf";
    }

    /**
     * initializes a Wolf with a given wolfpack as its bound pack.
     *
     * @param wolfPack the wolfpack the wolf is initialized as part of.
     */
    public Wolf(WolfPack wolfPack){
        boundPack = wolfPack;
        boundPack.addWolf(this);
        energy = MAX_ENERGY * 0.85;
        age = 0;
        this.imageKey = "wolf";
    }

    /**
     * The method called when the wolf needs to act while it is daytime
     *
     * @param world the world in which the wolf needs to act.
     */
    @Override
    protected void performDayTasks(World world) {
        if (boundPack.getWolfDen() == null) {
            performMakeDen(world);
        }
        else if(isOutsideWolfDen()) {
            performSurfaceDayTasks(world);
        }
        else {
            performWolfDenDayTasks(world);
        }
    }

    /**
     * The method called when the wolf needs to act while it is nighttime
     *
     * @param world the world in which the wolf needs to act.
     */
    @Override
    protected void performNightTasks(World world) {
        if (boundPack.getWolfDen() == null) {
            performMakeDen(world);
        }
        else if(isOutsideWolfDen()) {
            performSurfaceNightTasks(world);
        }
        else {
            performWolfDenNightTasks(world);
        }
    }

    /**
     * The method called when the wolf needs to act while it's on the map and it is daytime
     *
     * @param world the world in which the wolf needs to act.
     */
    private void performSurfaceDayTasks(World world){
        boundPack.updatePrayStatus(world);
        Set<Animal> nearbyTargets = getNearbyAnimals(world);
        Set<Carcass> nearbyCarcasses = getNearbyCarcasses(world);

        if(preyExists() && isPreyOnMap(world)){
            performHunt(world);
        }
        else if(!nearbyTargets.isEmpty() && isPackNearby(world)){
            performAttack(nearbyTargets);
        }
        else if(isHungry() && !nearbyCarcasses.isEmpty() && isPackNearby(world)){
            performEat(world);
        }
        else if(isHungry() && nearbyCarcasses.isEmpty() && isPackNearby(world)){
            performLookForCarcass(world);
        }
        else if(nearbyTargets.isEmpty()){
            performLookForAnimals(world);
        }
        else {
            performMove(world);
        }
    }

    /**
     * The method called when the wolf needs to act while it's on the map and it is nighttime
     *
     * @param world the world in which the wolf needs to act.
     */
    private void performSurfaceNightTasks(World world){
        boundPack.updatePrayStatus(world);
        Set<Animal> nearbyTargets = getNearbyAnimals(world);
        Set<Carcass> nearbyCarcasses = getNearbyCarcasses(world);

        if(needsSleep() || canReproduce()) {
            performReturnToDen(world);
        }
        else if(preyExists() && isPreyOnMap(world)){
            performHunt(world);
        }
        else if(!nearbyTargets.isEmpty() && isPackNearby(world)){
            performAttack(nearbyTargets);
        }
        else if(isHungry() && !nearbyCarcasses.isEmpty() && isPackNearby(world)){
            performEat(world);
        }
        else if(isHungry() && nearbyCarcasses.isEmpty() && isPackNearby(world)){
            performLookForCarcass(world);
        }
        else if(nearbyTargets.isEmpty() && isPackNearby(world)){
            performLookForAnimals(world);
        }
        else {
            performMove(world);
        }
    }

    /**
     * The method called when the wolf needs to act while it's in the wolfden and it is daytime
     *
     * @param world the world in which the wolf needs to act.
     */
    private void performWolfDenDayTasks(World world){
        if (canReproduce() && getFertileWolfs().size() >= 1){
            Wolf otherWolf = CollectionUtils.randomListElement(getFertileWolfs());
            performReproduction(world, otherWolf);
        }
        else {
            performExitDen(world);
        }
    }

    /**
     * The method called when the wolf needs to act while it's in the wolfden and it is nighttime
     *
     * @param world the world in which the wolf needs to act.
     */
    private void performWolfDenNightTasks(World world){
        if (canReproduce() && getFertileWolfs().size() >= 1){
            Wolf otherWolf = CollectionUtils.randomListElement(getFertileWolfs());
            performReproduction(world, otherWolf);
        }
        else{
            performSleep();
        }

    }

    /**
     * Increases energy by an amount equal to sleepingenergy
     */
    private void performSleep(){
        increaseEnergy(SLEEPING_ENERGY);
    }

    /**
     * Detects animals within a radius of 3 and moves towards any detected animals. Otherwise performs normal move behaviour.
     *
     * @param world the world in which the wolf needs to act.
     */
    private void performLookForAnimals(World world){
        Animal targetAnimal = detectAnimal(world, 3);

        if(targetAnimal != null){
            performMoveTowardsTarget(world, world.getLocation(targetAnimal));
            boundPack.setPrey(targetAnimal);
        }
        else {
            performMove(world);
        }
    }

    /**
     * Detects carcasses within a radius of 3 and moves accordingly
     *
     * @param world the world in which the wolf needs to act.
     */
    private void performLookForCarcass(World world){
        Carcass targetCarcass = detectCarcass(world, 3);

        if(targetCarcass != null){
            performMoveTowardsTarget(world, world.getLocation(targetCarcass));
        }
        else {
            performMove(world);
        }
    }

    @Override
    protected void performEat(World world) {
        Set<Carcass> carcasses = getNearbyCarcasses(world);
        Carcass carcass = CollectionUtils.randomSetElement(carcasses);
        if(carcass == null) return;

        increaseEnergy(carcass.getEnergyValue());
        carcass.consume(world);
    }

    /**
     * Responsible for the normal move behaviour of the wolf. Moves the wolf in the world. Movedirection is random unless the boundpack is far away in which case the wolf moves toward its bound pack.
     * Returns if there's no empty surrounding tiles.
     * @param world the world in which the wolf needs to act.
     * @throws RuntimeException if this wolf isn't on the map.
     */
    public void performMove(World world){
        if(!world.isOnTile(this)) throw new RuntimeException("Cannot move wolf when off map");

        if(world.getEmptySurroundingTiles(world.getLocation(this)).isEmpty()){
            return;
        }

        List<Wolf> wolfs = boundPack.getWolfs();

        if(wolfs.size() <= 1 || wolfs.equals(null) || isPackNearby(world)){
            performRandomMove(world);
        }
        else {

            try {
                performFollowPack(world);
            }
            catch (RuntimeException e) {
                performRandomMove(world);
            }
        }
    }

    /**
     * Moves the wolf towards a random wolf in its bound wolfpack.
     *
     * @param world the world in which the wolf needs to act.
     * @throws NullPointerException if the bound wolfpack equals null.
     */
    public void performFollowPack(World world){
        if (boundPack == null) throw new NullPointerException("Cannot follow wolfpack when wolfpack is null");

        List<Location> possibleLocs = new ArrayList<>();

        for(Wolf wolf : boundPack.getWolfs()){
            if(world.isOnTile(wolf) && wolf != this){
                possibleLocs.add(world.getLocation(wolf));
            }
        }

        Random r = new Random();
        int randomIndex = r.nextInt(possibleLocs.size());
        Location targetLoc = possibleLocs.get(randomIndex);

        performMoveTowardsTarget(world, targetLoc);

    }

    /**
     * Attacks the prey if close enough, otherwise moves towards the prey.
     *
     * @param world the world in which the wolf needs to act.
     * @throws NullPointerException if the bound wolfpacks prey equals null.
     */
    public void performHunt(World world){
        if (!preyExists()) throw new NullPointerException("Cannot hunt prey when prey is null");

        Animal prey = boundPack.getPrey();

        if(isPreyNearby(world)){
            performAttack(prey);
        } else if(world.contains(prey) && world.isOnTile(prey)){
            performMoveTowardsTarget(world, world.getLocation(prey));
        }
    }

    /**
     * Attacks the target by decreasing its energy by an amount equal to atkDmg and sets the current prey for the whole pack to the attacked target.
     *
     * @param prey the target of type animal which is attacked.
     */
    private void performAttack(Animal prey){
        boundPack.setPrey(prey);
        boundPack.getPrey().decreaseEnergy(atkDmg);
    }

    /**
     * Gets a random target from a set of targets.
     * Attacks the target by decreasing its energy by an amount equal to atkDmg and sets the current prey for the whole pack to the attacked target.
     *
     * @param preySet the set of targets of type animal from which the target is chosen.
     */
    private void performAttack(Set<Animal> preySet){
        Animal prey = CollectionUtils.randomSetElement(preySet);
        boundPack.setPrey(prey);
        boundPack.getPrey().decreaseEnergy(atkDmg);
    }

    /**
     * Enters the den, connected to the bound wolfpack, if on the same tile. Otherwise moves towards the den.
     * Returns if already inside den.
     *
     * @param world the world in which the wolf needs to act.
     */
    private void performReturnToDen(World world){
        WolfDen wolfDen = boundPack.getWolfDen();

        if(wolfDen.getOccupyingWolfs().contains(this)){
            return;
        }

        if(world.getLocation(this).equals(world.getLocation(boundPack.getWolfDen()))){
            performEnterDen(world);
        }
        else {
            performMoveTowardsTarget(world, world.getLocation(wolfDen));
        }

    }

    /**
     * Removes wolf from the map and enters den.
     *
     * @param world the world in which the wolf needs to act.
     * @throws NullPointerException if the bound wolfden equals null.
     * @throws RuntimeException if the bound wolfden isn't on the map.
     */
    public void performEnterDen(World world){
        if (boundPack.getWolfDen() == null) throw new NullPointerException("Cannot enter wolfden when wolfden is null");
        if (!world.isOnTile(boundPack.getWolfDen())) throw new RuntimeException("Cannot enter wolfden when wolfden is off map");

        boundPack.getWolfDen().enter(this);
        world.remove(this);
    }

    /**
     * Places wolf on the same tile as den and exits the den.
     *
     * @param world the world in which the wolf needs to act.
     * @throws RuntimeException if the bound wolfden doesn't contain this wolf.
     */
    public void performExitDen(World world){
        if(!boundPack.getWolfDen().getOccupyingWolfs().contains(this)) throw new RuntimeException("Cannot exit den when not inside den");
        if(!canExitDen(world)) return;

        WolfDen wolfDen = boundPack.getWolfDen();
        wolfDen.exit(this);
        world.setTile(world.getLocation(wolfDen), this);
    }

    /**
     * Makes a den on the wolfs current tile and sets the wolfpacks den equal to the made den.
     * Replaces destroyable non-blocking tiles.
     *
     * @param world the world in which the wolf needs to act.
     */
    public void performMakeDen(World world){
        Location currLocation = world.getLocation(this);

        if (world.getNonBlocking(currLocation) instanceof NonBlockingDestroyable) { // grass or fungi
            Object existingNonBlocking = world.getNonBlocking(currLocation);
            world.delete(existingNonBlocking);
        }
        else if (world.getNonBlocking(currLocation) instanceof NonBlocking){
            return;
        }

        WolfDen wolfDen = new WolfDen();
        world.setTile(currLocation, wolfDen);
        boundPack.setWolfDen(wolfDen);
    }

    /**
     * Decreases energy by an amount equal to reproduction energy.
     * Creates a new wolf, adds the wolf to the pack and places it in the wolfpacks den.
     *
     * @param world the world in which the wolf needs to act.
     * @throws NullPointerException if the other wolf equals null.
     */
    public void performReproduction(World world, Wolf otherWolf){
        if (otherWolf == null) throw new NullPointerException("Cannot reproduce with null");
        otherWolf.decreaseEnergy(REPRODUCTION_ENERGY);
        decreaseEnergy(REPRODUCTION_ENERGY);
        Wolf wolf = new Wolf(boundPack);
        world.add(wolf);
        boundPack.getWolfDen().enter(wolf);
    }

    /**
     * Checks if wolf is nearby other wolfs in the same pack
     *
     * @param world the world in which the wolf needs to act.
     * @return True if a sufficient amount of wolfs from the same pack is within a radius of 2. Otherwise returns False.
     */
    private boolean isPackNearby(World world){
        if(boundPack == null || boundPack.getWolfs().size() == 1) return true;

        Set<Animal> nearbyWolfs = sameSpeciesNearby(world, world.getLocation(this));
        if(nearbyWolfs.size() > (boundPack.getWolfs().size() - 1) / 2 || nearbyWolfs.size() >= 3) return true;
        else return false;
    }

    /**
     * Checks if the wolfpacks prey is nearby
     *
     * @param world the world in which the wolf needs to act.
     * @return True if the wolfpacks prey is within a radius of 1. Otherwise returns False.
     */
    private boolean isPreyNearby(World world){
        Set<Animal> nearbyTargets = getNearbyAnimals(world);
        if(nearbyTargets.contains(boundPack.getPrey())) return true;
        else return false;
    }

    /**
     * Checks if the wolfpacks prey is on the map
     *
     * @param world the world in which the wolf needs to act.
     * @return True if the wolfpacks prey is on the map. Otherwise returns False.
     */
    private boolean isPreyOnMap(World world){
        return world.getEntities().get(boundPack.getPrey()) != null;
    }

    /**
     * Checks if the wolf is hungry.
     *
     * @return True if energy is less than or equal to 75% of max energy. Otherwise returns False.
     */
    private boolean isHungry(){ return energy <= MAX_ENERGY * 0.75; }

    /**
     * Checks if the wolf is outside the wolfpacks den.
     *
     * @return True if den doesn't contain wolf. Otherwise returns False.
     */
    private boolean isOutsideWolfDen(){
        return !boundPack.getWolfDen().getOccupyingWolfs().contains(this);
    }

    /**
     * Checks if the wolf can exit the wolfpacks den.
     *
     * @param world The world which the wolfden is located in.
     * @return True if the tile where the den is located is empty. Otherwise returns False.
     */
    public boolean canExitDen(World world){
        return world.isTileEmpty(world.getLocation(boundPack.getWolfDen()));
    }

    /**
     * Checks if the wolf can reproduce.
     *
     * @return True if energy is greater than or equal to required energy for reproduction and age is within 25% and 75% of max age. Otherwise returns False.
     */
    private boolean canReproduce(){
        return energy >= REPRODUCTION_ENERGY_MIN && age >= MAX_AGE * 0.25 && age <= MAX_AGE * 0.75;
    }

    /**
     * Checks if the wolf needs energy
     *
     * @return True if energy is less than or equal to 75% of max energy. Otherwise returns False.
     */
    private boolean needsSleep(){
        return energy <= MAX_ENERGY * 0.75;
    }

    /**
     * Checks if the bound wolfpacks prey is set to a target
     *
     * @return False if prey is equal to null. Otherwise returns True.
     */
    private boolean preyExists(){
        return boundPack.getPrey() != null;
    }

    /**
     * Detects a carcass within a givin radius.
     * @param world the world in which to search.
     * @param radius the radius in which to search.
     * @return a random nearby carcass.
     */
    private Carcass detectCarcass(World world, int radius){
        return CollectionUtils.randomSetElement(getNearbyCarcasses(world, radius));
    }

    /**
     * Detects an animal within a givin radius.
     * @param world the world in which to search.
     * @param radius the radius in which to search.
     * @return a random nearby animal.
     */
    private Animal detectAnimal(World world, int radius){
        return CollectionUtils.randomSetElement(getNearbyAnimals(world, radius));
    }

    /**
     * Gets the max energy of the wolf.
     *
     * @return the wolfs max energy.
     */
    @Override
    protected double maxEnergy() {
        return MAX_ENERGY;
    }

    /**
     * Gets the max age of the wolf.
     *
     * @return the wolfs max age.
     */
    @Override
    protected double maxAge() {
        return MAX_AGE;
    }

    /**
     * Removes the wolf from the it's bound wolfpack and deletes it from the world.
     *
     * @param world the world in which the wolf exists.
     */
    @Override
    protected void die(World world) {
        if (!world.isOnTile(this) && boundPack.getWolfDen() != null) boundPack.getWolfDen().exit(this);
        boundPack.removeWolf(this);
        super.die(world);
    }

    /**
     * Gets a random prey from a set of animals.
     *
     * @param preySet set of animals of which to choose a prey from.
     * @return a random prey from the set.
     */
    private Animal getRandomPrey(Set<Animal> preySet){
        List<Animal> preyList = new ArrayList<>();

        for(Animal prey : preySet){
            preyList.add(prey);
        }

        Random r = new Random();
        int randomIndex = r.nextInt(preyList.size());
        return preyList.get(randomIndex);
    }

    /**
     * Gets a set of nearby animals which excludes this wolf and all wolfs in the same pack as this one.
     *
     * @param world the world in which the wolf exists and where to search from.
     * @return a set of animals.
     */
    private Set<Animal> getNearbyAnimals(World world){
        Set<Animal> targets = new HashSet<>();

        for (Animal animal : world.getAll(Animal.class, world.getSurroundingTiles(world.getLocation(this)))) {
            if (animal != this && !boundPack.getWolfs().contains(animal)) targets.add(animal);
        }

        return targets;
    }

    /**
     * Gets a set of nearby animals within a givin radius which excludes this wolf and all wolfs in the same pack as this one.
     *
     * @param world the world in which the wolf exists and where to search from.
     * @param radius the radius in which to search.
     * @return a set of animals.
     */
    private Set<Animal> getNearbyAnimals(World world, int radius){
        Set<Animal> targets = new HashSet<>();

        for (Animal animal : world.getAll(Animal.class, world.getSurroundingTiles(world.getLocation(this), radius))) {
            if (animal != this && !boundPack.getWolfs().contains(animal)) targets.add(animal);
        }

        return targets;
    }

    /**
     * Gets a set of nearby carcasses.
     *
     * @param world the world in which the wolf exists and where to search from.
     * @return a set of carcasses.
     */
    private Set<Carcass> getNearbyCarcasses(World world){
        if(!world.isOnTile(this)) return null;

        Set<Carcass> carcasses = new HashSet<>();

        for (Carcass carcass : world.getAll(Carcass.class, world.getSurroundingTiles(world.getLocation(this)))) {
            carcasses.add(carcass);
        }

        return carcasses;
    }

    /**
     * Gets a set of nearby carcasses within a givin radius.
     *
     * @param world the world in which the wolf exists and where to search from.
     * @param radius the radius in which to search.
     * @return a set of carcasses.
     */
    private Set<Carcass> getNearbyCarcasses(World world, int radius){
        Set<Carcass> carcasses = new HashSet<>();

        for (Carcass carcass : world.getAll(Carcass.class, world.getSurroundingTiles(world.getLocation(this), radius))) {
            carcasses.add(carcass);
        }

        return carcasses;
    }

    /**
     * Gets a list of all wolfs who can reproduce who are inside the bound wolfden.
     *
     * @return a list of wolfs who can reproduce.
     */
    private List<Wolf> getFertileWolfs(){
        List<Wolf> fertileWolfs = new ArrayList<>();

        for(Wolf wolf : boundPack.getWolfDen().getOccupyingWolfs()){
            if(wolf.canReproduce() && !wolf.equals(this)){
                fertileWolfs.add(wolf);
            }
        }

        return fertileWolfs;
    }

    /**
     * Gets the bound wolfpack.
     *
     * @return the bound wolfpack.
     */
    public WolfPack getBoundPack() {
        return boundPack;
    }

    /**
     * sets the bound wolfpack.
     *
     * @return the wolfpack to bind this wolf to.
     */
    public void setBoundPack(WolfPack boundPack) {
        this.boundPack = boundPack;
    }

    /**
     * Gets the wolfs adult age
     *
     * @return 20% of the wolfs max age
     */
    @Override
    protected double adultAge() {
        return this.maxAge() * 0.2;
    }

    /**
     * The method controlling the image of the rabbit on the map
     *
     * @return An abstraction used to determine the visual appearance of objects within the simulation.
     */
    @Override
    public DisplayInformation getInformation() {
        StringBuilder builder = new StringBuilder(this.imageKey);
        if (this.age < this.adultAge()) builder.append("-small");
        return new DisplayInformation(Color.GREEN, builder.toString(), true);
    }
}
