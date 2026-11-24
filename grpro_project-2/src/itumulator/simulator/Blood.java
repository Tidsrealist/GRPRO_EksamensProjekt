package itumulator.simulator;

import itumulator.world.NonBlocking;
import itumulator.world.World;

public class Blood implements NonBlocking {
int time;

    public Blood() {
        time = 0;
    }

    @Override
    public void spread(World world) {
        time++;
        if(time > 0) {
            world.delete(this);
        }
    }
}
