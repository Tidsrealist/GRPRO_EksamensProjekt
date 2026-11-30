package Tests;

import itumulator.simulator.Animals.Pack;
import itumulator.simulator.Animals.Rabbit;
import itumulator.simulator.Animals.Wolf;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

public class WolfTest {
    World w;
    int size = 5;
    @BeforeEach
    public void setup() {
        w = new World(size);
    }

    @Test
    public void wolfHunt() {
        Wolf wolf = new Wolf(new Pack());
        Rabbit r = new Rabbit();
        Location l1 = new Location(0,1);
        Location l2 = new Location (1,0);

        w.setTile(l1, wolf);
        w.setTile(l2,r);

        wolf.setHunger(30);
        wolf.act(w);

        Map<Object, Location> entities = w.getEntities();
        Assertions.assertTrue(wolf.getHunger() > 30);
        Assertions.assertFalse(entities.keySet().contains(r));
    }

    @Test
    public void wolfStaysWithPack() {
        Pack p = new Pack();
        Wolf w1 = new Wolf(p);
        Wolf w2 = new Wolf(p);
        Location l1 = new Location(0,1);
        Location l2 = new Location(1,0);

        w.setTile(l1, w1);
        w.setTile(l2,w2);


        for(int i = 0; i < 20; i++) {
            w1.setHunger(100);
            w2.setHunger(100);
            w.setDay();

            w1.act(w);
           w2.act(w);


           w.setCurrentLocation(w.getLocation(w1));
           Set<Location> packArea = w.getSurroundingTiles(3);
           int counter = 0;
           for(Location l : packArea) {
               if(w.getTile(l) == w2) {
                   counter++;
               }
           }

           Assertions.assertTrue(counter > 0);
           Assertions.assertTrue(packArea.contains(w.getLocation(w2)));
        }
    }
}
