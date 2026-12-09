package itumulator.simulator.forages;

import itumulator.simulator.Actor;
import itumulator.simulator.Animals.Bear;
import itumulator.simulator.Animals.Fox;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

/**
 * Provides a ripe bush with berries, eaten by the {@link Bear} and {@link Fox}
 */
public class BerryBush implements Actor {

    /**
     * Creates a BerryBush.
     */
    public BerryBush() {

    }

    /**
     * Provides the {@link Location} of the BerryBush
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return a {@link Location}, describing the placement of the BerryBush.
     */
    public Location getLocation(World world) {
        return world.getLocation(this);
    }

    /**
     * The berries on the bush are eaten.
     * The BerryBush will be deleted, and replaced by a {@link Bush}.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public void eaten(World world) {
        Location l = world.getLocation(this);
        world.remove(this);
        Bush b = new Bush();
        world.setTile(l, b);
        world.delete(this);
    }

    /**
     * Not for use. Only exists because BerryBush is an {@link Actor}.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {

    }
}
