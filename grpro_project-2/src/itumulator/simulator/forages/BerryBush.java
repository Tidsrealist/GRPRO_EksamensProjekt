package itumulator.simulator.forages;

import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

public class BerryBush implements Actor {

    public BerryBush() {

    }

    public Location getLocation(World world) {
        return world.getLocation(this);
    }

    public void eaten(World world) {
        Location l = world.getLocation(this);
        world.remove(this);
        Bush b = new Bush();
        world.setTile(l, b);
        world.delete(this);
    }

    @Override
    public void act(World world) {

    }
}
