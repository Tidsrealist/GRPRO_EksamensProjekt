package itumulator.simulator;

import itumulator.world.Location;
import itumulator.world.World;

public abstract class Animal implements Actor {
    protected int energy;
    protected int age;

    protected Animal(int startEnergy){
        this.energy = startEnergy;
    }

    @Override
    public void act(World world) {
        age++;
        energy -= energyCostPerStep();
        doAct(world);
    }

    protected abstract void doAct(World world);
    protected abstract int energyCostPerStep();

    protected void moveToward(World world, Location target) {
        world.move(this,target);
    }

    protected void die(World world){
        world.delete(this);
    }
}
