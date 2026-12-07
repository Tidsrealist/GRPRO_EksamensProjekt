package itumulator.simulator.burrows;

import itumulator.simulator.Animals.Pack;
import itumulator.simulator.Animals.Wolf;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.util.HashSet;
import java.util.Set;

public class WolfBurrow implements NonBlocking {
protected Set<Wolf> inhabitants = new HashSet<>();
Pack pack;

    public WolfBurrow(Pack pack) {
       this.pack = pack;
       inhabitants.addAll(pack.getMembers());
    }

    @Override
    public Location getLocation(World world) {
        return world.getLocation(this);
    }

    public Pack getPack() {
        return pack;
    }

    public Set<Wolf> getInhabitants() {
        return inhabitants;
    }
}
