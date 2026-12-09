package itumulator.simulator.Animals;

import itumulator.world.Location;
import itumulator.world.World;

/**
 * Provides a sleeping bear sprite through the night. This was made before we
   learned about {@link itumulator.executable.DynamicDisplayInformationProvider}
 */
public class SleepingBear extends Animal {
    Bear original;

    /**
     * initializes the sleepingBear, as well as telling it which bear it will be replaced come daylight.
     * @param original bear that will return once it becomes daytime.
     */
    public SleepingBear(Bear original) {
        super(100,250);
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

    /**
     * Checks if it's daytime. If it's daytime, the sleeping bear will be deleted and the original {@link Bear} will return.
     * @param world
     */
    public void dayCheck(World world) {
        if (world.isDay()) {
            Location l = world.getLocation(this);
            world.delete(this);
            world.setTile(l, original);
            original.isAsleep = false;   // the bear is on the map again, so it may act
        }
    }
}
