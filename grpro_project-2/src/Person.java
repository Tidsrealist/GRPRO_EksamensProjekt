import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Person implements Actor {
    boolean hasDog = false;
    Person(boolean hasDog){
        if(this.hasDog){
            this.hasDog = hasDog;
            Dog dog = new Dog();
        } else{
            this.hasDog = false;
        }
    }
    @Override
    public void act(World world){
        Set<Location> neighbours = world.getEmptySurroundingTiles();
        List<Location> list = new ArrayList<>(neighbours);
        Random random = new Random();
        Location l = list.get(random.nextInt(list.size()));
        world.move(this,l);
        if(world.isNight()){
            world.delete(this);
        }
    }
}
