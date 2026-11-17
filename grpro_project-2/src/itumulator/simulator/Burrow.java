package itumulator.simulator;

import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

public class Burrow implements NonBlocking {

    public Burrow() {

    }

    @Override
    public void spread(World world) {

    }

    public Location getLocation(World world) {
        return world.getLocation(this);
    }


}
