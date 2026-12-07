package itumulator.simulator.Animals;

import itumulator.simulator.burrows.WolfBurrow;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.Collections;
import java.util.*;

public class Wolf extends Animal {
    private static final int packRadius = 3;
    private static final int hungerThreshold = 50;

    final Pack pack;
    boolean inBurrow;
    private final Random random = new Random();

    public Wolf(Pack pack) {
        super(100);
        this.pack = pack;
        pack.join(this);
        setInBurrow(false);
    }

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

    private void fight(World world, Wolf rival) {
        Location myLocation = world.getLocation(this);
        Location rivalLocation = world.getLocation(rival);

        deleteNonBlocking(world, myLocation);
        deleteNonBlocking(world, rivalLocation);

        rival.die(world);
    }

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

    private void deleteNonBlocking(World world, Location l) {
        Object nonBlocking = world.getNonBlocking(l);
        if (nonBlocking != null) {
            world.delete(nonBlocking);
        }
    }

    @Override
    public void die(World world) {
        pack.remove(this);
        super.die(world);
    }

    public void setInBurrow(boolean b) {
        this.inBurrow = b;
    }
}