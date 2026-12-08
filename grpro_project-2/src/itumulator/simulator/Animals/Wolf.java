package itumulator.simulator.Animals;

import itumulator.simulator.burrows.WolfBurrow;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.Collections;
import java.util.*;

/**
 * Provides a wolf in the world.
 */
public class Wolf extends Animal {
    private static final int packRadius = 3;
    private static final int hungerThreshold = 50;

    final Pack pack;
    boolean inBurrow;
    private final Random random = new Random();

    /**
     * Initializes the wolf, as well as its startEnergy, the {@link Pack} it belongs to, and the inBurrow boolean.
     * @param pack that the wolf will belong to.
     */
    public Wolf(Pack pack) {
        super(100);
        this.pack = pack;
        pack.join(this);
        setInBurrow(false);
    }

    /**
     * Calls either {@link Animal#act(World)} or doAct(), depending on if the wolf is sleeping or not.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world){
        //If the wolf is inside a burrow then we just go to the doAct method, where it keeps on looping until its day
        // and then leaves.
        // this ensures that the wolf energy doesn't go down when it is sleeping, and in result dies when it exits the burrow
        if (inBurrow){
            doAct(world);
            return;
        }
        super.act(world);
    }

    /**
     * The primary method that puts that decides and calls the actions the wolf will take for a step.
     * If the wolf is in its burrow, and it's the first step of the night, the wolf will call {@link Pack#procreate(World)}
     * If the wolf is in its burrow, and it's daytime, it will leave.
     * If it's nighttime, the wolf will find the pack's burrow and sleep.
     * If a rival (wolf from another pack) is nearby, it will fight and kill the rival wolf, and stop.
     * If the wolf's energy is below the hunger_threshhold, and a hunt is successful, it will {@link eat(World)}.
     * If the wolf's energy is 0 or below, it will {@link die(World)}.
     * If the method has not yet called return, the wolf will move to a neighboring, empty tile, within 3 tiles of
       the nearest pack member.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    protected void doAct(World world) {
        // A wolf inside a burrow isn't in the world so to say,
        // this means that getLocation(this) shouldn't be called before it has exited
        if (inBurrow) {
            if(world.getCurrentTime() == 11) {
                pack.procreate(world);
            }
            if (world.isDay()) {
                leaveBurrow(world);
            }
            return;
        }

        world.setCurrentLocation(world.getLocation(this));

        if (world.isNight()) {
            findBurrow(world);
            return;
        }

        Wolf rival = findRivalWolf(world);
        if (rival != null) {
            fight(world, rival);
            return;
        }

        if (super.getEnergy() < hungerThreshold && hunt(world)) {
            super.eat(world);
        }

        if(super.getEnergy()<=0){
            die(world);
            return;
        }

        moveTowardPack(world);
    }

    /**
     * Provides the energy decreased for each step, a random number between 4 and 8.
     * @return the energy cost per step.
     */
    @Override
    protected int energyCostPerStep() {
        return (int) (getAge()*0.1*random.nextInt(4, 8));
    }

    // Moves the wolf to an empty tile as long its withing packRadius
    // If there isn't any members of its pack, then its moves randomly
    private void moveTowardPack(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Set<Location> neighbours = world.getEmptySurroundingTiles();
        if (neighbours.isEmpty()) {
            return;
        }

        Location nearestPackMate = nearestPackmate(world);


        if (nearestPackMate == null) {
            List<Location> list = new ArrayList<>(neighbours);
            world.move(this, list.get(random.nextInt(list.size())));
            return;
        }

        for (Location l : neighbours) {
            world.setCurrentLocation(l);
            if (world.getSurroundingTiles(packRadius).contains(nearestPackMate)) {
                world.move(this, l);
                return;
            }
        }
    }

    // Finds the nearest member of its own pack, within packRadius.
    private Location nearestPackmate(World world) {
        world.setCurrentLocation(world.getLocation(this));
        for (int i = 1; i <= packRadius; i++) {
            for (Location l : world.getSurroundingTiles(i)) {
                if (world.getTile(l) instanceof Wolf w && w != this && pack.isMember(w)) {
                    return l;
                }
            }
        }
        return null;
    }

    // Returns a wolf of a rival pack, if its in within range of packRadius
    private Wolf findRivalWolf(World world) {
        world.setCurrentLocation(world.getLocation(this));
        for (Location l : world.getSurroundingTiles(packRadius)) {
            if (world.getTile(l) instanceof Wolf w && !pack.isMember(w)) {
                return w;
            }
        }
        return null;
    }

    /**
     * Kills the rival wolf.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @param rival a wolf from another pack, that will be killed in the fight.
     */
    private void fight(World world, Wolf rival) {
        Location myLocation = world.getLocation(this);
        Location rivalLocation = world.getLocation(rival);

        deleteNonBlocking(world, myLocation);
        deleteNonBlocking(world, rivalLocation);

        rival.die(world);
    }

    /**
     * Initiates a hunt. Starts by searching for rabbits. If no rabbits are within range, it will search for a {@link Carcass}
     * If there is a rabbit, it will move to it and eat it.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return a boolean value, depending on if its a carcass or a rabbit. Affects {@link doAct(World)}
     */
    private boolean hunt(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Location l = findNearestPrey(world);
        if (l == null) {
            return false; // no rabbits nearby
        }
        if(super.findNearestCarcass(world)!=null){
            return true;
        }

        // Re-check right before acting, in case the rabbit moved or died this tick
        Object target = world.getTile(l);
        if (!(target instanceof Rabbit prey)) {
            return false;
        }

        // Remove the rabbit exactly once.
        prey.die(world);

        world.setCurrentLocation(l);
        List<Location> freeTiles = new ArrayList<>(world.getEmptySurroundingTiles());
        if (!freeTiles.isEmpty()) {
            Location newFreeL = freeTiles.get(new Random().nextInt(freeTiles.size()));
            world.move(this, newFreeL);
        }
        return true;
    }

    /**
     * Searches for prey {@link Rabbit} within the packRadius(3 tiles).
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return the location of the prey. if none is found, return null.
     */
    private Location findNearestPrey(World world) {
        world.setCurrentLocation(world.getLocation(this));
        for (int i = 1; i <= packRadius; i++) {
            for (Location l : world.getSurroundingTiles(i)) {
                if (world.getTile(l) instanceof Rabbit) {
                    return l;
                }
            }
        }
        return null;
    }

    /**
     * Checks if any {@link WolfBurrow} is assigned to the pack. If not, it will dig one for the pack.
     * @param world
     */
    public void findBurrow(World world) {
        Location here = world.getLocation(this);

        if (pack.getPackBurrow() != null) {
            Location burrowLoc = world.getLocation(pack.getPackBurrow());
            List<Location> emptyBesideBurrow = new ArrayList<>(world.getEmptySurroundingTiles(burrowLoc));
            if (!burrowLoc.equals(here) && !emptyBesideBurrow.isEmpty()) {
                Location freeBesidesBurrow = emptyBesideBurrow.get(new Random().nextInt(emptyBesideBurrow.size()));
                world.move(this, freeBesidesBurrow);
            }
        } else {
            deleteNonBlocking(world, here);
            pack.assignPackBurrow(new WolfBurrow(pack));
            world.setTile(here, pack.getPackBurrow());
        }
        world.remove(this);
        setInBurrow(true);
    }

    // Places the wolf on an empty tile surrounding the burrow, so the burrow doesn't get overwritten.
    private void leaveBurrow(World world) {
        Location burrowLocation = world.getLocation(pack.getPackBurrow());
        world.setCurrentLocation(burrowLocation);
        Set <Location> free = new HashSet<>();
        if(pack.getMembers().size() > world.getEmptySurroundingTiles().size()) {
            Set<Location> surrounding = world.getSurroundingTiles(2);
            for(Location l : surrounding) {
                if(world.isTileEmpty(l)) {
                    free.add(l);
                }
            }
        } else {
            free = world.getEmptySurroundingTiles();
        }
        if (free.isEmpty()) {
            return; //If there isn't any empty places, try again next tick
        }
        Location exit = new ArrayList<>(free).get(random.nextInt(free.size()));
        world.setTile(exit, this);
        setInBurrow(false);
    }

    /**
     * deletes a nonblocking object from the location given.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @param l Location where a nonblocking object will be deleted.
     */
    private void deleteNonBlocking(World world, Location l) {
        Object nonBlocking = world.getNonBlocking(l);
        if (nonBlocking != null) {
            world.delete(nonBlocking);
        }
    }

    /**
     * The wolf "dies" and is removed from the pack. It is removed from the world and deleted from the entity list.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void die(World world) {
        pack.remove(this);
        super.die(world);
    }

    /**
     * sets the boolean value of inBurrow.
     * @param b the boolean value inBurrow will be set to.
     */
    public void setInBurrow(boolean b) {
        this.inBurrow = b;
    }
}