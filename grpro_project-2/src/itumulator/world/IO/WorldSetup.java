package itumulator.world.IO;

import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.simulator.*;
import itumulator.world.Location;
import itumulator.world.World;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class WorldSetup {
    private final Random rand = new Random();

    public Program programInit(int size, int displaySize, int delay){ //Program initializer
        Program program = new Program(size, displaySize,delay);
        program.setDisplayInformation(Grass.class, new DisplayInformation(Color.red, "grass"));
        program.setDisplayInformation(Rabbit.class, new DisplayInformation(Color.red, "rabbit-small"));
        program.setDisplayInformation(Burrow.class, new DisplayInformation(Color.red, "hole-small"));
        program.setDisplayInformation(Bear.class, new DisplayInformation(Color.red, "bear"));
        program.setDisplayInformation(Wolf.class, new DisplayInformation(Color.red, "wolf"));
        program.setDisplayInformation(BerryBush.class, new DisplayInformation(Color.blue, "bush-berries"));
        program.setDisplayInformation(Bush.class, new DisplayInformation(Color.blue, "bush"));

        return program;
    }

    public World worldBuilder(World world, WorldInfo info) {
        for (SpawnRequest req : info.spawns()) {
            Pack pack = req.type().equals("wolf") ? new Pack() : null; // one pack per input line

            for (int i = 0; i < req.amount(); i++) {
                Object obj = switch (req.type()) {
                    case "wolf"   -> new Wolf(pack);
                    case "bear"   -> new Bear(req.location());
                    case "rabbit" -> new Rabbit();
                    case "grass"  -> new Grass();
                    default       -> null;
                };
                if (obj != null) place(world, obj, req.location());
            }
        }
        return world;
    }

    private List<Location> findFreeLocation(World world){
        List<Location> freeLocations = new ArrayList<>();
        int size = world.getSize();

        for(int x = 0; x < size; x++) {
            for(int y = 0; y < size; y++) {
                Location location = new Location(x,y);
                freeLocations.add(location);
            }
        }
        return freeLocations;
    }

    private void place(World world, Object obj, Location preferred) {
        Location loc = null;

        if (preferred != null && world.isTileEmpty(preferred)) {
            loc = preferred;
        } else {
            List<Location> free = findFreeLocation(world);
            if (free.isEmpty()) {
                System.out.println("No free tile for " + obj.getClass().getSimpleName());
                return;
            }
            loc = free.get(rand.nextInt(free.size()));
        }
        world.setTile(loc, obj);
    }
}
