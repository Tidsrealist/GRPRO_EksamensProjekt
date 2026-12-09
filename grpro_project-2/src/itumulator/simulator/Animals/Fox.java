package itumulator.simulator.Animals;

import itumulator.simulator.burrows.Burrow;
import itumulator.simulator.burrows.WolfBurrow;
import itumulator.simulator.forages.BerryBush;
import itumulator.world.Location;
import itumulator.world.World;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import java.awt.Color;
import java.sql.Array;
import java.util.*;

/**
 * Provides a fox. A nocturnal animal, that raids for {@link Rabbit} during the night, and sleeps in {@link WolfBurrow} in the day.
 */
public class Fox extends Animal implements DynamicDisplayInformationProvider{
    public boolean inBurrow;
    private final Random random = new Random();
    public Location restSpot;

    private static final int carryTicks = 5;   // how many ticks the fox shows the rabbit sprite
    private int currentCarryTicks = 0;

    private int currentBreedCooldownTicks = 0;

    private static final double breedChance = 0.25; // chance per ticks when two foxes are next to eachother
    private static final int breedCooldownTicks = 20; // ticks before a fox can breed again
    private static final int breedEnergyCost = 30; // amount of energy a fox spends
    private static final int minBreedAge = 10; // foxes that are too young cant breed
    /**
     * Creates a fox. Initializes it's startEnergy, maxAge, maxEnergy and hungerThreshold.
     */
    public Fox() {
        super(150,150);
    }

    /**
     * Calls {@link doAct(World)}. If the fox is sleeping, it won't spend energy.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {
        if (currentCarryTicks > 0) currentCarryTicks--;
        if (currentBreedCooldownTicks > 0) currentBreedCooldownTicks--;
        // as the wolf: sleeping in a burrow doesnt cost energy, but the fox still ages.
        if (inBurrow) {
            doAct(world);
            age();
            return;
        }
        super.act(world);
    }

    /**
     * The primary method that decides and calls the actions the fox will take for a step.
     * First checks, if it's active time. If yes, and in burrow, it will leave its Burrow and stop.
     * If energy is below 0 or age over max, it will {@link die(World)}.
     * If it is not time to be active, it will find a {@link WolfBurrow} and sleep for through the day.
     * If there is a {@link BerryBush} near it, it will eat it and stop.
     * If it is hungry, it will find food by raiding a {@link Burrow}, then stop.
     * If not stopped earlier, it will wander to a neighboring, empty tile.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    protected void doAct(World world) {
        boolean activeTime = world.isNight() || world.getCurrentTime() >= 9;

        // Asleep = not on the map, so don't touch getLocation(this) here
        if (inBurrow) {
            if (activeTime) leaveBurrow(world);   // if it fails, retry next tick
            return;
        }

        world.setCurrentLocation(world.getLocation(this));

        if(deathCheck(world)){return;}

        if (!activeTime) {
            sleepInWolfBurrow(world);
            return;
        }

        if (eatBerry(world)) return;
        if (getEnergy() < getHungerThreshold() && findFood(world)) return;
        if (tryBreed(world)) return;
        wander(world);
    }

    /**
     * If another fox is standing next to this one, there is a chance they breed.
     * A cub is placed on a free tile next to this fox. Both parents spend energy
     * and must wait before breeding again.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return true if a cub was born.
     */
    private boolean tryBreed(World world) {
        if (!canBreed()) {return false;}

        Location here = world.getLocation(this);
        world.setCurrentLocation(here);

        Fox partner = null;
        for (Location l : world.getSurroundingTiles()){ //Checks surroundingTiles for a fox that can breed.
            if (world.getTile(l) instanceof Fox other && other != this && other.canBreed()){
                partner = other;
                break;
            }
        }

        if (partner == null){return false;} //if there isn't another fox around the fox then it cant breed and we return false
        if (random.nextDouble() >= breedChance) {return false;}

        //checks if there is an empty tile that the new fox can spawn on, if not return false.
        Set<Location> freeTiles = world.getSurroundingTiles(here);
        if(freeTiles.isEmpty()){return false;}
        Location spawn = new ArrayList<>(freeTiles).get(random.nextInt(freeTiles.size()));
        world.setTile(spawn, new Fox());

        //Sets the energy and breeding cooldown for this fox and the partner fox
        setEnergy(getEnergy() - breedEnergyCost);
        partner.setEnergy(getEnergy()-breedEnergyCost);
        currentBreedCooldownTicks = breedCooldownTicks;
        partner.currentBreedCooldownTicks = breedCooldownTicks;
        return true;
    }

    /**
     * Check if a fox can breed, it can breed if the cooldown is 0, its above or at the minimum breeding age and it has enough energy.
     * @return true if all conditions are met
     */
    private boolean canBreed(){
        return currentBreedCooldownTicks == 0 && getAge() >= minBreedAge && getEnergy()>getHungerThreshold()-breedEnergyCost;
    }

    /**
     * The Fox move to a {@link WolfBurrow}, enters for the day and sleeps.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    private void sleepInWolfBurrow(World world) {
        WolfBurrow den = findWolfBurrow(world);
        Location target;

        if (den != null) {
            target = world.getLocation(den);
            if (!world.isTileEmpty(target)) return;   // only a blocking object (an animal) stops it
            world.move(this, target);
        } else {
            target = world.getLocation(this);
        }

        restSpot = target;
        world.remove(this);                              // off the map while asleep
        inBurrow = true;
    }

    /**
     * The Fox locates the nearest {@link WolfBurrow} it can sleep in through the day.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return the nearest {@link WolfBurrow}. Null if no WolfBurrows are available.
     */
    private WolfBurrow findWolfBurrow(World world) {
        Location here = world.getLocation(this);
        WolfBurrow best = null;
        int bestDist = Integer.MAX_VALUE;
        for (Object o : world.getEntities().keySet()) {
            if (o instanceof WolfBurrow wb && world.isOnTile(wb)) {   // skip burrows not on the map
                Location l = world.getLocation(wb);
                int d = distance(here, l);
                if (d < bestDist) {
                    bestDist = d;
                    best = wb;
                }
            }
        }
        return best;
    }

    /**
     * First, checks for nearby {@link Carcass} to eat.
     * if none exist, it will raid a {@link Burrow}
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return true if eating a carcass, or the value of {@link raidRabbitBurrow(World)}
     */
    private boolean findFood(World world) {
        if(findNearestCarcass(world) !=null){
            super.eat(world);
            return true;
        }
        return raidRabbitBurrow(world);
    }

    // Only rabbits that are actually asleep (off the map) can be taken from a burrow.
    private List<Rabbit> sleepingRabbits(Burrow b) {
        List<Rabbit> result = new ArrayList<>();
        for (Rabbit r : b.getInhabitants()) {
            if (r.isInBurrow()) result.add(r);
        }
        return result;
    }

    /**
     * Finds a nearby {@link Burrow} and snatches a {@link Rabbit} from it, carrying it in its mouth.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return a boolean value, based on the success of the raid.
     */
    private boolean raidRabbitBurrow(World world) {
        if (getEnergy() >= getMaxEnergy()) return false;

        Location here = world.getLocation(this);
        Burrow target = null;
        int bestDist = Integer.MAX_VALUE;
        for (Object o : world.getEntities().keySet()) {
            if (o instanceof Burrow b && !(o instanceof WolfBurrow)
                    && world.isOnTile(b)                    // skip anything not on the map
                    && !sleepingRabbits(b).isEmpty()) {     // only burrows with sleeping rabbits
                int d = distance(here, world.getLocation(b));
                if (d < bestDist) { bestDist = d; target = b; }
            }
        }
        if (target == null) return false;

        Location burrowLoc = world.getLocation(target);
        if (distance(here, burrowLoc) > 1) {
            stepToward(world, burrowLoc);          // walk there,
            return true;
        }

        List<Rabbit> rabbits = sleepingRabbits(target);
        if (rabbits.isEmpty()) return false;

        Rabbit prey = rabbits.get(random.nextInt(rabbits.size()));
        target.removeInhabitant(prey);
        prey.dieWithoutCarcass(world);
        setEnergy(getEnergy() + getMaxEnergy() / 4);
        currentCarryTicks = carryTicks;                  // switches the sprite
        return true;
    }

    /**
     * If next to a {@link BerryBush}, it will eat the berries.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return a boolean value, describing the success of eating the berries.
     */
    private boolean eatBerry(World world) {
        if (getEnergy() >= getMaxEnergy()) return false;
        world.setCurrentLocation(world.getLocation(this));
        for (Location l : world.getSurroundingTiles()) {
            if (world.getTile(l) instanceof BerryBush bush) {
                bush.eaten(world);
                increaseEnergy(20);
                return true;
            }
        }
        return false;
    }


    /**
     * The fox leaves the {@link WolfBurrow} at night. If no free tiles are available, it will try again next step.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    private void leaveBurrow(World world) {
        Set<Location> free = world.getEmptySurroundingTiles(restSpot);
        Location exit;
        if (!free.isEmpty()) {
            exit = new ArrayList<>(free).get(random.nextInt(free.size()));
        } else if (world.isTileEmpty(restSpot)) {
            exit = restSpot;
        } else {
            return;
        }
        world.setTile(exit, this);
        inBurrow = false;
    }

    /**
     * Provides the amount of energy decreased every step.
     * @return an integer describing the energy cost per step, between 2 and 6.
     */
    @Override
    protected int energyCostPerStep() {
        return (int) (getAge()*0.1*random.nextInt(2,6));
    }

    /**
     * After a {@link raidRabbitBurrow(World)}, the Fox will carry a {@link Rabbit} in its mouth for 5 steps.
     * This changes the sprite accordingly.
     * @return
     */
    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.orange, currentCarryTicks > 0 ? "fox-with-rabbit" : "fox");
    }
}