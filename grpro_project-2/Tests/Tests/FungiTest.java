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

class FungiTest {
    private World world;
    private Location fungiLoc;

    @BeforeEach
    void setUp() {
        world = new World(20);
        fungiLoc = new Location(5, 5);
    }

    // --------- fungi placement ---------
    @Test
    void fungiIsPlacedInWorldWhenCreated() {
        Fungi f = new Fungi(fungiLoc, world, 100);
        assertSame(f, world.getTile(fungiLoc));
    }

    // --------- fungi cooldown ---------
    @Test
    void fungiCooldownGoesDown(){
        Fungi f = new Fungi(fungiLoc, world, 100);
        f.act(world);

        assertEquals(90,f.deathCountdown);
        assertSame(f, world.getTile(fungiLoc));
    }

    // --------- fungi spreads ---------
    @Test
    void spreadToCarcass(){
        Fungi f = new Fungi(fungiLoc, world, 100);
        Carcass c = new Carcass(false);
        world.setTile(new Location(7,6),c);
        f.act(world);
        assertTrue(c.getFungiBool());
    }
    @Test
    void spreadToSmallCarcass(){
        Fungi f = new Fungi(fungiLoc, world, 100);
        Carcass c = new CarcassSmall(false);
        world.setTile(new Location(7,6),c);
        f.act(world);
        assertTrue(c.getFungiBool());
    }

    @Test
    void fungiCantSpreadOutOfReach(){
        Fungi f = new Fungi(new Location(19,19), world, 100);
        Carcass c = new Carcass(false);
        world.setTile(new Location(0,0),c);
        f.act(world);
        assertFalse(c.getFungiBool());
    }

    @Test
    void fungiCantSpreadToCarcassAlreadyWithFungi(){
        Fungi f = new Fungi(fungiLoc, world, 100);
        Carcass c = new Carcass(true);
        world.setTile(new Location(0,0),c);
        assertFalse(f.canSpread(world));
    }

    @Test
    void fungiCanSpreadToAllNearby(){
        Fungi f = new Fungi(fungiLoc, world, 100);
        Carcass c = new Carcass(false);
        CarcassSmall small = new CarcassSmall(false);
        world.setTile(new Location(0,0),c);
        world.setTile(new Location(1,0),small);
        f.act(world);
        assertTrue(c.getFungiBool());
        assertTrue(small.getFungiBool());
    }

    @Test
    void spreadingResetsDeathCountdownTo200() {
        Fungi f = new Fungi(fungiLoc, world, 50);
        world.setTile(new Location(6, 6), new Carcass(false));

        f.act(world);

        assertEquals(200, f.deathCountdown);
    }

    @Test
    void countdownKeepsDecreasingWhenNothingToSpreadTo() {
        Fungi f = new Fungi(fungiLoc, world, 50);

        f.act(world);
        f.act(world);

        assertEquals(30, f.deathCountdown);
    }

    // --------- fungi dies & leaves grass ---------
    @Test
    void fungiLeavesGrassWhenDead() {
        Fungi f = new Fungi(fungiLoc, world, 0);

        f.act(world);

        assertFalse(world.contains(f));
        assertInstanceOf(Grass.class, world.getNonBlocking(fungiLoc));
    }

    @Test
    void fungiDiesAfterEnoughTicks() {
        Fungi f = new Fungi(fungiLoc, world, 20);
        f.act(world); //countdown from 20-10
        f.act(world); // 10-0
        assertTrue(world.contains(f));
        f.act(world); // 0 dead
        assertFalse(world.contains(f));
    }

}