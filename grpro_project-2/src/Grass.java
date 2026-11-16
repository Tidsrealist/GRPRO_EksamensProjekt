import itumulator.executable.DisplayInformation;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Grass implements NonBlocking {
    public void spread(World world){
        Set<Location> neighbours = world.getEmptySurroundingTiles();
        if(neighbours.isEmpty()){
            return;
        }
        List<Location> list = new ArrayList<>(neighbours);
        Random random = new Random();
        Location l = list.get(random.nextInt(list.size()));
        if(world.isTileEmpty(l)){
            world.setTile(l,this);
        }
    }

}
