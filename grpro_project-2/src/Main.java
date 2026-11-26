import itumulator.executable.Program;
import itumulator.world.IO.WorldInfo;
import itumulator.world.IO.InputParser;
import itumulator.world.IO.WorldSetup;
import itumulator.world.World;

import java.io.File;
import java.io.FileNotFoundException;

public class Main {

    static void main(String[] args) {
        try {
            WorldInfo info = InputParser.fileHandler("resources/data/week-2/t2-5a.txt");

            WorldSetup setup = new WorldSetup();
            Program program = setup.programInit(info.getSize(), 800, 500);
            World world = program.getWorld();

            setup.worldBuilder(world, info);   // creates and places everything

            program.show();
            program.run();
        }catch (FileNotFoundException e){
            System.out.println(e.getMessage()+": File not found");
        }

    }
}