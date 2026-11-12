import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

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
    public void isEmptyTiles(){
        Person p = new Person();
        Person p2 = new Person();
        Location l = new Location(0,0);
        Location l2 = new Location(1,0);
        w.setDay();
        w.setCurrentLocation(l);
        w.setCurrentLocation(l2);
        w.setTile(l,p);
        w.setTile(l2,p2);

        p.act(w);

        Location lp1 = w.getLocation(p);
        Location lp2 = w.getLocation(p2);

        Assertions.assertNotEquals(lp1,lp2);
    }
}
