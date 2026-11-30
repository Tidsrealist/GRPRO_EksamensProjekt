package Tests;

import itumulator.simulator.Animals.Bear;
import itumulator.simulator.Animals.Pack;
import itumulator.simulator.Animals.Rabbit;
import itumulator.simulator.Animals.Wolf;
import itumulator.simulator.forages.BerryBush;
import itumulator.world.World;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import itumulator.world.Location;

import java.util.Map;
import java.util.Set;

public class BearTest {
    World w;
    int size = 5;
    @BeforeEach
    public void setup() {
        w = new World(size);
    }

    @Test
    public void bearHunt() {
        Location territory = new Location(0,0);
        Bear b = new Bear(territory);
        Wolf w1 = new Wolf(new Pack());
        Rabbit r = new Rabbit();

        w.setTile(new Location(0,0), b);
        w.setTile(new Location(1,0), w1);
        w.setTile(new Location(0,1), r);

        b.setHunger(40);
        b.act(w);
        b.setHunger(40);
        b.act(w);

        Map<Object, Location> entities = w.getEntities();
        Assertions.assertFalse(entities.keySet().contains(w1));
        Assertions.assertFalse(entities.keySet().contains(r));
        Assertions.assertTrue(b.getHunger() > 40);
    }

    @Test
    public void bearStaysInTerritory() {
        Bear b = new Bear(new Location(3,3));
        w.setTile(new Location(3,3), b);

        for(int i = 0; i < 20; i++) {
            b.act(w);
            Set<Location> territory = w.getSurroundingTiles(b.getTerritoryCenter(), 3);
            Assertions.assertTrue(territory.contains(w.getLocation(b)));
        }
    }

    @Test
    public void bearEatsBerry() {
        Bear b = new Bear(new Location(1,1));
        w.setTile(new Location(1,1), b);
        BerryBush bb = new BerryBush();
        w.setTile(new Location(0,1), bb);

        b.act(w);

        Map<Object, Location> entities = w.getEntities();
        Assertions.assertFalse(entities.containsKey(bb));
    }
}
