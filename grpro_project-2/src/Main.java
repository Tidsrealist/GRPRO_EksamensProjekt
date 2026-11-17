import java.awt.Color;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.simulator.Burrow;
import itumulator.simulator.Grass;
import itumulator.simulator.Rabbit;
import itumulator.world.Location;
import itumulator.world.World;

public class Main {
    static int delay = 1000; // forsinkelsen mellem hver skridt af simulationen (i ms)
    static int display_size = 800; // skærm opløsningen (i px)
    static Random r = new Random();



    static void main(String[] args) {
        //t1_1a();
        t1_1c();
        //t1_2cde();
    }
    public static void t1_1a(){

        List<String> inputs = new ArrayList<>();
        File myObj = new File("resources\\data\\week-1\\t1-1a.txt"); // Specify the filename
        try (Scanner myReader = new Scanner(myObj)){
            while(myReader.hasNext()){
                inputs.add(myReader.next());
            }
        } catch (FileNotFoundException e){
            System.out.println("An error occurred.");
        }
        int size = Integer.parseInt(inputs.getFirst());

        Program p = new Program(size, display_size, delay); // opret et nyt program
        World world = p.getWorld();// "hiv" verdenen ud, som er der hvor vi skal tilføje ting!
        p.setDisplayInformation(Grass.class, new DisplayInformation(Color.green));
        p.setDisplayInformation(Rabbit.class, new DisplayInformation(Color.red, "rabbit-small"));

        //String type = inputs.get(1);

        int amount = Integer.parseInt(inputs.get(2));
        if(Objects.equals(inputs.get(1), "grass")){
            spawnGrassRandomly(size,amount,world);
        }

        p.show(); //viser selve simulationen
        p.simulate();
    }
    public static void t1_1c() {
        List<String> inputs = new ArrayList<>();
        File myObj = new File("resources\\data\\week-1\\t1-1c.txt"); // Specify the filename
        try (Scanner myReader = new Scanner(myObj)) {
            while (myReader.hasNext()) {
                inputs.add(myReader.next());
            }
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred.");
        }
        int size = Integer.parseInt(inputs.get(0));

        Program p = new Program(size, display_size, delay); // opret et nyt program
        World world = p.getWorld();// "hiv" verdenen ud, som er der hvor vi skal tilføje ting!
        p.setDisplayInformation(Grass.class, new DisplayInformation(Color.red, "grass"));
        p.setDisplayInformation(Rabbit.class, new DisplayInformation(Color.red, "rabbit-small"));
        p.setDisplayInformation(Burrow.class, new DisplayInformation(Color.red, "hole-small"));

        String boundFull = inputs.get(2);
        String[] bound = boundFull.split("\\s+|-");

        int grassAmount = r.nextInt(Integer.parseInt(bound[0]), Integer.parseInt(bound[1]));
        int rabbitAmount = Integer.parseInt(inputs.get(4));
        if (Objects.equals(inputs.get(1), "grass")) {
            spawnGrassRandomly(size, grassAmount, world);
        }

        if (Objects.equals(inputs.get(3), "rabbit")) {
            spawnRabbitsRandomly(size, rabbitAmount, world);
        }

        p.show(); //viser selve simulationen
        p.simulate();
    }

    public static void t1_2cde(){
        File myObj = new File("resources\\data\\week-1\\t1-2cde.txt"); // Specify the filename
        try (Scanner myReader = new Scanner(myObj)) {
            while (myReader.hasNext()) {
                if(myReader.hasNextInt()){
                    System.out.println(myReader.nextInt());
                }else{
                    String inputString = myReader.next();
                    String regex = "\\s+|-";
                    String[] stringArray = inputString.split(regex);
                    System.out.println(Arrays.toString(stringArray));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred.");
        }
    }

    public static void spawnGrassRandomly(int size, int amount, World world){
        for (int i=0; i<amount; i++){
            int x = r.nextInt(size);
            int y = r.nextInt(size);
            Location l = new Location(x,y); //Sætter location til tilfældig x og y værdi

            while(world.containsNonBlocking(l)) {
                if(world.containsNonBlocking(l)){ //Hvis den location allerede har en non blocking tile, findes ny tifældige x og y værdier.
                    x = r.nextInt(size);
                    y = r.nextInt(size);

                    l = new Location(x,y);
                }
            }

            world.setTile(l, new Grass()); //Sætter den nye
        }
    }

    public static void spawnRabbitsRandomly(int size, int amount, World world){
        Random rabran = new Random();
        for(int i = 0; i < amount; i++) {
            int xx = rabran.nextInt(size);
            int yy = rabran.nextInt(size);
            Location lo = new Location(xx, yy);
            while(!world.isTileEmpty(lo)) {
                if(!world.isTileEmpty(lo)){
                    xx = rabran.nextInt(size);
                    yy = rabran.nextInt(size);

                    lo = new Location(xx,yy);
                }
            }
            world.setTile(lo, new Rabbit());
        }
    }
}