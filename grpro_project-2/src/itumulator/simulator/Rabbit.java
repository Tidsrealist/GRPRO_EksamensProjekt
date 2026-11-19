package itumulator.simulator;

import itumulator.world.Location;
import itumulator.world.World;

import java.util.*;

public class Rabbit implements Actor {
    int age;
    int hunger;
    Burrow preferredBurrow;
    Grass grass;
    boolean inBurrow;

    public Rabbit() {
        this.age = 0;
        this.hunger = 100;
        this.inBurrow = false;
    }

    @Override
    public void act(World world) {
        if(world.isDay()) {
            if(inBurrow) {
                world.setTile(this.preferredBurrow.getLocation(world), this);
                this.setInBurrow(false);
            }
        }
        if(world.isNight()) {
            if(!inBurrow) {
                this.findBurrow(world);
            } else {
                if(preferredBurrow.getInhabitantAmount() > 1) {
                    if(world.getCurrentTime() == 11) {
                        preferredBurrow.procreate(world);
                    }
                }
            }
        } else {
            world.setCurrentLocation(world.getLocation(this));
            if(hunger == 0) {
                this.starvation(world);
                return;
            }
            this.age++;
            this.hunger = this.hunger - 10;

            this.eat(world);

            if (this.age > 100) {
                return;
            }
            if (this.age > 20) {
                Random energy = new Random();
                if (energy.nextInt(100 / age) == 1) {
                    return;
                }
                if(this.age > 50) {
                    world.delete(this);
                    return;
                }
            }

            Set<Location> surroundingTiles = world.getSurroundingTiles(5);
            if (surroundingTiles.isEmpty()) {
                return;
            }
            if (hunger < 50) {
                System.out.println("Jeg er sulten");
                for (Location l : surroundingTiles) {
                    if (world.getNonBlocking(l) instanceof Grass) { //If a rabbit's hunger falls below 50, it will prioritize nearby grass over empty tiles
                        if(world.isTileEmpty(l)) {
                            world.move(this, l);
                            return;
                        }
                    }
                }
            }
            List<Location> list = new ArrayList<>(world.getEmptySurroundingTiles());
            Random random = new Random();
            Location l = list.get(random.nextInt(list.size()));
            world.move(this, l);
        }
    }

    public void eat(World world) {
        world.setCurrentLocation(world.getLocation(this));
        Location l = world.getLocation(this);

        if (world.getNonBlocking(l) instanceof Grass) { //If rabbit's current location has grass, it will be deleted. and hunger will go up
            world.delete(world.getNonBlocking(world.getLocation(this)));
            this.hunger = this.hunger + 20;
        }
    }

    public void starvation(World world) {
        if (hunger == 0) {
            world.delete(this);
        }
    }

    public void assignBurrow(Burrow burrow) {
        if(burrow == null) {
            return;
        }
        this.preferredBurrow = (Burrow) burrow;
        ((Burrow) burrow).addInhabitant(this);
    }

    public Burrow getPreferredBurrow() {
        return preferredBurrow;
    }

    public void findBurrow(World world) {

        if (world.isNight()) {
            Location l = world.getLocation(this);
            if (preferredBurrow != null) {
                world.move(this, preferredBurrow.getLocation(world));
                world.remove(this);
                this.setInBurrow(true);
            } else {
                if (world.getNonBlocking(l) instanceof Grass) { //If rabbit's current location has grass, it will be deleted.
                    world.delete(world.getNonBlocking(world.getLocation(this)));
                }
                this.preferredBurrow = new Burrow();
                world.setTile(world.getLocation(this), this.preferredBurrow);
                world.remove(this);
                this.setInBurrow(true);
            }
        }
    }

    public int getAge() {
        return age;
    }

    public void assignFirstBurrow(World world) {
        if(world.getEntities().keySet().stream() //Checks if any burrows have been spawned.
                .anyMatch(Burrow.class::isInstance)) {

            Burrow burrow = (Burrow) world.getEntities().keySet().stream().filter(Burrow.class::isInstance).findFirst().orElse(null);
            if(burrow != null && burrow.getInhabitantAmount() < 2) {
                this.assignBurrow(burrow);
            }
        }
    }
    public void setInBurrow(boolean b) {
        this.inBurrow = b;
    }

    public int getHunger() {
        return hunger;
    }

    public void setHunger(int hunger) {
        this.hunger = hunger;
    }

}
