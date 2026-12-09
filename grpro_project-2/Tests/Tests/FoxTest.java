package Tests;

import itumulator.simulator.Animals.*;
import itumulator.simulator.burrows.Burrow;
import itumulator.simulator.burrows.WolfBurrow;
import itumulator.simulator.forages.BerryBush;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FoxTest {

    /** A rabbit that always reports being asleep in its burrow. */
    private static class SleepingRabbit extends Rabbit {
        @Override
        public boolean isInBurrow() {
            return true;
        }
    }

    private World world;

    @BeforeEach
    void setUp() {
        world = new World(7);
        world.setNight();

    }

    //--------------- Helper ---------------

    private Fox placeFox(int x, int y) {
        Fox f = new Fox();
        world.setTile(new Location(x, y), f);
        return f;
    }

    private Burrow placeRabbitBurrow(int x, int y, Rabbit rabbit) {
        Burrow b = new Burrow();
        world.setTile(new Location(x, y), b);
        b.addInhabitant(rabbit);
        world.add(rabbit);
        return b;
    }

    private long countFoxes() {
        return world.getEntities().keySet().stream().filter(o -> o instanceof Fox).count();
    }

    // --------------- death ---------------

    @Test
    void foxWithNoEnergyDiesAndIsRemoved() {
        Fox fox = placeFox(0, 0);
        fox.setEnergy(0);
        assertTrue(fox.deathCheck(world));
        assertFalse(world.contains(fox));
    }

    // --------------- eating & raiding ---------------

    @Test
    void foxEatsBerryWhenHungry() {
        world.setTile(new Location(3, 3), new BerryBush());
        Fox fox = placeFox(2,2);
        fox.setEnergy(50);
        fox.act(world);

        assertTrue(fox.getEnergy() > 50);
    }

    @Test
    void foxDoesNotEatBerryWhenFull() {
        world.setTile(new Location(3, 3), new BerryBush());
        Fox fox = placeFox(3, 4);
        fox.setEnergy(150);

        fox.act(world);

        assertTrue(fox.getEnergy() <= 150);
    }

    @Test
    void foxEatsCarcassWhenNotFull() {
        world.setTile(new Location(3, 3), new Carcass(false));
        Fox fox = placeFox(3, 4);
        fox.setEnergy(50);
        fox.act(world);

        assertTrue(fox.getEnergy() > 50);
    }

    @Test
    void raidKillsRabbitAndGivesEnergy() {
        Burrow burrow = placeRabbitBurrow(3, 3, new SleepingRabbit());
        Fox fox = placeFox(3, 4);
        fox.setEnergy(10);

        fox.act(world);

        assertTrue(burrow.getInhabitants().isEmpty());
        assertTrue(fox.getEnergy() > 10);
    }

    @Test
    void foxDoesNotRaidWhenFull() {
        placeRabbitBurrow(3, 3, new SleepingRabbit());
        Fox fox = placeFox(3, 4);
        fox.setEnergy(150);

        fox.act(world);

        assertEquals("fox", fox.getInformation().getImageKey());
    }


    // --------------- Sleep ---------------
    @Test
    void foxSleepsInWolfBurrowDuringDay(){
        WolfBurrow den = new WolfBurrow(new Pack());
        world.setTile(new Location(2, 3), den);
        Fox fox = placeFox(2,4);

        world.setDay();

        fox.act(world);

        assertTrue(fox.inBurrow);
    }

    @Test
    void foxSleepsInNearestWolfBurrow() {
        world.setTile(new Location(0, 0), new WolfBurrow(new Pack()));
        world.setTile(new Location(5, 6), new WolfBurrow(new Pack()));
        world.setDay();
        Fox fox = placeFox(4,6);
        fox.act(world);

        assertEquals(new Location(5, 6), fox.restSpot);
    }

    @Test
    void foxSleepsWhereItStandsWhenThereIsNoWolfBurrow() {
        Fox fox = placeFox(3, 3);
        world.setDay();

        fox.act(world);

        assertTrue(fox.inBurrow);
        assertEquals(new Location(3, 3), fox.restSpot);
    }

    @Test
    void sleepingFoxLosesNoEnergy() {
        Fox fox = placeFox(3, 3);
        world.setDay();
        fox.act(world);                 // falls asleep
        int energyBefore = fox.getEnergy();

        fox.act(world);
        fox.act(world);

        assertEquals(energyBefore, fox.getEnergy());
    }

    // --------------- breeding ---------------
    @Test
    void foxBreedsWithNeabyFox() {
        Fox fox1 = placeFox(3, 3);
        Fox fox2 = placeFox(3, 2);
        fox1.setHungerThreshold(50);
        fox2.setHungerThreshold(50);

        fox1.setAge(11);
        fox2.setAge(11);

        long foxAmountBefore = countFoxes();



        while(!(foxAmountBefore < countFoxes())){
            fox1.setEnergy(150);
            fox2.setEnergy(150);
            fox1.act(world);
            fox2.act(world);
        }
        assertTrue(foxAmountBefore < countFoxes());
    }


    // --------------- fox sprite ---------------

    @Test
    void foxStartsWithNormalSprite() {
        Burrow burrow = new Burrow();
        world.setTile(new Location(2, 2), burrow);

        Rabbit rabbit = new SleepingRabbit();
        burrow.addInhabitant(rabbit);
        world.add(rabbit);                      // in the world, but not on the map

        Fox fox = placeFox(1,2);
        fox.setEnergy(10);                      // hungry
        world.setTile(new Location(2, 3), fox); // right next to the burrow
        fox.act(world);

        assertEquals("fox", fox.getInformation().getImageKey());
    }

    @Test
    void foxShowsRabbitSpriteAfterRaid() {
        Burrow burrow = new Burrow();
        world.setTile(new Location(2, 2), burrow);

        Rabbit rabbit = new SleepingRabbit();
        burrow.addInhabitant(rabbit);
        world.add(rabbit);                      // in the world, but not on the map

        Fox fox = placeFox(1,2);
        fox.setEnergy(10);                      // hungry
        world.setTile(new Location(2, 3), fox); // right next to the burrow
        fox.act(world);

        fox.act(world);
        assertEquals("fox-with-rabbit", fox.getInformation().getImageKey());
    }

    @Test
    void foxGoesBackToNormalSpriteAfterCarryTurns() {

        Burrow burrow = new Burrow();
        world.setTile(new Location(2, 2), burrow);

        Rabbit rabbit = new SleepingRabbit();
        burrow.addInhabitant(rabbit);
        world.add(rabbit);                      // in the world, but not on the map

        Fox fox = placeFox(1,2);
        fox.setEnergy(10);                      // hungry
        world.setTile(new Location(2, 3), fox); // right next to the burrow
        fox.act(world);                         // raid, carryTicks = 5

        for (int i = 0; i < 4; i++) {
            fox.act(world);
            assertEquals("fox-with-rabbit", fox.getInformation().getImageKey(),
                    "should still carry the rabbit after " + (i + 1) + " more turns");
        }

        fox.act(world);                         // 5th tick after the raid
        assertEquals("fox", fox.getInformation().getImageKey());
    }
}