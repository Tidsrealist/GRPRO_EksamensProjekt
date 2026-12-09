package itumulator.simulator.Animals;

import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * The Animal class works as a superclass for all animals. It is not an object on its own, and only used for
 * shared functions between the animals that are spawned into the world.
 */


public abstract class Animal implements Actor {
    protected int energy;
    protected int age;
    protected int maxAge;
    protected int maxEnergy;
    protected int hungerThreshold;
    public Random random = new Random();

    /**
     * Initializes the most basic traits of the animal, it's energy level and it's age.
     * @param startEnergy the energy level that it starts on. The higher the level, the longer before it needs to eat. ie. A bear has a higher startEnergy than a rabbit.
     * @param maxAge the max age that the animal can live to.
     */

    protected Animal(int startEnergy, int maxAge) {
        this.energy = startEnergy;
        this.maxAge = maxAge;
        this.maxEnergy = startEnergy;
        this.hungerThreshold = startEnergy/2;
        this.age = 0;
    }


    // get methods

    /**
     * Provides the maxAge of the animal
     */
    public int getMaxAge() {
        return maxAge;
    }

    /**
     * Provides the age of the Animal.
     * @return age of the Animal.
     */
    public int getAge(){
        return this.age;
    }

    /**
     * Provides the maxEnergy the animal can have.
     */
    public int  getMaxEnergy() {
        return maxEnergy;
    }



    /**
     * Provides the energy level of the Animal.
     * @return energy level of the Animal.
     */
    public int getEnergy(){
        return energy;
    }

    /**
     * Returns the hungerThreshold of the animal
     */
    public int getHungerThreshold() {
        return hungerThreshold;
    }

    // set methods

    /**
     * Manually set the hunger threshold, used in testing
     * @param hungerThreshold the amount the hungerThreshold gets set to
     */
    public void setHungerThreshold(int hungerThreshold) {
        this.hungerThreshold = hungerThreshold;
    }




    /**
     * Sets the energy level to a given value. Primarily for testing purposes.
     * @param energy level that will be set for the Animal.
     */
    public void setEnergy(int energy){
        this.energy = energy;
    }

    /**
     * sets the age of the Animal to a given value. Primarily used for testing.
     * @param ageAmount the age that the Animal's age will be set to.
     */
    protected void setAge(int ageAmount){
        this.age = ageAmount;
    }


    // Increase methods

    /**
     * increases the age of the Animal by 1.
     */
    protected void age(){
        this.age = getAge()+1;
    }

    /**
     * Increases the energy level of an Animal by the given amount
     * @param energy that the energy level will increase with.
     */
    protected void increaseEnergy(int energy){
        this.energy = getEnergy()+energy;
    }


    /**
     * checks if the animal has run out of stamina or is at its maxAge, if so then the animal dies.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public boolean deathCheck(World world) {
        if(getEnergy() <= 0 || getAge()>=getMaxAge()){
            this.die(world);
            return true;
        }
        return false;
    }

    /**
     * calls {@link age()} to increase the age of the animal by one.
     * decreases the energy of the animal by the value returned by {@link energyCostPerStep()}
     * calls {@link doAct(World)} in the subclass animal, executing its actions for the step.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {
        age();
        this.energy = getEnergy()-energyCostPerStep();
        doAct(world);
    }

    protected abstract void doAct(World world);
    protected abstract int energyCostPerStep();

    /**
     * Calculates the distance between 2 locations.
     * @param a is one of the locations you wish to find the distance between.
     * @param b is one of the locations you wish to find the distance between.
     * @return the distance between a and b.
     */
    public int distance(Location a, Location b) {
        return Math.max(Math.abs(a.getX() - b.getX()), Math.abs(a.getY() - b.getY()));
    }

    /**
     * Moves 1 step closer to the target object, instead of flying across the world.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @param target the target location that the Animal should move toward.
     */
    public void stepToward(World world, Location target) {
        Location here = world.getLocation(this);
        world.setCurrentLocation(here);
        Set<Location> free = world.getEmptySurroundingTiles();
        if (free.isEmpty()) return;

        Location best = null;
        int bestDist = distance(here, target);
        for (Location l : free) {
            int d = distance(l, target);
            if (d < bestDist) { bestDist = d; best = l; }
        }
        if (best == null) best = new ArrayList<>(free).get(random.nextInt(free.size()));
        world.move(this, best);
    }

    /**
     * Animal gets the empty surrounding tiles og its object, and picks a random tile to move to.
     * If there isn't a random
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public void wander(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Set<Location> free = world.getEmptySurroundingTiles();
        if (free.isEmpty()) return;
        world.move(this, new ArrayList<>(free).get(random.nextInt(free.size())));
    }

    /**
     * provides the location of the {@link Carcass} closest to the animal.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return Location of the {@link Carcass} or null if no Carcass is within a 3 tile radius.
     */
    protected Location findNearestCarcass(World world){
        world.setCurrentLocation(world.getLocation(this));
        for (int i = 1; i <= 3; i++) {
            for (Location l : world.getSurroundingTiles(i)) {
                Object tile = world.getTile(l);
                if (tile instanceof Carcass) {
                    return l;
                }
            }
        }
        return null;
    }

    /**
     * Eats an adjacent {@link Carcass}, if present. Increases energy by a set amount.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    protected void eat(World world){
        Location nearestCarcass = findNearestCarcass(world);
        if (nearestCarcass==null) return; //No carcasses nearby

        world.setCurrentLocation(nearestCarcass);
        List<Location> freeTiles = new ArrayList<>(world.getEmptySurroundingTiles());
        if (!freeTiles.isEmpty()) {
            Location newFreeL = freeTiles.get(new Random().nextInt(freeTiles.size()));
            world.move(this, newFreeL);
        }
        Object carcass = world.getTile(nearestCarcass);
        if(carcass instanceof Carcass c){
            c.setDecay(c.getDecay());
            increaseEnergy(c.getEnergy());
        }
    }



    /**
     * The Animal "Dies". It is removed from the world and deleted from the entities list.
     * Places a {@link Carcass} in place of the Animal.
     * If the Animal is a {@link Rabbit}, a {@link CarcassSmall} will be placed.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    protected void die(World world){
        Location l = world.getLocation(this);
        world.delete(this); 

        //if this is an intance of a rabbit, make new small carcass, else make normal carcass.
        if(this instanceof Rabbit){
            world.setTile(l,new CarcassSmall(false));
        } else{
            world.setTile(l,new Carcass(false));
        }
    }

    /**
     * The animal "Dies". It is removed from the world and deleted from the entities list.
     * This method does not leave a carcass.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    protected void dieWithoutCarcass(World world){
        if (world.contains(this)) {   // guard: never delete the same object twice
            world.delete(this);
        }
    }
}
