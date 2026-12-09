package itumulator.simulator.burrows;

import itumulator.simulator.Animals.Pack;
import itumulator.simulator.Animals.Wolf;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.util.HashSet;
import java.util.Set;

/**
 * Provides a Burrow (Nest/hole/cave/home) for the {@link Wolf} to sleep in during the night.
 */
public class WolfBurrow implements NonBlocking {
protected Set<Wolf> inhabitants = new HashSet<>();
Pack pack;

    /**
     * Creates a WolfBurrow. Also initializes the {@link Pack} that inhabits the WolfBurrow.
     * All {@link Wolf} in the pack, are added to the WolfBurrow's list of inhabitants.
     * @param pack
     */
    public WolfBurrow(Pack pack) {
       this.pack = pack;
       inhabitants.addAll(pack.getMembers());
    }

    /**
     * Provides the {@link Location} of the WolfBurrow.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return a {@link Location} for the WolfBurrow.
     */
    @Override
    public Location getLocation(World world) {
        return world.getLocation(this);
    }

    /**
     * Provides the {@link Pack} residing in the WolfBurrow.
     * @return a {@link Pack} of wolves, that sleep in the WolfBurrow.
     */
    public Pack getPack() {
        return pack;
    }

    /**
     * Provides the inhabitants in the WolfBurrow.
     * @return a set, with all {@link Wolf} that reside in the WolfBurrow.
     */
    public Set<Wolf> getInhabitants() {
        return inhabitants;
    }
}
