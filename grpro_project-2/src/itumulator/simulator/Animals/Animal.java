package itumulator.simulator.Animals;

import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public abstract class Animal implements Actor {
    protected int energy;
    protected int age;
    public Random random = new Random();

    protected Animal(int startEnergy){
        this.energy = startEnergy;
        this.age = 0;
    }

    @Override
    public void act(World world) {
        age();
        this.energy = getEnergy()-energyCostPerStep();
        doAct(world);
    }

    protected abstract void doAct(World world);
    protected abstract int energyCostPerStep();

    public int distance(Location a, Location b) {
        return Math.max(Math.abs(a.getX() - b.getX()), Math.abs(a.getY() - b.getY()));
    }

    public void stepToward(World world, Location target) {
        Location here = world.getLocation(this);
        world.setCurrentLocation(here);
        Set<Location> free = world.getEmptySurroundingTiles();
        if (free.isEmpty()) return;

        Location best = null;
        int bestDist = distance(here, target);
        for (Location l : free) {
            int d = distance(l, target);
            if (d < bestDist) { bestDist = d; best = l; }
        }
        if (best == null) best = new ArrayList<>(free).get(random.nextInt(free.size()));
        world.move(this, best);
    }

    public int getAge(){
        return this.age;
    }

    protected void age(){
        this.age = getAge()+1;
    }

    protected void setAge(int ageAmount){
        this.age = ageAmount;
    }

    protected Location findNearestCarcass(World world){
        world.setCurrentLocation(world.getLocation(this));
        for (int i = 1; i <= 3; i++) {
            for (Location l : world.getSurroundingTiles(i)) {
                Object tile = world.getTile(l);
                if (tile instanceof Carcass) {
                    return l;
                }
            }
        }
        return null;
    }

    protected void eat(World world){
        Location nearestCarcass = findNearestCarcass(world);
        if (nearestCarcass==null) return; //No carcasses nearby

        world.setCurrentLocation(nearestCarcass);
        List<Location> freeTiles = new ArrayList<>(world.getEmptySurroundingTiles());
        if (!freeTiles.isEmpty()) {
            Location newFreeL = freeTiles.get(new Random().nextInt(freeTiles.size()));
            world.move(this, newFreeL);
        }
        Object carcass = world.getTile(nearestCarcass);
        if(carcass instanceof Carcass c){
            c.setDecay(c.getDecay());
            increaseEnergy(c.getEnergy());
        }
    }

    public int getEnergy(){
        return energy;
    }

    protected void increaseEnergy(int energy){
        this.energy = getEnergy()+energy;
    }

    public void setEnergy(int energy){
        this.energy = energy;
    }

    protected void die(World world){
        Location l = world.getLocation(this);
        world.delete(this);

        //if this is an intance of a rabbit, make new small carcass, else make normal carcass.
        if(this instanceof Rabbit){
            world.setTile(l,new CarcassSmall(false));
        } else{
            world.setTile(l,new Carcass(false));
        }
    }

    protected void dieWithoutCarcass(World world){
        if (world.contains(this)) {   // guard: never delete the same object twice
            world.delete(this);
        }
    }
}
