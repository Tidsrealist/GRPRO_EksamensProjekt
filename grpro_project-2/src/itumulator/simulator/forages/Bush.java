package itumulator.simulator.forages;

import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

public class Bush implements NonBlocking {
int timeTillRipe;

    public Bush() {
        this.timeTillRipe = 0;
    }

    public void grow() {
        timeTillRipe++;
    }

    public void regrow(World world) {
        if(timeTillRipe > 10) {
            Location l = world.getLocation(this);
            world.remove(this);
            BerryBush b = new BerryBush();
            world.setTile(l, b);
            world.delete(this);
        }
    }

    @Override
    public Location getLocation(World world) {
        return world.getLocation(this);
    }
}
