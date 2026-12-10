package itumulator.world.IO;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * The InputSelector lets the user pick between individual input files through the terminal.
 */
public class InputSelector {
    private static final Path DATA_DIR = Paths.get("GRPRO_EksamensProjekt-main/grpro_project-2/resources/data");

    private final Scanner sc;

    public InputSelector(Scanner sc) {
        this.sc = sc;
    }

    /** Lets the user pick a week folder, then an input file inside it. */
    public Path selectInputFile() throws IOException {
        Path weekFolder = choose("=== Vælg Uge ===", list(DATA_DIR, Files::isDirectory));
        System.out.println("Du har valgt " + weekFolder.getFileName());
        System.out.println();

        Path file = choose("=== Vælg input fil ===", list(weekFolder, Files::isRegularFile));
        System.out.println("Godt Valg! Simulationen starter snart...");
        return file;
    }

    // Lists entries in a folder (sorted, and the stream is closed properly)
    private List<Path> list(Path folder, Predicate<Path> filter) throws IOException {
        try (Stream<Path> stream = Files.list(folder)) {
            return stream.filter(filter).sorted().toList();
        }
    }

    // Prints a numbered menu and keeps asking until the input is valid
    private Path choose(String title, List<Path> options) {
        if (options.isEmpty()) {
            throw new IllegalStateException("Nothing to choose from: " + title);
        }

        System.out.println(title);
        for (int i = 0; i < options.size(); i++) {
            System.out.println("[" + (i + 1) + "] " + options.get(i).getFileName());
        }

        while (true) {
            if (sc.hasNextInt()) {
                int choice = sc.nextInt();
                if (choice >= 1 && choice <= options.size()) {
                    return options.get(choice - 1);
                }
            } else {
                sc.next(); // discard non-numeric input
            }
            System.out.println("Ugyldigt valg, prøv igen (1-" + options.size() + ")");
        }
    }
}