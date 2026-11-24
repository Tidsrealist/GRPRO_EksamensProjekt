import java.awt.Color;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.simulator.*;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

public class Main {
    protected static int delay = 350; // forsinkelsen mellem hver skridt af simulationen (i ms)
    protected static int display_size = 800; // skærm opløsningen (i px)
    static Random r = new Random();

    static Map<Class<?>, Integer> objectAmountMap = new HashMap<>();

    protected static int size;


    static void main(String[] args) {
        String week = "week-2"; //Indtast uge navn
        String fileName = "t2-5a"; //Indtast fil navn

        String filePath = "resources\\data\\"+week+"\\"+fileName+".txt";

        fileHandler(filePath); //kører fil
    }

    public static void fileHandler(String filePath) {
        List<String[]> inputs = new ArrayList<>();
        File myFile = new File(filePath);
        try (Scanner myReader = new Scanner(myFile)){
            size = myReader.nextInt();
            myReader.nextLine();  // consume the leftover newline

            while (myReader.hasNextLine()) {
                String[] test2 = myReader.nextLine().split("\\s+");
                System.out.println(Arrays.toString(test2));
                inputs.add(test2);
            }
        } catch (FileNotFoundException e){
            System.out.println("An error occurred.");
        }
        for(String[] i : inputs){
            if(i[0].equals("bear") && i.length == 3){
                System.out.println(i[2]);
                String[] territoriumCords = i[2].split("\\s+|,");
                for(int j = 0; j<=Integer.parseInt(i[1]); j++){
                    new Bear(Integer.parseInt(territoriumCords[0]),Integer.parseInt(territoriumCords[1]));
                }
            } else if (i[0].equals("bear")) {
                System.out.println("(0,0)");
                for(int j = 0; j<=Integer.parseInt(i[1]); j++){
                    new Bear();
                }
            }
        }
    }
    /*
    public static void fileHandler(String filePath){
        File myFile = new File(filePath);
        try (Scanner myReader = new Scanner(myFile)){
            size = myReader.nextInt(); //The first int in the file is always the size of the world.
            while(myReader.hasNext()){
                String object = myReader.next();

                String capitalizedObjectString = object.substring(0,1).toUpperCase() + object.substring(1);

                String className = "itumulator.simulator." + capitalizedObjectString;
                Class<?> clazz = Class.forName(className);

                String regex = "\\s+|-";
                
                String amountString = myReader.next();
                if(amountString.contains("-")){
                    String[] rangeArray = amountString.split(regex);
                    int range = r.nextInt(Integer.parseInt(rangeArray[0]),Integer.parseInt(rangeArray[1]));
                    objectAmountMap.put(clazz,range);
                } else {
                    objectAmountMap.put(clazz,Integer.parseInt(amountString));
                }
            }
        } catch (FileNotFoundException e){
            System.out.println("An error occurred.");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        worldSetup(size);
    }*/

    public static void worldSetup(int size){
        Program p = new Program(size, display_size, delay); // opret et nyt program
        World world = p.getWorld();// "hiv" verdenen ud, som er der hvor vi skal tilføje ting!
        p.setDisplayInformation(Grass.class, new DisplayInformation(Color.red, "grass"));
        p.setDisplayInformation(Rabbit.class, new DisplayInformation(Color.red, "rabbit-small"));
        p.setDisplayInformation(Burrow.class, new DisplayInformation(Color.red, "hole-small"));
        p.setDisplayInformation(Blood.class, new DisplayInformation(Color.red));
        p.setDisplayInformation(WolfBurrow.class, new DisplayInformation(Color.red, "hole"));

        for(Class<?> clazz : objectAmountMap.keySet()){
            spawnEntities(size,objectAmountMap.get(clazz),world,clazz);
        }
        p.show(); //viser selve simulationen
    }

    public static void spawnEntities(int size, int amount, World world, Class<?> clazz) {
        Random random = new Random();
        for (int i = 0; i < amount; i++) {
            int x = random.nextInt(size);
            int y = random.nextInt(size);
            Location l = new Location(x, y);

            if (NonBlocking.class.isAssignableFrom(clazz)) {
                while (world.containsNonBlocking(l)) {
                    if (world.containsNonBlocking(l)) { //Hvis den location allerede har en non blocking tile, findes ny tifældige x og y værdier.
                        x = r.nextInt(size);
                        y = r.nextInt(size);

                        l = new Location(x, y);
                    }
                }
            } else {
                while (!world.isTileEmpty(l)) {
                    if (!world.isTileEmpty(l)) {
                        x = random.nextInt(size);
                        y = random.nextInt(size);

                        l = new Location(x, y);
                    }
                }
            }

            try {
                Object obj = clazz.getDeclaredConstructor().newInstance();
                world.setTile(l, obj);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}