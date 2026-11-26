package Tests;

import itumulator.simulator.Burrow;
import itumulator.simulator.Grass;
import itumulator.simulator.Rabbit;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Random;
import java.util.Set;

public class GrassTest {
World w;
int size = 3;
    @BeforeEach
    public void setup() {
        w = new World(size);
    }

    @Test
    public void grassSpawnsRandomly() {
        Grass g = new Grass();
        Random random = new Random();
        Location l = new Location(random.nextInt(2), random.nextInt(2));
        w.setTile(l,g);

        Assertions.assertNotNull(w.getLocation(g));
        Assertions.assertEquals(w.getLocation(g), l);
    }

    @Test
    public void grassSpreading() {
        Grass g = new Grass();
        Location l = new Location(0,0);
        w.setCurrentLocation(l);
        w.setTile(l,g);

        g.spread(w);

        int amountOfGrass = 1;
        Set<Location> Surrounding = w.getSurroundingTiles();
        for(Location location : Surrounding) {
            if(w.containsNonBlocking(location)) {
                amountOfGrass++;
            }
        }

        Assertions.assertTrue(amountOfGrass > 1);
    }

    @Test
    public void animalsStandOnGrass() {
        Grass g = new Grass();
        Rabbit r = new Rabbit();
        Location l = new Location(0,0);

        w.setTile(l,g);
        w.setTile(l,r);

        Assertions.assertEquals(w.getLocation(r), w.getLocation(g));
    }
}
