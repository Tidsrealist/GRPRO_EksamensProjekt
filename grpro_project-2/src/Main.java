import itumulator.executable.Program;
import itumulator.world.IO.InputParser;
import itumulator.world.IO.InputSelector;
import itumulator.world.IO.WorldInfo;
import itumulator.world.IO.WorldSetup;
import itumulator.world.World;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;


/**
 * !! Please run this file to get the program started !!
 */
public class Main {

    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);
        Path inputFile = new InputSelector(sc).selectInputFile();

        try {
            WorldInfo info = InputParser.fileHandler(inputFile.toString());

            WorldSetup setup = new WorldSetup();
            Program program = setup.programInit(info.getSize(), 800, 200);
            World world = program.getWorld();

            setup.worldBuilder(world, info); // creates and places everything

            program.show();
            program.run();
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage() + ": File not found");
        }
    }
}