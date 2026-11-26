package itumulator.simulator;

import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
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

        doAct(world);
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
        if(world.isNight()) {
            if(!isAsleep) {
                this.goToSleep(world);
            }
        } else if(world.getCurrentTime() > 0 && world.getCurrentTime() < 11) {
            isAsleep = false;
            if (territory == null) {
                this.territory = world.getLocation(this);
            }

            if (energy < 100) {
                hunt(world);
                return;
            }

            if (berriesNearby(world)) {
                moveToBerry(world);
                return;
            }

            move(world);
        }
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

    private void hunt(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Location l = this.findNearestPrey(world);
        world.move(this, l);
        Animal prey = (Animal) world.getTile(l);
        if(world.getNonBlocking(world.getLocation(prey)) != null) {
            world.delete(world.getNonBlocking(world.getLocation(prey)));
        }
        world.setTile(world.getLocation(prey), new Blood());
        prey.die(world);
        energy = 100;
    }

    private Location findNearestPrey(World world) {
        world.setCurrentLocation(world.getLocation(this));
        for(int i = 1; i < 4; i++) {
            Set<Location> Checker = world.getSurroundingTiles(i);
            if (Checker.stream().anyMatch(Rabbit.class::isInstance) || Checker.stream().anyMatch(Wolf.class::isInstance)) {
                for (Location l : Checker) {
                    if(world.getTile(l) instanceof Rabbit || world.getTile(l) instanceof Wolf) {
                        return l;
                    }
                }
            }
        }

        return null;

    }

    private void moveToBerry(World world) {
        world.setCurrentLocation(world.getLocation(this));
        BerryBush b = null;
        Set<Location> Checker = world.getSurroundingTiles();
        for (Location l : Checker) {
            if(world.getNonBlocking(l) instanceof BerryBush) {
               world.move(this,l);
               b = (BerryBush) world.getNonBlocking(l);
               break;
            }
        }
        b.eaten(world);
    }

    private boolean berriesNearby(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Set<Location> Checker = world.getSurroundingTiles();
        for(Location l : Checker) {
            if(world.getNonBlocking(l) instanceof BerryBush) {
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
    }
}
