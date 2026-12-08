package itumulator.simulator.Animals;

import itumulator.simulator.burrows.WolfBurrow;
import itumulator.world.World;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Provides an abstraction to handle wolfpacks.
 */

public class Pack {
    protected Set<Wolf> members = new HashSet<>();
    protected WolfBurrow packBurrow;

    /**
     * adds a new wolf to the pack
     *
     * @param wolf that will be added.:
     */
    public void join(Wolf wolf) {
        members.add(wolf);
    }

    /**
     * assigns the {@link WolfBurrow} where the pack will sleep.
     *
     * @param burrow the specific {@link WolfBurrow} where the pack will sleep.
     */
    public void assignPackBurrow(WolfBurrow burrow) {
        packBurrow = burrow;
    }

    /**
     * provides the pack's {@link WolfBurrow}
     * @return the shared {@link WolfBurrow} for the pack.
     */
    public WolfBurrow getPackBurrow() {
        return packBurrow;
    }

    /**
     * removes a wolf from the pack.
     * @param wolf to be removed.
     */
    public void remove(Wolf wolf) {
        members.remove(wolf);
    }

    //checks if a given wolf is a member of the pack.
    public boolean isMember(Wolf wolf) {
        return members.contains(wolf); //List.contains does the same as a for each loop if(w.equals(wolf))
    }

    /**
     * let's the wolves within the pack procreate within their {@link WolfBurrow} during the nighttime.
     * If more than 2 wolves are sleeping in the burrow, each will call this method. There is a random chance of a baby
     * for each call.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public void procreate(World world) {
        if (members.size() > 1) {
            Random random = new Random();

            if (random.nextInt(10) > 8) {
                Wolf w = new Wolf(this);
                world.add(w);
                w.setInBurrow(true);
            }
        }
    }

    /**
     * Provides the Set of members in the pack
     * @return a Set of all members in the pack.
     */
    public Set<Wolf> getMembers() {
        return members;
    }
}
