package itumulator.world.IO;

import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.simulator.*;
import itumulator.world.Location;
import itumulator.world.World;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class WorldSetup {

    public Program programInit(int size, int displaySize, int delay){ //Program initializer
        Program program = new Program(size, displaySize,delay);
        program.setDisplayInformation(Grass.class, new DisplayInformation(Color.red, "grass"));
        program.setDisplayInformation(Rabbit.class, new DisplayInformation(Color.red, "rabbit-small"));
        program.setDisplayInformation(Burrow.class, new DisplayInformation(Color.red, "hole-small"));
        program.setDisplayInformation(Bear.class, new DisplayInformation(Color.red, "bear.png"));
        program.setDisplayInformation(Wolf.class, new DisplayInformation(Color.red, "wolf"));
        program.setDisplayInformation(BerryBush.class, new DisplayInformation(Color.blue, "bush-berries.png"));
        return program;
    }

    public World worldBuilder(World world, WorldInfo worldInfo){


        return world;
    }

    private List<Location> findFreeLocation(World world, String type){
        List<Location> freeLocationsSet = new ArrayList<>();

        return freeLocationsSet;
    }

    private void place(World world){

    }

}
