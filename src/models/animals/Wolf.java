package models.animals;

import interfaces.NonBlockingDestroyable;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.Location;
import itumulator.world.World;
import models.structures.Carcass;
import models.structures.WolfDen;
import utils.CollectionUtils;

import java.awt.*;
import java.util.*;
import java.util.List;

public class Wolf extends Animal implements DynamicDisplayInformationProvider {
    private WolfPack boundPack;
    private final double atkDmg = 10;
    private final double MAX_ENERGY = 100;
    private final double MAX_AGE = 500;
    private final double REPRODUCTION_ENERGY_MIN = MAX_ENERGY * 0.8;
    private  final double REPRODUCTION_ENERGY = MAX_ENERGY * 0.25;
    private final double SLEEPING_ENERGY = MAX_ENERGY * 0.01;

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

    @Override
    protected void performDayTasks(World world) {
        if (boundPack.getWolfDen() == null) { performMakeDen(world); }
        else if(isOutsideWolfDen()) { performSurfaceDayTasks(world); }
        else { performWolfDenDayTasks(world); }
    }

    @Override
    protected void performNightTasks(World world) {
        if (boundPack.getWolfDen() == null) { performMakeDen(world); }
        else if(isOutsideWolfDen()) { performSurfaceNightTasks(world); }
        else { performWolfDenNightTasks(world); }
    }

    /**
     * The method called when the wolf needs to act while it's on the map and it is daytime
     *
     * @param world the world in which the wolf needs to act.
     */
    private void performSurfaceDayTasks(World world){
        boundPack.checkPrayStatus(world);
        Set<Animal> nearbyTargets = getNearbyAnimals(world);
        Set<Carcass> nearbyCarcasses = getNearbyCarcasses(world);

        if(preyExists() && isPreyOnMap(world)){
            performHunt(world);
        }
        else if(isHungry() && !nearbyCarcasses.isEmpty()){
            performEat(world);
        }
        else if(isHungry() && nearbyCarcasses.isEmpty()){
            performLookForCarcass(world);
        }
        else if(!nearbyTargets.isEmpty()){
            performAttack(nearbyTargets);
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
        boundPack.checkPrayStatus(world);
        Set<Animal> nearbyTargets = getNearbyAnimals(world);
        Set<Carcass> nearbyCarcasses = getNearbyCarcasses(world);

        if(needsSleep() || canReproduce()) {
            performReturnToDen(world);
        }
        else if(preyExists() && isPreyOnMap(world)){
            performHunt(world);
        }
        else if(isHungry() && !nearbyCarcasses.isEmpty()){
            performEat(world);
        }
        else if(isHungry() && nearbyCarcasses.isEmpty()){
            performLookForCarcass(world);
        }
        else if(!nearbyTargets.isEmpty()){
            performAttack(nearbyTargets);
        }
        else if(nearbyTargets.isEmpty()){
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
        else if(canExitDen(world)){
            performExitDen(world);
        }
    }

    /**
     * The method called when the wolf needs to act while it's in the wolfden and it is nighttime
     *
     * @param world the world in which the wolf needs to act.
     */
    private void performWolfDenNightTasks(World world){
        performSleep();
    }

    /**
     * Increases energy by an amount equal to sleepingenergy
     */
    private void performSleep(){
        increaseEnergy(SLEEPING_ENERGY);
    }

    /**
     * Detects animals within a radius of 3 and moves accordingly
     *
     * @param world the world in which the wolf needs to act.
     */
    private void performLookForAnimals(World world){
        Animal targetAnimal = detectAnimal(world, 3);

        if(targetAnimal != null){
            performMoveTowardsTarget(world, world.getLocation(targetAnimal));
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
     * Moves the wolf in the world. Movedirection is random unless the boundpack isn't nearby in which case the wolf moves toward its bound pack.
     * Returns if there's no empty surrounding tiles.
     * @param world the world in which the wolf needs to act.
     */
    public void performMove(World world){
        if(world.getEmptySurroundingTiles(world.getLocation(this)).isEmpty()){
            return;
        }

        List<Wolf> wolfs = boundPack.getWolfs();

        if(wolfs.size() <= 1 || wolfs.equals(null) || isPackNearby(world)){
            performRandomMove(world);
        }
        else {
            performFollowPack(world);
        }
    }

    /**
     * Moves the wolf towards a random wolf in its bound wolfpack.
     *
     * @param world the world in which the wolf needs to act.
     */
    public void performFollowPack(World world){
        List<Location> possibleLocs = new ArrayList<>();

        for(Wolf wolf : boundPack.getWolfs()){
            if(world.isOnTile(wolf)){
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
     */
    public void performHunt(World world){
        if(isPreyNearby(world)){
            performAttack(boundPack.getPrey());
        } else {
            performMoveTowardsTarget(world, world.getLocation(boundPack.getPrey()));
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
        } else {
            performMoveTowardsTarget(world, world.getLocation(wolfDen));
        }

    }

    /**
     * Removes wolf from the map and enters den.
     *
     * @param world the world in which the wolf needs to act.
     */
    public void performEnterDen(World world){
        boundPack.getWolfDen().enter(this);
        world.remove(this);
    }

    /**
     * Places wolf on the same tile as den and exits the den.
     *
     * @param world the world in which the wolf needs to act.
     */
    private void performExitDen(World world){
        WolfDen wolfDen = boundPack.getWolfDen();
        wolfDen.exit(this);
        world.setTile(world.getLocation(wolfDen), this);
    }

    /**
     * Makes a den on the wolfs current tile and sets the wolfpacks den equal to the made den.
     *
     * @param world the world in which the wolf needs to act.
     */
    public void performMakeDen(World world){
        Location currLocation = world.getLocation(this);
        WolfDen wolfDen = new WolfDen();
        if (world.getNonBlocking(currLocation) instanceof NonBlockingDestroyable) { // grass or fungi
            Object existingNonBlocking = world.getNonBlocking(currLocation);
            world.delete(existingNonBlocking);
        }
        world.setTile(currLocation, wolfDen);
        boundPack.setWolfDen(wolfDen);
    }

    /**
     * Decreases energy by an amount equal to reproduction energy.
     * Creates a new wolf, adds the wolf to the pack and places it in the wolfpacks den.
     *
     * @param world the world in which the wolf needs to act.
     */
    public void performReproduction(World world, Wolf otherWolf){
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
        Set<Animal> nearbyWolfs = sameSpeciesNearby(world, world.getLocation(this), 2);
        if(nearbyWolfs.size() >= (boundPack.getWolfs().size() - 1) / 2 || nearbyWolfs.size() >= 3) return true;
        else return false;
    }

    /**
     * Checks if the wolfpacks prey is nearby
     *
     * @param world the world in which the wolf needs to act.
     * @return True if the wolfpacks prey is within a radius of 1. Otherwise returns False.
     */
    private boolean isPreyNearby(World world){
        Set<Animal> nearbyTargets = differentSpeciesNearby(world, world.getLocation(this));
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
    private boolean canExitDen(World world){
        return world.isTileEmpty(world.getLocation(boundPack.getWolfDen()));
    }

    /**
     * Checks if the wolf can reproduce.
     *
     * @return True if energy is greater than or equal to required energy for reproduction and age is within 25% and 75% of max age. Otherwise returns False.
     */
    public boolean canReproduce(){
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

    private Carcass detectCarcass(World world, int radius){
        return CollectionUtils.randomSetElement(getNearbyCarcasses(world, radius));
    }

    private Animal detectAnimal(World world, int radius){
        return CollectionUtils.randomSetElement(getNearbyAnimals(world, radius));
    }

    @Override
    protected double maxEnergy() {
        return MAX_ENERGY;
    }

    @Override
    protected double maxAge() {
        return MAX_AGE;
    }

    @Override
    protected void die(World world) {
        boundPack.removeWolf(this);
        super.die(world);
    }

    private Animal getRandomPrey(Set<Animal> preySet){
        List<Animal> preyList = new ArrayList<>();

        for(Animal prey : preySet){
            preyList.add(prey);
        }

        Random r = new Random();
        int randomIndex = r.nextInt(preyList.size());
        return preyList.get(randomIndex);
    }

    private Set<Animal> getNearbyAnimals(World world){
        Set<Animal> targets = new HashSet<>();

        for (Animal animal : world.getAll(Animal.class, world.getSurroundingTiles(world.getLocation(this)))) {
            if (animal != this && !boundPack.getWolfs().contains(animal)) targets.add(animal);
        }

        return targets;
    }

    private Set<Animal> getNearbyAnimals(World world, int radius){
        Set<Animal> targets = new HashSet<>();

        for (Animal animal : world.getAll(Animal.class, world.getSurroundingTiles(world.getLocation(this), radius))) {
            if (animal != this && !boundPack.getWolfs().contains(animal)) targets.add(animal);
        }

        return targets;
    }

    private Set<Carcass> getNearbyCarcasses(World world){
        Set<Carcass> carcasses = new HashSet<>();

        for (Carcass carcass : world.getAll(Carcass.class, world.getSurroundingTiles(world.getLocation(this)))) {
            carcasses.add(carcass);
        }

        return carcasses;
    }

    private Set<Carcass> getNearbyCarcasses(World world, int radius){
        Set<Carcass> carcasses = new HashSet<>();

        for (Carcass carcass : world.getAll(Carcass.class, world.getSurroundingTiles(world.getLocation(this), radius))) {
            carcasses.add(carcass);
        }

        return carcasses;
    }

    private List<Wolf> getFertileWolfs(){
        List<Wolf> fertileWolfs = new ArrayList<>();

        for(Wolf wolf : boundPack.getWolfDen().getOccupyingWolfs()){
            if(wolf.canReproduce() && !wolf.equals(this)){
                fertileWolfs.add(wolf);
            }
        }

        return fertileWolfs;
    }

    public WolfPack getBoundPack() {
        return boundPack;
    }

    public void setBoundPack(WolfPack boundPack) {
        this.boundPack = boundPack;
    }

    @Override
    protected double adultAge() {
        return this.maxAge() * 0.2;
    }

    @Override
    public DisplayInformation getInformation() {
        StringBuilder builder = new StringBuilder(this.imageKey);
        if (this.age < this.adultAge()) builder.append("-small");
        return new DisplayInformation(Color.GREEN, builder.toString(), true);
    }
}
