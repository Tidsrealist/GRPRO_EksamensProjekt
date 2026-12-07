package itumulator.simulator.Animals;

import itumulator.simulator.burrows.Burrow;
import itumulator.simulator.burrows.WolfBurrow;
import itumulator.simulator.forages.BerryBush;
import itumulator.world.Location;
import itumulator.world.World;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import java.awt.Color;
import java.util.*;

public class Fox extends Animal implements DynamicDisplayInformationProvider{
    boolean inBurrow;
    private final Random random = new Random();
    Location restSpot;
    WolfBurrow wolfBurrow;

    int maxAge;
    int maxEnergy;
    int hungerThreshold;
    private static final int carryTicks = 5;   // how many ticks the fox shows the rabbit sprite
    private int currentCarryTicks = 0;

    public Fox() {
        super(150);
        this.maxAge = 150;
        this.maxEnergy = 150;
        this.hungerThreshold = maxEnergy;// /2 Divider med 2 efter du har testet

        setEnergy(100);   // kun til test: starter under tærsklen
    }

    @Override
    public void act(World world) {
        if (currentCarryTicks > 0) currentCarryTicks--;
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

        // Asleep = not on the map, so don't touch getLocation(this) here
        if (inBurrow) {
            if (activeTime) leaveBurrow(world);   // if it fails, retry next tick
            return;
        }

        world.setCurrentLocation(world.getLocation(this));

        if (getEnergy() <= 0 || getAge() > maxAge) {
            die(world);
            return;
        }

        if (!activeTime) {
            sleepInWolfBurrow(world);
            return;
        }

        if (eatBerry(world)) return;
        if (getEnergy() < hungerThreshold && findFood(world)) return;
        wander(world);
    }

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

    private WolfBurrow findWolfBurrow(World world) {
        Location here = world.getLocation(this);
        WolfBurrow best = null;
        int bestDist = Integer.MAX_VALUE;
        for (Object o : world.getEntities().keySet()) {
            if (o instanceof WolfBurrow wb) {
                Location l = world.getLocation(wb);
                int d = distance(here,l);
                if (d < bestDist) {
                    bestDist = d; best = wb;
                }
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

    // Only rabbits that are actually asleep (off the map) can be taken from a burrow.
    private List<Rabbit> sleepingRabbits(Burrow b) {
        List<Rabbit> result = new ArrayList<>();
        for (Rabbit r : b.getInhabitants()) {
            if (r.isInBurrow()) result.add(r);
        }
        return result;
    }

    private boolean raidRabbitBurrow(World world) {
        if (getEnergy() >= maxEnergy) return false;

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
        setEnergy(getEnergy() + maxEnergy / 4);
        currentCarryTicks = carryTicks;                  // switches the sprite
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

    @Override
    protected int energyCostPerStep() {
        return (int) (getAge()*0.1*random.nextInt(2,6));
    }

    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.orange, currentCarryTicks > 0 ? "fox-with-rabbit" : "fox");
    }
}