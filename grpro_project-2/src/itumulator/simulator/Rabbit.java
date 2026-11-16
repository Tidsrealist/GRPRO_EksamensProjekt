package itumulator.simulator;

import itumulator.executable.Program;
import itumulator.simulator.Actor;
import itumulator.simulator.Simulator;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Rabbit implements Actor {
    int age;

    Rabbit() {
        age = 0;
    }

    @Override
    public void act(World world){
        this.age++;
        if(this.age > 100) {return;}
        if(this.age > 20) {
            Random energy = new Random(100/age);
            if(energy.nextInt() == 1) {
                return;
            }
        }

        Set<Location> neighbours = world.getEmptySurroundingTiles();
        if(neighbours.isEmpty()){
            return;
        }
        List<Location> list = new ArrayList<>(neighbours);
        Random random = new Random();
        Location l = list.get(random.nextInt(list.size()));
        world.move(this,l);


    }
}
