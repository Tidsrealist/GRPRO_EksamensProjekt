package itumulator.simulator.forages;

import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.util.Random;

public class Bush implements Actor {
int timeTillRipe;

    public Bush() {
        this.timeTillRipe = 0;
    }

    public void grow() {
        Random random = new Random();
        if(random.nextInt(5) > 2) {
            timeTillRipe++;
        }
    }

    public void regrow(World world) {
        Location l = world.getLocation(this);
        world.remove(this);
        BerryBush b = new BerryBush();
        world.setTile(l, b);
        world.delete(this);
    }

    public Location getLocation(World world) {
        return world.getLocation(this);
    }

    @Override
    public void act(World world) {
        grow();
        if(timeTillRipe > 10) {
            regrow(world);
        }
    }
}
