package itumulator.simulator;

import itumulator.world.Location;
import itumulator.world.World;

public class SleepingBear {
    Bear original;

    public SleepingBear(Bear original) {
        this.original = original;
    }

    public void dayCheck(World world) {
        if(world.isDay()) {
            Location l = world.getLocation(this);
            world.remove(this);
            world.setTile(l, original);
            world.delete(this);
        }
    }
}
