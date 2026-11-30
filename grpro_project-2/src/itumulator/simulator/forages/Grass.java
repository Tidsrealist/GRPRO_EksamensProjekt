package itumulator.simulator.forages;

import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Grass implements NonBlocking {
    public void spread(World world){
        world.setCurrentLocation(world.getLocation(this)); // Find græssets nuværende position

        Set<Location> neighbours = world.getEmptySurroundingTiles(); // Find de tomme nabofelter
        List<Location> availableTiles = new ArrayList<>(); // Lav en liste med lokationer, der ikke allerede har græs

        for (Location l : neighbours) { //tilføjer alle de lokationer som ikke har græs eller anden nonblocking tile såsom kaninhuller
            if (!world.containsNonBlocking(l)) {
                availableTiles.add(l);
            }
        }

        // Hvis der ikke er ledige felter, stopper vi
        if (availableTiles.isEmpty()) {
            return;
        }

        // Vælg et tilfældigt felt
        Random random = new Random(availableTiles.size());

        Location l = availableTiles.get(random.nextInt(availableTiles.size()));

        // Opret nyt græs på feltet
        world.setTile(l, new Grass());
    }

    @Override
    public Location getLocation(World world){
        return world.getLocation(this);
    }

}
