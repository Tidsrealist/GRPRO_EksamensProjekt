package itumulator.simulator;

import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Burrow implements NonBlocking {
int inhabitantAmount;
ArrayList<Rabbit> inhabitants = new ArrayList<>();

    public Burrow() {

    }

    @Override
    public void spread(World world) {

    }

    public Location getLocation(World world) {
        return world.getLocation(this);
    }

    public void addInhabitant(Rabbit rabbit) {
        inhabitantAmount++;
        inhabitants.add(rabbit);
    }

    public int getInhabitantAmount() {
        return inhabitantAmount;
    }

    public void procreate(World world) {
        new Rabbit().assignBurrow(this);
        for (Rabbit rabbit : inhabitants) {
            if (rabbit.getAge() == 0) {
                rabbit.assignFirstBurrow(world);
                rabbit.setInBurrow(true);
            }
        }
    }
}
