package itumulator.simulator.burrows;

import itumulator.simulator.Animals.Rabbit;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.util.*;

/**
 * Provides a Burrow (Nest/hole/cave/home) for the {@link Rabbit} to sleep in during the night.
 */
public class Burrow implements NonBlocking {
ArrayList<Rabbit> inhabitants = new ArrayList<>();

    /**
     * Creates a new Burrow.
     */
    public Burrow() {

    }

    /**
     * Provides the {@link Location} of the Burrow.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return the {@link Location} of the Burrow.
     */
    @Override
    public Location getLocation(World world) {
        return world.getLocation(this);
    }

    /**
     * Adds a {@link Rabbit} the the list of inhabitants in the Burrow.
     * @param rabbit that will be added.
     */
    public void addInhabitant(Rabbit rabbit) {
        inhabitants.add(rabbit);
    }

    /**
     * Removes a {@link Rabbit} from the inhabitants list
     * @param rabbit to be removed.
     */
    public void removeInhabitant(Rabbit rabbit){
        inhabitants.remove(rabbit);
    }

    /**
     * Provides the amount of inhabitants in the Burrow.
     * @return an integer, the size of the inhabitants list.
     */
    public int getInhabitantAmount() {
        return inhabitants.size();
    }

    /**
     * Provides the list of inhabitants in the Burrow.
     * @return a list, containing all {@link Rabbit} living in the Burrow.
     */
    public List<Rabbit> getInhabitants(){
        return inhabitants;
    }

    /**
     * Called by the rabbits during the first step of night. Creates a new {@link Rabbit} through procreation.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public void procreate(World world) {
        Random random = new Random();
        for (int i = 0; i < random.nextInt(1, 2); i++) {
            new Rabbit().assignBurrow(this);
        }

        HashMap entities = (HashMap) world.getEntities();
        List<Rabbit> toRemove = new ArrayList<>();
            for (Rabbit rabbit : inhabitants) {
                if (rabbit.getAge() == 0) {
                    if(!entities.containsKey(rabbit)) {
                        world.add(rabbit);
                    }
                    rabbit.setBirthPlace(this);
                    rabbit.assignFirstBurrow(world);
                    rabbit.setInBurrow(true);
                    toRemove.add(rabbit);
                }
            }
            for(Rabbit rabbit : toRemove) {
                if(rabbit.getPreferredBurrow() == this) {
                    rabbit.removePreferredBurrow();
                }
            }
    }
}
