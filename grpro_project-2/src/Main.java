import itumulator.executable.Program;
import itumulator.world.IO.WorldInfo;
import itumulator.world.IO.InputParser;
import itumulator.world.IO.WorldSetup;
import itumulator.world.World;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

public class Main {

    static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Vælg Uge ===");

        for(int i = 1; i < 4; i++) {
            System.out.println("[" + i + "] week-" + i);
        }

        String ugeTal = String.valueOf(sc.nextInt());
        String week = "week-" + ugeTal;
        System.out.println("Du har valgt uge " + ugeTal);

        System.out.println();

        Path folderPath = Paths.get("resources/data/week-" + ugeTal);
            Stream<Path> stream = Files.list(folderPath);
            List<Path> fileList = stream.filter(Files::isRegularFile).toList();

            System.out.println("=== Vælg input fil ===");
            for(int i = 0; i < fileList.size(); i++) {
                System.out.println((i) + ". " + fileList.get(i).getFileName());
            }
            int fileSelection = sc.nextInt();
            String txtFile = String.valueOf(fileList.get(fileSelection).getFileName());

        System.out.println("Godt Valg! Simulationen starter snart...");

        try {
            WorldInfo info = InputParser.fileHandler("resources/data/"+week+"/"+txtFile);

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