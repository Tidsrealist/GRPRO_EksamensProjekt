import itumulator.executable.Program;
import itumulator.world.IO.WorldInfo;
import itumulator.world.IO.InputParser;
import itumulator.world.IO.WorldSetup;
import itumulator.world.World;

import java.io.File;
import java.io.FileNotFoundException;

public class Main {

    static void main(String[] args) {
        String week = "week-3";
        String txtFile = "tf3-3ab";
        try {
            WorldInfo info = InputParser.fileHandler("resources/data/"+week+"/"+txtFile+".txt");

            WorldSetup setup = new WorldSetup();
            Program program = setup.programInit(info.getSize(), 800, 200);
            World world = program.getWorld();

            setup.worldBuilder(world, info);   // creates and places everything

            program.show();
            program.run();
        }catch (FileNotFoundException e){
            System.out.println(e.getMessage()+": File not found");
        }
    }
}