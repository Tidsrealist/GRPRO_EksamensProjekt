package itumulator.simulator.Animals;

import itumulator.simulator.forages.BerryBush;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Provides a Bear within the world.
 */
public class Bear extends Animal {
    Location territory;
    boolean isAsleep;
    boolean eatingTurn;
    Random random = new Random();

    /**
     * Initializes the bear, as well as it's territory, starting energy and eatingTurn boolean.
     *
     * @param location of the center of the bear's territory.
     */
    public Bear(Location location) {
        super(200,250);
        this.territory = location;
        this.eatingTurn = false;
    }

    /**
     * Calls act() in {@link Animal}, unless the bear is asleep, then it will only call {@link doAct(World)}
     * If the bear is sleeping, it won't deplete energy.
     *
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {
        if (isAsleep) {
            doAct(world);
        }
        super.act(world);
    }

    /**
     * Provides the center coordinate of the bear's territory.
     *
     * @return The bear's territory centrum as a {@link Location}
     */
    public Location getTerritoryCenter() {
        return territory;
    }

    /**
     * Replaces the sprite of the bear with SleepingBear, through the night.
     *
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public void goToSleep(World world) {
        Location l = world.getLocation(this);
        world.remove(this);
        SleepingBear sb = new SleepingBear(this);
        world.setTile(l, sb);
        isAsleep = true;

    }

    /**
     * The primary method that puts that decides and calls the actions the bear will take for a step.
     * If it is nighttime, the bear will go to sleep {@link goToSleep(World)}, then stop.
     * If the bear has spawned without a territory, the center of its territory will be its current {@link Location}.
     * If the bear's energy is 0 or below, it will {@link die(World)}, then stop.
     * If the bear's energy is below 100, it will initiate a {@link hunt(World)}.
     * If the hunt is successful, it will {@link eat(World)}, then stop.
     * If the bear is able to move to a ripe {@link BerryBush}, it will eat the berries and stop.
     * If not stopped by an earlier action, the bear will move a tile, within its territory.
     *
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    protected void doAct(World world) {
        if (isAsleep) return;   // asleep: replaced by SleepingBear

        if (world.isNight()) {
            if (!isAsleep) {
                goToSleep(world);
            }
            return;
        }

        isAsleep = false;
        if (territory == null) {
            territory = world.getLocation(this);
        }

        if (getEnergy() <= 0 || getAge()>=getMaxAge()) { //If energy is below or at zero, then the bear dies, or if its age is bigger or at its maxAge
            die(world);
            return;
        }
        if (getEnergy() < getHungerThreshold() && hunt(world)) {
            eat(world);
            return;
        }

        if (moveToBerry(world)) return;
        move(world);
    }

    /**
     * Lets the bear find an empty neighboring tile within its territory, and move to it.
     *
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    protected void move(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Set<Location> neighbours = world.getEmptySurroundingTiles();
        world.setCurrentLocation(getTerritoryCenter());

        Set<Location> territory = world.getSurroundingTiles(4);
        if (neighbours.isEmpty()) {
            return;
        }
        Random random = new Random();
        ArrayList<Location> list = new ArrayList<>();
        for (Location l : neighbours) {
            if (territory.contains(l)) {
                list.add(l);
            }
        }
        if (!list.isEmpty()) {
            Location newTile = list.get(random.nextInt(list.size()));
            world.move(this, newTile);
        } else {
            world.move(this, getTerritoryCenter());
        }
    }

    /**
     * The bear hunts. First it will check for any nearby prey animals {@link findNearestPrey(World)}.
     * After, it will check if any {@link Carcass} are within range.
     * If any are possible, it will move to the Carcass or Prey and eat it.
     *
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return a boolean to describe if the hunt was successful or not.
     */
    private boolean hunt(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Location preyLoc = findNearestPrey(world);
        if (preyLoc == null) return false;
        if (findNearestCarcass(world) != null) {
            return true;
        }

        Animal prey = (Animal) world.getTile(preyLoc);

        // Remove the prey first so the tile is free for the bear.
        prey.die(world);

        world.setCurrentLocation(preyLoc);
        List<Location> freeTiles = new ArrayList<>(world.getEmptySurroundingTiles());
        if (!freeTiles.isEmpty()) {
            Location newFreeL = freeTiles.get(new Random().nextInt(freeTiles.size()));
            world.move(this, newFreeL);
        }
        return true;
    }

    /**
     * Find a rabbit or wolf within a 3 tile radius to eat.
     *
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return {@link Location} of the prey animal, if any are present within the radius. If none, returns null.
     */
    private Location findNearestPrey(World world) {
        world.setCurrentLocation(world.getLocation(this));
        for (int i = 1; i <= 3; i++) {
            for (Location l : world.getSurroundingTiles(i)) {
                Object tile = world.getTile(l);
                if (tile instanceof Rabbit || tile instanceof Wolf) {
                    return l;
                }
            }
        }
        return null;
    }

    /**
     * if a berry is within a 1 tile radius, it will move to it, and eat the {@link BerryBush}, gaining a little energy.
     *
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return a boolean describing if the action was successful or not.
     */
    private boolean moveToBerry(World world) {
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
     * Provides how much the energy will decrease every step.
     *
     * @return a random number between 2 and 6, multiplied based on the bear's age.
     */
    @Override
    protected int energyCostPerStep() {
        return (int) (getAge() * 0.01 * random.nextInt(2, 6));
    }

    /**
     * The bears "dies". it calls {@link Animal#die(World)}
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    protected void die(World world) {
        super.die(world);
    }

}
