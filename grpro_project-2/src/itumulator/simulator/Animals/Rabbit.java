package itumulator.simulator.Animals;

import itumulator.simulator.burrows.Burrow;
import itumulator.simulator.forages.Grass;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Provides a rabbit within the world.
 */
public class Rabbit extends Animal {
    Burrow preferredBurrow;
    boolean inBurrow;
    Burrow birthPlace;

    /**
     * Initializes the rabbit, as well as its starting energy level and its maximum age.
     */
    public Rabbit() {
        super(100,100);
    }

    /**
     * Calls {@link Animal#act(World)}, unless the rabbit is sleeping, then it will call {@link doAct(World)} directly,
     * without draining energy from the rabbit.
     *
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {
        if (inBurrow) {
            doAct(world);
            age();
            return;
        }
        super.act(world);
    }

    /**
     * The primary method that puts that decides and calls the actions the rabbit will take for a step.
     * If it is daytime, and the rabbit is still asleep in its {@link Burrow}, it will wake up and leave, and stop.
     * If it is nighttime, and the rabbit is not yet asleep, it will find or dig a {@link Burrow} and go to sleep.
     * For the first tick of the night, while it sleeps, it will {@link Burrow#procreate(World)},
     * if 2 or more rabbits are in the {@link Burrow}
     * If its energy is 0 or below, it will {@link die(World)}
     * It will attempt to {@link eat(World)}, only successful if standing on {@link Grass}
     * If it has aged past the maxAge, it will {@link die(World)}
     * If none of the above has called return, it will move to an empty, neighboring tile.
     *
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    protected void doAct(World world) {
        if (world.isDay() && inBurrow) {
            if (!leaveBurrow(world)) {
                return; // no free tile right now, try again next tick
            }
        }

        if (world.isNight()) {
            if (!inBurrow) {
                findBurrow(world);
            } else if (world.getCurrentTime() == 11) {
                if(preferredBurrow.getInhabitantAmount() > 1) {
                    preferredBurrow.procreate(world);
                }
            }
        } else {
            world.setCurrentLocation(world.getLocation(this));
            if(deathCheck(world)){return;}
            this.eat(world);

            move(world);
        }
    }

    /**
     * Let's the Rabbit move to an empty, neighboring tile. If any of the neighboring tiles
     * have {@link Grass}, it will be prioritized
     *
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public void move(World world) {
        Set<Location> neighbours = world.getEmptySurroundingTiles();
        if (neighbours.isEmpty()) {
            return;
        }
        if (getEnergy() < getHungerThreshold()) {
            for (Location l : neighbours) {
                if (world.getNonBlocking(l) instanceof Grass) { //If a rabbit's energy falls below 50, it will prioritize nearby grass over empty tiles
                    world.move(this, l);
                    return;
                }
            }
        }
        wander(world);
    }

    /**
     * Provides the energy decreased for each step.
     *
     * @return the energy cost per step.
     */
    @Override
    protected int energyCostPerStep() {
        return (int) (getAge() * 0.1 * 2);
    }

    /**
     * Checks the rabbit's location for {@link Grass}. If there is grass, it will be removed,
     * and the Rabbit will regain energy
     *
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public void eat(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Location l = world.getLocation(this);

        if (world.getNonBlocking(l) instanceof Grass) { //If rabbit's current location has grass, it will be deleted. and hunger will go up
            world.delete(world.getNonBlocking(world.getLocation(this)));
            increaseEnergy(20);
        }
    }

    // Places the rabbit back in the world. Returns false if there was no room.
    private boolean leaveBurrow(World world) {
        Location burrowLoc;
        if(preferredBurrow == null) {
            burrowLoc = birthPlace.getLocation(world);
        } else {
            burrowLoc = preferredBurrow.getLocation(world);
        }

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
        return true;
    }

    /**
     * Finds a burrow for the rabbit to sleep in.
     * If the rabbit has a preferredBurrow, it will sleep there.
     * If it does not, and there are other burrows, it will find an existing burrow, with less than 2 inhabitants
       to sleep in.
     * If there are no other available burrows, it will bury its own, at its location.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public void findBurrow(World world) {
        if (world.isNight()) {
            Location l = world.getLocation(this);
            if (preferredBurrow == null) {
                Set<Location> holeSearch = world.getSurroundingTiles(l, 3);
                for (Location location : holeSearch) {
                    Object hole = world.getNonBlocking(location);
                    if (hole instanceof Burrow) {
                        if (((Burrow) hole).getInhabitantAmount() < 2) {
                            preferredBurrow = (Burrow) world.getNonBlocking(location);
                        }
                    }
                }
            }
            if (preferredBurrow != null && !preferredBurrow.getInhabitants().contains(this)) {
                preferredBurrow.addInhabitant(this);
                Location burrowLoc = preferredBurrow.getLocation(world);
                List<Location> emptyBesidesBurrow = new ArrayList<>(world.getEmptySurroundingTiles(burrowLoc));
                if (!emptyBesidesBurrow.isEmpty()) {
                    world.move(this, emptyBesidesBurrow.get(random.nextInt(emptyBesidesBurrow.size())));
                }
                world.remove(this);
                this.inBurrow = true;
            } else {
                if (world.getNonBlocking(l) instanceof Grass) { //If rabbit's current location has grass, it will be deleted.
                    world.delete(world.getNonBlocking(world.getLocation(this)));
                }
                if (world.getNonBlocking(l) instanceof Burrow){
                   return;
                }
                this.preferredBurrow = new Burrow();
                this.preferredBurrow.addInhabitant(this);
                world.setTile(l, this.preferredBurrow);
                world.remove(this);
                this.inBurrow = true;
            }
        }
    }

    /**
     * Will find a pre-existing burrow for the rabbit to sleep in, that has less than 2 current inhabitants.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public void assignFirstBurrow(World world) {
        if (world.getEntities().keySet().stream() //Checks if any burrows have been spawned.
                .anyMatch(Burrow.class::isInstance)) {

            Burrow burrow = (Burrow) world.getEntities().keySet().stream().filter(Burrow.class::isInstance).findAny().orElse(null);
            if (burrow != null && burrow.getInhabitantAmount() < 2) {
                this.assignBurrow(burrow);
            }
        }
    }

    /**
     * sets the value of the inBurrow boolean, describing if a rabbit is in a burrow/sleeping, or not.
     * @param b the boolean value it will be set to.
     */
    public void setInBurrow(boolean b) {
        this.inBurrow = b;
    }

    // lets the fox check that the rabbit is actually asleep
    public boolean isInBurrow() {
        return inBurrow;
    }

    /**
     * assigns a {@link Burrow} to be a rabbit's preferredBurrow.
     * @param burrow that will be assigned.
     */
    public void assignBurrow(Burrow burrow) {
        if (burrow == null) {
            return;
        }
        this.preferredBurrow = burrow;
        burrow.addInhabitant(this);
    }

    /**
     * the rabbit "dies". It is removed from the map, and deleted from the entities list.
     * A carcass is left behind. It is removed from the inhabitant list of it's preferred {@link Burrow}
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public void die(World world) {
        if (preferredBurrow != null) {
            preferredBurrow.removeInhabitant(this);   // FIX: dead rabbits must not stay listed
        }
        super.die(world);
    }

    public void removePreferredBurrow() {
        this.preferredBurrow = null;
    }

    public Burrow getPreferredBurrow() {
        return preferredBurrow;
    }

    public void setBirthPlace(Burrow burrow) {
        this.birthPlace = burrow;
    }
}