package itumulator.world.IO;

import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.simulator.Actor;
import itumulator.simulator.Animals.*;
import itumulator.simulator.burrows.Burrow;
import itumulator.simulator.burrows.WolfBurrow;
import itumulator.simulator.forages.BerryBush;
import itumulator.simulator.forages.Bush;
import itumulator.simulator.forages.Fungi;
import itumulator.simulator.forages.Grass;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The WorldSetup takes the data gathered by the {@link InputParser} and turns it into the world described by the input file.
 */
public class WorldSetup {
  private final Random rand = new Random();

    /**
     *
     * @param size of the world. It is a square, and the size is the length of one side.
     * @param displaySize the size of the window displayed.
     * @param delay between each step, in ms.
     * @return the {@link Program} ready to be simulated.
     */
    public Program programInit(int size, int displaySize, int delay){ //Program initializer
        Program program = new Program(size, displaySize,delay);
        program.setDisplayInformation(Grass.class, new DisplayInformation(Color.red, "grass"));
        program.setDisplayInformation(Rabbit.class, new DisplayInformation(Color.red, "rabbit-small"));
        program.setDisplayInformation(Burrow.class, new DisplayInformation(Color.red, "hole-small"));
        program.setDisplayInformation(Bear.class, new DisplayInformation(Color.red, "bear"));
        program.setDisplayInformation(Wolf.class, new DisplayInformation(Color.red, "wolf"));
        program.setDisplayInformation(BerryBush.class, new DisplayInformation(Color.blue, "bush-berries"));
        program.setDisplayInformation(Bush.class, new DisplayInformation(Color.blue, "bush"));
        program.setDisplayInformation(WolfBurrow.class, new DisplayInformation(Color.blue, "hole"));
        program.setDisplayInformation(CarcassSmall.class, new DisplayInformation(Color.gray, "carcass-small"));
        program.setDisplayInformation(Carcass.class, new DisplayInformation(Color.gray, "carcass"));
        program.setDisplayInformation(Fungi.class, new DisplayInformation(Color.gray, "fungi-small"));
        program.setDisplayInformation(SleepingBear.class, new DisplayInformation(Color.blue,"bear-sleeping"));
        program.setDisplayInformation(Fox.class, new DisplayInformation(Color.orange, "fox"));
        return program;
    }

    /**
     * Goes through the list of {@link SpawnRequest} created by the {@link InputParser} and gets everything spawned into the world.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @param info the {@link WorldInfo} created by the {@link InputParser}
     */
    public void worldBuilder(World world, WorldInfo info) {
        for (SpawnRequest req : info.getSpawns()) {
            Pack pack = req.getType().equals("wolf") ? new Pack() : null; // one pack per input line
            boolean withFungi = "fungi".equals(req.getSubType());

            for (int i = 0; i < req.getAmount(); i++) {
                Object obj = switch (req.getType()) {
                    case "wolf"   -> {
                        assert pack != null;
                        yield new Wolf(pack);
                    }
                    case "bear"    -> new Bear(req.getLocation());
                    case "rabbit"  -> new Rabbit();
                    case "grass"   -> new Grass();
                    case "berry"   -> new BerryBush();
                    case "carcass" -> new Carcass(withFungi);
                    case "fox"     -> new Fox();
                    default        -> null;
                };
                if (obj != null) place(world, obj, req.getLocation());
            }
        }
    }

    /**
     * Makes sure that a Blocking object {@link Actor} isn't placed on top of another.
     * Makes sure that a {@link NonBlocking} object ins't placed on top of another.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @param obj The object being placed.
     * @param loc The {@link Location} that will be checked for availability.
     * @return a boolean value, describing if the object can be placed or not.
     */
    private boolean canPlace(World world, Object obj, Location loc) {
        if (obj instanceof NonBlocking) {
            return !world.containsNonBlocking(loc);   // only one non-blocking per tile
        }
        return world.isTileEmpty(loc);                // animals etc.
    }

    /**
     * Creates a list of all free {@link Location} in the world.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @param obj Object that will be placed.
     * @return a list of all free {@link Location}
     */
    private List<Location> findFreeLocations(World world, Object obj) {
        List<Location> free = new ArrayList<>();
        int size = world.getSize();
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                Location l = new Location(x, y);
                if (canPlace(world, obj, l)) free.add(l);
            }
        }
        return free;
    }

    /**
     * Places an object in the world, with a preferred {@link Location}.
     * If the {@link Location} is unavailable, an alternative free one will be found.
     * @param world providing details of the position on which the actor is currently located and much more.
     * @param obj the Object that will be placed.
     * @param preferred {@link Location} to place the Object.
     */
    private void place(World world, Object obj, Location preferred) {
        Location loc;
        if (preferred != null && canPlace(world, obj, preferred)) {
            loc = preferred;
        } else {
            List<Location> free = findFreeLocations(world, obj);
            if (free.isEmpty()) {
                System.out.println("No free tile for " + obj.getClass().getSimpleName());
                return;
            }
            loc = free.get(rand.nextInt(free.size()));
        }
        world.setTile(loc, obj);
    }
}
