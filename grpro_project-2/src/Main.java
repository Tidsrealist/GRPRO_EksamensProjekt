import java.awt.Color;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.simulator.Grass;
import itumulator.world.Location;
import itumulator.world.World;

public class Main {
    static int delay = 1000; // forsinkelsen mellem hver skridt af simulationen (i ms)
    static int display_size = 800; // skærm opløsningen (i px)

    public static void main(String[] args) {
        t1_1a();
    }
    public static void t1_1a(){
        List<String> inputs = new ArrayList<>();
        File myObj = new File("C:\\Users\\mathi\\OneDrive - ITU\\UNI\\Grundlæggende programmering (Autumn 2026)\\EksamensProjekt\\GRPRO_EksamensProjekt\\grpro_project-2\\resources\\data\\week-1\\t1-1a.txt"); // Specify the filename
        try (Scanner myReader = new Scanner(myObj)){
            while(myReader.hasNext()){
                inputs.add(myReader.nextLine());
            }
        } catch (FileNotFoundException e){
            System.out.println("An error occurred.");
        }
        int size = Integer.parseInt(inputs.get(0));
        String type = inputs.get(1);
        System.out.println(inputs);
        int ammount = Integer.parseInt(type.substring(6));
        Program p = new Program(size, display_size, delay); // opret et nyt program
        World world = p.getWorld();// "hiv" verdenen ud, som er der hvor vi skal tilføje ting!

        p.setDisplayInformation(Grass.class, new DisplayInformation(Color.green));
        spawnGrassRandomly(size,ammount,world);
        p.show(); //viser selve simulationen
        p.simulate();
    }

    public static void spawnGrassRandomly(int size, int amount, World world){
        Random r = new Random();
        for (int i=0; i<amount; i++){
            int x = r.nextInt(size);
            int y = r.nextInt(size);
            Location l = new Location(x,y); //Sætter location til tilfældig x og y værdi

            if(world.containsNonBlocking(l)){ //Hvis den location allerede har en non blocking tile, findes ny tifældige x og y værdier.
                x = r.nextInt(size);
                y = r.nextInt(size);

                l = new Location(x,y);
            }
            world.setTile(l, new Grass()); //Sætter den nye
        }
    }
}