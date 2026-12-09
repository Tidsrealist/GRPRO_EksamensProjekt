package itumulator.world.IO;

import itumulator.simulator.*;
import itumulator.simulator.Animals.Animal;
import itumulator.world.Location;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Random;
import java.util.*;

/**
 * InputParser reads the input files, and sends the spawn requests for different objects to the {@link WorldSetup}
 */
public class InputParser {
    private static final Random rand = new Random();

    /**
     * Starts by parsing the first integer, which defines the world size.
     * Goes through line-by-line, and calls a {@link SpawnRequest} for each {@link Animal} that needs spawning.
     * @param filePath to the input file.
     * @return a complete {@link WorldInfo}, with int worldSize and spawns.
     * @throws FileNotFoundException if the path doesn't lead to a valid file.
     */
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

        // Finds the first token that look like an amount or range
        int amountIdx = -1;
        for (int i = 1; i < tokens.length; i++) {
            if (tokens[i].matches("\\d+(-\\d+)?")) {
                amountIdx = i;
                break;
            }
        }
        if (amountIdx == -1) {
            System.out.println("No amount in line: " + line);
            return null;
        }

        // Anything between the type and amount is a subType (fungi, rabbit, wolf ...)
        String subType = null;
        if (amountIdx > 1) {
            subType = String.join(" ", Arrays.copyOfRange(tokens, 1, amountIdx)).toLowerCase();
        }

        int count = parseAmount(tokens[amountIdx]);

        Location coords = null;
        if (tokens.length > amountIdx + 1) {
            coords = parseCoords(String.join("", Arrays.copyOfRange(tokens, amountIdx + 1, tokens.length)));
        }

        switch (type) {
            case "bear", "wolf", "rabbit", "grass", "berry", "carcass", "cordyceps","fox" -> {
                return new SpawnRequest(type, subType, count, coords);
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
