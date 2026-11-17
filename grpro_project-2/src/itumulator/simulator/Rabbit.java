package itumulator.simulator;

import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Rabbit implements Actor {
    int age;
    int hunger;

    public Rabbit() {
        this.age = 0;
        this.hunger = 100;
    }

    @Override
    public void act(World world){
        this.starvationCheck(world);
        this.age++;
        this.hunger = this.hunger - 10;

        this.eat(world);

        if(this.age > 100) {return;}
        if(this.age > 20) {
            Random energy = new Random(100/age);
            if(energy.nextInt() == 1) {
                return;
            }
        }

        Set<Location> neighbours = world.getEmptySurroundingTiles();
        if (neighbours.isEmpty()) {
            return;
        }
        if(hunger < 50) {
            for (Location l : neighbours) {
                if (world.containsNonBlocking(l)) {
                    world.move(this, l);
                    return;
                }
            }
        }
        List<Location> list = new ArrayList<>(neighbours);
        Random random = new Random();
        Location l = list.get(random.nextInt(list.size()));
        world.move(this,l);


    }

    public void eat(World world) {
        Location l = world.getLocation(this);

        if(world.containsNonBlocking(l)) { //If rabbit's current location has grass, it will be deleted.
            world.delete(world.getNonBlocking(world.getLocation(this)));
            this.hunger = this.hunger + 20;
        }

    }

    public void starvationCheck(World world) {
        if(hunger == 0) {
            world.delete(this);
        }
    }
}
