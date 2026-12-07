package itumulator.simulator.Animals;

import itumulator.simulator.burrows.Burrow;
import itumulator.simulator.burrows.WolfBurrow;
import itumulator.simulator.forages.BerryBush;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.*;

public class Fox extends Animal{
    boolean inBurrow;
    private final Random random = new Random();
    Location sleepingBurrow;
    WolfBurrow wolfBurrow;

    int maxAge;
    int maxEnergy;
    int hungerThreshold;


    public Fox() {
        super(150);
        this.maxAge = 150;
        this.maxEnergy = 150;
        this.hungerThreshold = maxEnergy/4;

    }


    @Override
    public void act(World world) {
        // as the wolf: sleeping in a burrow doesnt cost energy, but the fox still ages.
        if (inBurrow) {
            doAct(world);
            age();
            return;
        }
        super.act(world);
    }

    @Override
    protected void doAct(World world) {
        boolean activeTime = world.isNight() || world.getCurrentTime() >= 9;

        if (inBurrow) {//Leaves burrow before wolfs comes back
            if(activeTime){
                leaveBurrow(world);
            }
            return;
        }

        if (getEnergy() <= 0 || getAge() > maxAge) {
            die(world);
            return;
        }

        if (!activeTime) {
            sleepInWolfBurrow(world);
            return;
        }

        world.setCurrentLocation(world.getLocation(this));

        if(eatBerry(world)) {return;}
        if (getEnergy() < hungerThreshold  && findFood(world)) return;
        wander(world);
    }

    private void sleepInWolfBurrow(World world){
        wolfBurrow = findWolfBurrow(world);

        if (wolfBurrow == null){ return;} //ingen wolf burrow...

        Location burrowLoc = world.getLocation(wolfBurrow);

        List<Location> emptyBesideBurrow = new ArrayList<>(world.getEmptySurroundingTiles(burrowLoc));
        if (!emptyBesideBurrow.isEmpty()) {
            Location freeBesidesBurrow = emptyBesideBurrow.get(new Random().nextInt(emptyBesideBurrow.size()));
            world.move(this, freeBesidesBurrow);
        }
        sleepingBurrow = burrowLoc;
        inBurrow = true;
        world.remove(this);
    }

    private WolfBurrow findWolfBurrow(World world) {
        Location here = world.getLocation(this);
        WolfBurrow best = null;
        int bestDist = Integer.MAX_VALUE;
        for (Object o : world.getEntities().keySet()) {
            if (o instanceof WolfBurrow wb) {
                Location l = world.getLocation(wb);
                int d = Math.max(Math.abs(here.getX() - l.getX()), Math.abs(here.getY() - l.getY()));
                if (d < bestDist) { bestDist = d; best = wb; }
            }
        }
        return best; // null if no wolves have dug a burrow yet
    }

    private boolean findFood(World world) {
        if(findNearestCarcass(world) !=null){
            super.eat(world);
            return true;
        }
        return raidRabbitBurrow(world);
    }

    private boolean raidRabbitBurrow(World world){
        if (getEnergy() >= maxEnergy) return false;
        Burrow target = null;
        for (Object o : world.getEntities().keySet()) {
            if (o instanceof Burrow b && b.getInhabitantAmount() > 0) {
                    target = b;
            }
        }
        if (target == null){return false;}

        Location burrowLoc = target.getLocation(world);
        moveToward(world,burrowLoc);
        List<Rabbit> rabbits = new ArrayList<>(target.getInhabitants());

        if(rabbits.isEmpty()) return false;
        Rabbit prey = rabbits.get(random.nextInt(rabbits.size()));
        target.removeInhabitant(prey);
        prey.dieWithoutCarcass(world);
        increaseEnergy(maxEnergy/4);
        return true;
    }

    private boolean eatBerry(World world) {
        if (getEnergy() >= maxEnergy) return false;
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

    private void wander(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Set<Location> free = world.getEmptySurroundingTiles();
        if (free.isEmpty()) return;
        world.move(this, new ArrayList<>(free).get(random.nextInt(free.size())));
    }

    private void leaveBurrow(World world) {
        Location burrowLocation = world.getLocation(sleepingBurrow);
        world.setCurrentLocation(burrowLocation);
        Set<Location> free;

        free = world.getEmptySurroundingTiles();
        if (free.isEmpty()) {
            return; //If there isn't any empty places, try again next tick
        }
        Location exit = new ArrayList<>(free).get(random.nextInt(free.size()));
        world.setTile(exit, this);
        setInBurrow(false);
    }

    private void setInBurrow(boolean b) {
        this.inBurrow = b;
    }

    @Override
    protected int energyCostPerStep() {
        return (int) (getAge()*0.1*random.nextInt(2,6));
    }
}
