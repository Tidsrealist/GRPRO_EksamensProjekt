package itumulator.world.IO;

import itumulator.simulator.*;
import itumulator.world.Location;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Random;
import java.util.*;

public class InputParser {
    private static final Random rand = new Random();
    protected static int size;

    public static void fileHandler(String filePath) {
        List<String[]> inputs = new ArrayList<>();
        try (Scanner reader = new Scanner(new File(filePath))) {
            size = reader.nextInt(); //the first int of the file is the size of the world.
            reader.nextLine(); //think of as a garbage remover. Because nextInt and nextLine are different things, it ensures we dont add an empty string to our inputs array
            while (reader.hasNextLine()) {
                String line = reader.nextLine().trim();
                if (line.isEmpty()) continue;
                inputs.add(line.split("\\s+"));
            }
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage() + ": "+filePath);
            return;
        }

        List<SpawnRequest> spawns = new ArrayList<>();
        for (String[] tokens : inputs) { //we split the inputs into tokens
            String type = tokens[0].toLowerCase(); //the first token/index of the input line is the object type
            int count = parseAmount(tokens[1]); // the second is the amount of objects we need to add. //run it through the parseAmount method.

            Location coords = null;
            if (tokens.length > 2) { //if a line contains more than 2 elemetns (objecType and amount), then that means there is a bear that has coordinates.
                coords = parseCoords(String.join("", Arrays.copyOfRange(tokens, 2, tokens.length)));
            }

            switch (type) {
                case "bear" -> {
                    spawns.add(new SpawnRequest(type,count,coords));
                }
                case "wolf" -> {
                    Pack pack = new Pack();            // all wolves on one line share a pack
                    for (int j = 0; j < count; j++) new Wolf(pack);
                }
                case "rabbit" -> { for (int j = 0; j < count; j++) new Rabbit(); }
                case "grass"  -> { for (int j = 0; j < count; j++) new Grass(); }
                default -> System.out.println("Unknown type: " + type);
            }
        }
    }

    //Handles if amount has a range
    private static int parseAmount(String s) {
        if (s.contains("-")) { //if the string contains a "-" it means that its a range, which needs to be selected randomly
            String[] range = s.split("-");
            int min = Integer.parseInt(range[0]);
            int max = Integer.parseInt(range[1]);
            return min + rand.nextInt(max - min + 1);
        } //if it does not contain it, then the amount just get returned normaly.
        return Integer.parseInt(s);
    }

    //Handles coordinates of the bears territory
    private static Location parseCoords(String s) {
        String[] parts = s.replaceAll("[()\\s]", "").split(",");
        int x = Integer.parseInt(parts[0]);
        int y = Integer.parseInt(parts[1]);
        return new Location(x,y);
    }
}
