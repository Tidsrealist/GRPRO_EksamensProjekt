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

public class Tema1Test {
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

    @Test
    public void rabbitSpawnsRandomly() {
        Rabbit r = new Rabbit();
        Random random = new Random();
        Location l = new Location(random.nextInt(3), random.nextInt(3));
        w.setTile(l,r);

        Assertions.assertNotNull(w.getLocation(r));
        Assertions.assertEquals(w.getLocation(r), l);
    }

    @Test
    public void rabbitsDie() {
        Rabbit r = new Rabbit();
        Location l = new Location(0,0);
        w.setTile(l,r);

        for(int i = 0; i < 11; i++) {
            r.act(w);
        }

        HashMap entities = (HashMap) w.getEntities();
        Assertions.assertFalse(entities.containsKey(r));
    }

    @Test
    public void rabbitsEatGrass() {
        Rabbit r = new Rabbit();
        int startHunger = r.getHunger();
        Grass g = new Grass();
        Location l = new Location(0,0);
        w.setTile(l,r);
        w.setTile(l,g);

        r.act(w);

        HashMap entities = (HashMap) w.getEntities();
        Assertions.assertFalse(entities.containsKey(g));
        Assertions.assertNotEquals(startHunger,r.getHunger());
    }

    @Test
    public void rabbitsDieOfStarvation() {
        Rabbit r = new Rabbit();
        Location l = new Location(0,0);
        w.setTile(l,r);

        for(int i = 0; i < 11; i++) {
            System.out.println(r.getHunger());
            r.act(w);
        }
        HashMap entities = (HashMap) w.getEntities();
        Assertions.assertFalse(entities.containsKey(r));
    }

    @Test
    public void rabbitEnergyBasedOnAge() {
        Rabbit r = new Rabbit();
        Location l = new Location(0,0);
        w.setTile(l,r);
        HashMap entities = (HashMap) w.getEntities();

        for(int i = 0; i < 51; i++) {
                System.out.println(r.getAge());
                r.setHunger(100);
                r.act(w);
        }

        HashMap entities2 = (HashMap) w.getEntities();
        Assertions.assertFalse(entities2.containsKey(r));
    }

    @Test
    public void rabbitsReproduce() {
        Location l1 = new Location(0,1);
        Location l2 = new Location(1,0);
        Rabbit r1 = new Rabbit();
        Rabbit r2 = new Rabbit();
        Burrow burrow = new Burrow();
        w.setTile(l1, burrow);
        w.setTile(l1,r1);
        w.setTile(l2,r2);
        r1.assignBurrow(burrow);
        r2.assignBurrow(burrow);
        w.setNight();
        r1.findBurrow(w);
        r2.findBurrow(w);
        w.step();

        r1.act(w);
        r2.act(w);

        w.setDay();

        r1.act(w);
        r2.act(w);



        HashMap entities = (HashMap) w.getEntities();
        System.out.println(entities);
        int amountOfRabbits = 0;
        for(Object obj : entities.keySet()) {
            if(obj instanceof Rabbit) {
                amountOfRabbits++;
            }
        }

        Assertions.assertTrue(amountOfRabbits > 2);
    }

    @Test
    public void rabbitsDiggingHoles() {
        Location l = new Location(0,0);
        Rabbit r = new Rabbit();
        w.setTile(l,r);
        w.setNight();

        r.act(w);

        HashMap entities = (HashMap) w.getEntities();
        boolean hasBurrow = entities.keySet().stream().anyMatch(Burrow.class::isInstance);
        Assertions.assertTrue(hasBurrow);
    }

    @Test
    public void burrowsSpawnRandomly() {
        Burrow b  = new Burrow();
        Random random = new Random();
        Location l = new Location(random.nextInt(2), random.nextInt(2));
        w.setTile(l,b);

        Assertions.assertNotNull(w.getLocation(b));
        Assertions.assertEquals(w.getLocation(b), l);
    }

    @Test
    public void animalsStandingOnBurrow() {
        Burrow b = new Burrow();
        Rabbit r = new Rabbit();
        Location l = new Location(0,0);

        w.setTile(l,b);
        w.setTile(l,r);

        Assertions.assertEquals(w.getLocation(r), w.getLocation(b));
    }
}
