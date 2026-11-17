package Tests;

import itumulator.simulator.Person;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;


public class PersonTest {
    World w;
    int size = 2;

    @BeforeEach
    public void setUp(){
        w = new World(size);
    }

    @Test
    public void personMovesDuringDay(){
        Person p = new Person();
        Location l = new Location(0,0);
        w.setDay();
        w.setCurrentLocation(l);
        w.setTile(l,p);

        p.act(w);

        Location n = w.getLocation(p);
        Assertions.assertNull(w.getTile(l));
        Assertions.assertNotNull(n);
        Assertions.assertNotEquals(l,n);
    }

    @Test
    public void personDoesNotMoveWhenNoEmptyTilesExist() {

        Person p1 = new Person(); // personen vi tester
        Person p2 = new Person();
        Person p3 = new Person();
        Person p4 = new Person();

        Location l1 = new Location(0, 0);
        Location l2 = new Location(0, 1);
        Location l3 = new Location(1, 0);
        Location l4 = new Location(1, 1);

        w.setDay();

        w.setTile(l1, p1);
        w.setTile(l2, p2);
        w.setTile(l3, p3);
        w.setTile(l4, p4);

        w.setCurrentLocation(l1);

        p1.act(w);

        Assertions.assertEquals(l1, w.getLocation(p1));
    }
}
