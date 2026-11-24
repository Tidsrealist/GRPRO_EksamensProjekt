package itumulator.world.IO;

import itumulator.simulator.*;
import itumulator.world.Location;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Random;
import java.util.*;

public class InputParser {
    private static final Random rand = new Random();

    public static WorldInfo fileHandler(String filePath) throws FileNotFoundException {
        List<SpawnRequest> spawns = new ArrayList<>(); // local, so every call starts fresh

        try (Scanner reader = new Scanner(new File(filePath))) {
            int size = reader.nextInt(); // first int of the file is the world size
            reader.nextLine();           // consume the rest of the first line

            while (reader.hasNextLine()) {
                String line = reader.nextLine().trim();
                if (line.isEmpty()) continue; // skip blank lines

                SpawnRequest req = parseLine(line);
                if (req != null) spawns.add(req);
            }
            return new WorldInfo(size, spawns);
        }
    }

    // One line in -> one SpawnRequest out (or null if the type is unknown)
    private static SpawnRequest parseLine(String line) {
        String[] tokens = line.split("\\s+");
        String type = tokens[0].toLowerCase();
        int count = parseAmount(tokens[1]);

        Location coords = null;
        if (tokens.length > 2) {
            coords = parseCoords(String.join("", Arrays.copyOfRange(tokens, 2, tokens.length)));
        }

        switch (type) {
            case "bear", "wolf", "rabbit", "grass" -> {
                return new SpawnRequest(type, count, coords);
            }
            default -> {
                System.out.println("Unknown type: " + type);
                return null;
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
