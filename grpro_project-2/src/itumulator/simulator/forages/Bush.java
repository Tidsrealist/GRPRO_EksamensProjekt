package itumulator.simulator.forages;

import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.util.Random;

/**
 * Provides a bush without berries, that will slowly regrow into a {@link BerryBush}.
 */
public class Bush implements Actor {
int timeTillRipe;

    /**
     * Creates a bush. The time until it ripens is initialized at 0.
     */
    public Bush() {
        this.timeTillRipe = 0;
    }

    /**
     * Does a random check. There is a 60% chance that it will get a step closer to regrowing berries.
     */
    public void grow() {
        Random random = new Random();
        if(random.nextInt(5) > 2) {
            timeTillRipe++;
        }
    }

    /**
     * The bush is deleted, and in its place, a {@link BerryBush} will be placed.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public void regrow(World world) {
        Location l = world.getLocation(this);
        world.remove(this);
        BerryBush b = new BerryBush();
        world.setTile(l, b);
        world.delete(this);
    }

    /**
     * provides the {@link Location} of the Bush.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return a {@link Location} for the Bush.
     */
    public Location getLocation(World world) {
        return world.getLocation(this);
    }

    /**
     * Calls {@link grow()} once. If timeTillRipe has reached above 10, {@link regrow(World)} will be called.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {
        grow();
        if(timeTillRipe > 10) {
            regrow(world);
        }
    }
}
