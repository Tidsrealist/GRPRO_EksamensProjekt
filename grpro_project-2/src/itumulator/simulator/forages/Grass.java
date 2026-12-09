package itumulator.simulator.forages;

import itumulator.simulator.Animals.Rabbit;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Provides a patch of grass, edible by {@link Rabbit} and slowly spreading across the world.
 */
public class Grass implements NonBlocking {

    /**
     * Checks to see, if any surrounding tiles are without a {@link NonBlocking} object.
     * If any are available, the Grass might spread.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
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

    /**
     * Provides the {@link Location} of the Grass.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @return a {@link Location} describing the placement of the Grass.
     */
    @Override
    public Location getLocation(World world){
        return world.getLocation(this);
    }

}
