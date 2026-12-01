package itumulator.simulator.Animals;

import itumulator.simulator.forages.BerryBush;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Bear extends Animal {
    Location territory;
    boolean isAsleep;

    public Bear(Location location){
        super(200);
        this.territory = location;
    }

    @Override
    public void act(World world) {
        if(isAsleep) {
            doAct(world);
        }
        super.act(world);
    }

    public Location getTerritoryCenter() {
        return territory;
    }

    public void goToSleep(World world) {
        Location l = world.getLocation(this);
        world.remove(this);
        SleepingBear sb = new SleepingBear(this);
        world.setTile(l, sb);
        isAsleep = true;

    }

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

        if (energy<=0) {
            die(world);
            return;
        }
        if (energy < 100 && hunt(world)) return;
        if (moveToBerry(world)) return;
        move(world);
    }

    protected void move(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Set<Location> neighbours = world.getEmptySurroundingTiles();
        world.setCurrentLocation(getTerritoryCenter());

        Set<Location> territory = world.getSurroundingTiles(4);
        if(neighbours.isEmpty()) {return;}
        Random random = new Random();
        ArrayList<Location> list = new ArrayList<>();
        for(Location l : neighbours) {
            if(territory.contains(l)) {
                list.add(l);
            }
        }
        Location newTile = list.get(random.nextInt(list.size()));
        world.move(this, newTile);
    }

    private boolean hunt(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Location preyLoc = findNearestPrey(world);
        if (preyLoc == null) return false;

        Animal prey = (Animal) world.getTile(preyLoc);

        // Remove the prey first so the tile is free for the bear.
        prey.die(world);

        world.setCurrentLocation(preyLoc);
        List<Location> freeTiles = new ArrayList<>(world.getEmptySurroundingTiles());
        if (!freeTiles.isEmpty()) {
            Location newFreeL = freeTiles.get(new Random().nextInt(freeTiles.size()));
            world.move(this, newFreeL);
        }

        energy += 100;
        return true;
    }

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

    private boolean moveToBerry(World world) {
        world.setCurrentLocation(world.getLocation(this));
        for (Location l : world.getSurroundingTiles()) {
            if (world.getTile(l) instanceof BerryBush) {
                BerryBush b = (BerryBush) world.getTile(l);
                b.eaten(world);
                energy += 20;
                return true;
            }
        }
        return false;
    }

    @Override
    protected int energyCostPerStep() {
        Random random = new Random();
        return random.nextInt(2, 6);
    }

    @Override
    protected void die(World world) {
        super.die(world);
    }

    //Sets hunger for testing purposes.
    public void setHunger(int energy) {
        this.energy = energy;
    }

    //returns hunger for testing purposes.
    public int getHunger() {
        return energy;
    }
}
