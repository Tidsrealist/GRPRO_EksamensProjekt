package Tests;

import itumulator.simulator.Animals.Carcass;
import itumulator.simulator.Animals.CarcassSmall;
import itumulator.simulator.forages.Fungi;
import itumulator.simulator.forages.Grass;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CarcassTest {
    private World world;
    private Location loc;

    @BeforeEach
    void setUp() {
        world = new World(10);
        loc = new Location(2, 2);
    }

    // --------- carcass spawn ---------
    @Test
    void normalCarcassSpawn() {
        Carcass c = new Carcass(false);
        world.setTile(loc, c);
        assertTrue(world.contains(c));
    }

    @Test
    void normalCarcassSpawnSmall() {
        CarcassSmall c = new CarcassSmall(false);
        world.setTile(loc, c);
        assertTrue(world.contains(c));
    }

    @Test
    void smallCarcassIsSmallerThanNormalCarcass() {
        Carcass c = new Carcass(false);
        CarcassSmall cSmall = new CarcassSmall(false);
        world.setTile(loc, c);
        world.setTile(new Location(1,1), cSmall);
        assertEquals(10,cSmall.getEnergy());
        assertTrue(c.getDecay()>cSmall.getDecay());
    }

}
