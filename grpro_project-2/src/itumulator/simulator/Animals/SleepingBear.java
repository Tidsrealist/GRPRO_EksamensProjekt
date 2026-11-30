package itumulator.simulator.Animals;

import itumulator.world.Location;
import itumulator.world.World;

public class SleepingBear extends Animal {
    Bear original;

    public SleepingBear(Bear original) {
        super(100);
        this.original = original;
    }

    public void act(World world) {
        dayCheck(world);
    }

    @Override
    protected void doAct(World world) {

    }

    @Override
    protected int energyCostPerStep() {
        return 0;
    }

    public void dayCheck(World world) {
        if (world.isDay()) {
            Location l = world.getLocation(this);
            world.delete(this);
            world.setTile(l, original);
            original.isAsleep = false;   // the bear is on the map again, so it may act
        }
    }
}
