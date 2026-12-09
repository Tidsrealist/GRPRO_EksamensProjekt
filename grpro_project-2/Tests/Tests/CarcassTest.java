package Tests;

import itumulator.simulator.Animals.*;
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

    // --------- carcass vs carcassSmall ---------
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
        Carcass cSmall = new CarcassSmall(false);
        world.setTile(loc, c);
        world.setTile(new Location(1,1), cSmall);
        assertTrue(c.getEnergy()>cSmall.getEnergy());
        assertTrue(c.getDecay()>cSmall.getDecay());
    }

    // --------- carcass decay and ---------
    @Test
    void carcassDecays() {
        Carcass c = new Carcass(false);
        Carcass cSmall = new CarcassSmall(false);
        world.setTile(loc, c);
        world.setTile(new Location(1,1), cSmall);
        c.act(world);
        cSmall.act(world);
        assertEquals(95, c.getDecay());
        assertEquals(75, cSmall.getDecay());
    }

    @Test
    void carcassIsRemovedWhenFullyDecayed() {
        Carcass c = new Carcass(false);
        world.setTile(loc, c);
        c.setDecay(100); // decay = 0

        c.act(world);

        assertFalse(world.contains(c));
        assertNull(world.getTile(loc));
    }

    @Test
    void carcassWithoutFungiLeavesNothingWhenDecayed() {
        Carcass c = new Carcass(false);
        world.setTile(loc, c);
        c.setDecay(100);

        c.act(world);

        assertNull(world.getTile(loc));
    }

    @Test
    void carcassWithFungiLeavesFungiWhenDecayed() {
        Carcass c = new Carcass(true);
        world.setTile(loc, c);
        c.setDecay(100);

        c.act(world);

        assertFalse(world.contains(c));
        assertInstanceOf(Fungi.class, world.getTile(loc));
    }

    // --------- dead animal leaves carcass according to their size ---------

    @Test
    void deadRabbitLeavesSmallCarcass() {
        Rabbit r = new Rabbit();
        world.setTile(loc, r);
        r.die(world);
        assertInstanceOf(CarcassSmall.class, world.getTile(loc));
    }

    @Test
    void deadWolfLeavesNormalCarcass(){
        Wolf wolf = new Wolf(new Pack());
        world.setTile(loc, wolf);
        wolf.die(world);
        assertInstanceOf(Carcass.class, world.getTile(loc));
    }

}
