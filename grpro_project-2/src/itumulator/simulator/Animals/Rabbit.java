package itumulator.simulator.Animals;

import itumulator.simulator.burrows.Burrow;
import itumulator.simulator.forages.Grass;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Rabbit extends Animal{
    Burrow preferredBurrow;
    boolean inBurrow;

    int maxAge;

    public Rabbit() {
        super(100);
        this.maxAge = 100;
    }

    @Override
    public void act(World world) {
        if (inBurrow){
            doAct(world);
            age();
            return;
        }
        super.act(world);
    }

    @Override
    protected void doAct(World world) {
        if (world.isDay() && inBurrow) {
            if (!leaveBurrow(world)) {
                return; // no free tile right now, try again next tick
            }
        }

        if (world.isNight()) {
            if (!inBurrow) {
                this.findBurrow(world);
            } else if (preferredBurrow.getInhabitantAmount() > 1
                    && world.getCurrentTime() == 11) {
                preferredBurrow.procreate(world);
            }
        } else {
            world.setCurrentLocation(world.getLocation(this));
            if (super.getEnergy() == 0) {
                die(world);
                return;
            }
            this.eat(world);

            if (super.getAge() > maxAge) {
                die(world);
                return;
            }

            move(world);
        }
    }

    public void move(World world) {
        Set<Location> neighbours = world.getEmptySurroundingTiles();
        if (neighbours.isEmpty()) {
            return;
        }
        if (super.getEnergy() < 50) {
            for (Location l : neighbours) {
                if (world.getNonBlocking(l) instanceof Grass) { //If a rabbit's energy falls below 50, it will prioritize nearby grass over empty tiles
                    world.move(this, l);
                    return;
                }
            }
        }
        List<Location> list = new ArrayList<>(neighbours);
        Random random = new Random();
        Location l = list.get(random.nextInt(list.size()));
        world.move(this, l);
    }

    @Override
    protected int energyCostPerStep() {
        return (int) (getAge()*0.1*2);
    }

    public void eat(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Location l = world.getLocation(this);

        if (world.getNonBlocking(l) instanceof Grass) { //If rabbit's current location has grass, it will be deleted. and hunger will go up
            world.delete(world.getNonBlocking(world.getLocation(this)));
            super.increaseEnergy(20);
        }
    }

    // Places the rabbit back in the world. Returns false if there was no room.
    private boolean leaveBurrow(World world) {
        Location burrowLoc = preferredBurrow.getLocation(world);

        Location target = null;
        if (world.isTileEmpty(burrowLoc)) {
            target = burrowLoc;
        } else {
            Set<Location> free = world.getEmptySurroundingTiles(burrowLoc);
            if (!free.isEmpty()) {
                target = free.iterator().next();
            }
        }

        if (target == null) {
            return false;
        }

        world.setTile(target, this);
        this.inBurrow = false;
        preferredBurrow.removeInhabitant(this);   // awake rabbits are no longer burrow inhabitants
        return true;
    }

    public void findBurrow(World world) {
        if (world.isNight()) {
            Location l = world.getLocation(this);
            if(preferredBurrow == null) {
                Set<Location> holeSearch = world.getSurroundingTiles(l, 3);
                for(Location location : holeSearch) {
                    Object hole = world.getNonBlocking(location);
                    if (hole instanceof Burrow) {
                        if(((Burrow) hole).getInhabitantAmount() < 2) {
                            preferredBurrow = (Burrow) world.getNonBlocking(location);
                        }
                    }
                }
            }
            if (preferredBurrow != null && !preferredBurrow.getInhabitants().contains(this)) {
                preferredBurrow.addInhabitant(this);
                Location burrowLoc = preferredBurrow.getLocation(world);
                List<Location> emptyBesidesBurrow = new ArrayList<>(world.getEmptySurroundingTiles(burrowLoc));
                if (!emptyBesidesBurrow.isEmpty()) {   // FIX: avoid "bound must be positive"
                    world.move(this, emptyBesidesBurrow.get(random.nextInt(emptyBesidesBurrow.size())));
                }
                world.remove(this);
                this.inBurrow = true;
            } else {
                if (world.getNonBlocking(l) instanceof Grass) { //If rabbit's current location has grass, it will be deleted.
                    world.delete(world.getNonBlocking(world.getLocation(this)));
                }
                this.preferredBurrow = new Burrow();
                this.preferredBurrow.addInhabitant(this);
                world.setTile(l, this.preferredBurrow);
                world.remove(this);
                this.inBurrow = true;
            }
        }
    }

    public void assignFirstBurrow(World world) {
        if (world.getEntities().keySet().stream() //Checks if any burrows have been spawned.
                .anyMatch(Burrow.class::isInstance)) {

            Burrow burrow = (Burrow) world.getEntities().keySet().stream().filter(Burrow.class::isInstance).findFirst().orElse(null);
            if (burrow != null && burrow.getInhabitantAmount() < 2) {
                this.assignBurrow(burrow);
            }
        }
    }

    public void setInBurrow(boolean b) {
        this.inBurrow = b;
    }

    // lets the fox check that the rabbit is actually asleep
    public boolean isInBurrow() {
        return inBurrow;
    }

    public void assignBurrow(Burrow burrow) {
        if (burrow == null) {
            return;
        }
        this.preferredBurrow = burrow;
        burrow.addInhabitant(this);
    }

    public void die(World world) {
        if (preferredBurrow != null) {
            preferredBurrow.removeInhabitant(this);   // FIX: dead rabbits must not stay listed
        }
        super.die(world);
    }
}