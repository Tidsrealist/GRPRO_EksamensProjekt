package itumulator.simulator.Animals;

import itumulator.simulator.burrows.WolfBurrow;
import itumulator.world.World;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class Pack{
    protected Set<Wolf> members = new HashSet<>();
    protected WolfBurrow packBurrow;

    public void join(Wolf wolf){
        members.add(wolf);
    }

    public void assignPackBurrow(WolfBurrow burrow) {
        packBurrow = burrow;
    }

    public WolfBurrow getPackBurrow() {
        return packBurrow;
    }

    public void remove(Wolf wolf){
        members.remove(wolf);
    }

    //checks if a given wolf is a member of the pack.
    public boolean isMember(Wolf wolf){
        return members.contains(wolf); //List.contains does the same as a for each loop if(w.equals(wolf))
    }

    public void procreate(World world) {
        if(members.size() > 1) {
            Random random = new Random();

            if (random.nextInt(10) > 8) {
                Wolf w = new Wolf(this);
                world.add(w);
                w.setInBurrow(true);
            }
        }
    }

    public Set<Wolf> getMembers(){
        return members;
    }
}
