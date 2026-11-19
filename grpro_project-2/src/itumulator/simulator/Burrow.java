package itumulator.simulator;

import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.util.*;

import static java.lang.Math.random;

public class Burrow implements NonBlocking {
ArrayList<Rabbit> inhabitants = new ArrayList<>();

    public Burrow() {

    }

    @Override
    public void spread(World world) {

    }

    @Override
    public Location getLocation(World world) {
        return world.getLocation(this);
    }

    public void addInhabitant(Rabbit rabbit) {
        inhabitants.add(rabbit);
    }

    public int getInhabitantAmount() {
        return inhabitants.size();
    }

    public void procreate(World world) {
        Random random = new Random();
        for (int i = 0; i < random.nextInt(1, 3); i++) {
            new Rabbit().assignBurrow(this);
        }
        HashMap entities = (HashMap) world.getEntities();
        List<Rabbit> toRemove = new ArrayList<>();
            for (Rabbit rabbit : inhabitants) {
                if (rabbit.getAge() == 0) {
                    if(!entities.containsKey(rabbit)) {
                        world.add(rabbit);
                    }
                    rabbit.assignFirstBurrow(world);
                    rabbit.setInBurrow(true);
                    toRemove.add(rabbit);
                }
            }
            inhabitants.removeAll(toRemove);
        System.out.println(inhabitants);
        System.out.println(toRemove);
    }
}
