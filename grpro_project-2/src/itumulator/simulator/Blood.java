package itumulator.simulator;

import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

public class Blood implements NonBlocking {
int time;

    public Blood() {
        time = 0;
    }

    public void removeSelf (World world) {
        time++;
        if(time > 0) {
            world.delete(this);
        }
    }

    @Override
    public Location getLocation(World world) {
        return null;
    }
}
