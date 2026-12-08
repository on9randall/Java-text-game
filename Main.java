package org.uob.a2;

import java.io.IOException;
import java.util.Scanner;

import org.uob.a2.gameobjects.GameMap;
import org.uob.a2.gameobjects.LoseCondition;
import org.uob.a2.gameobjects.WinCondition;
import org.uob.a2.loader.MapFileException;
import org.uob.a2.loader.MapLoader;
import org.uob.a2.parser.Parser;

public class Main {
    private static final String DEFAULT_LAYOUT_FILE = "map/layout.txt";
    private static final String DEFAULT_CONTENT_FILE = "map/content.txt";

    public static void main(String[] args) {
        String layoutFile = args.length > 0 ? args[0] : DEFAULT_LAYOUT_FILE;
        String contentFile = args.length > 1 ? args[1] : DEFAULT_CONTENT_FILE;

        try {
            MapLoader loader = new MapLoader(layoutFile, contentFile);
            GameMap map = loader.load();

            // End conditions belong to the game setup, not to the map file.
            map.addEndCondition(new WinCondition());
            map.addEndCondition(new LoseCondition());

            Parser parser = new Parser();
            
            System.out.println(parser.parse(map, "look"));

            try (Scanner scanner = new Scanner(System.in)) {
                while (map.isRunning() && scanner.hasNextLine()) {
                    System.out.print("> ");
                    String command = scanner.nextLine();
                    if (command.trim().isEmpty()) continue;
                    System.out.println(parser.parse(map, command));
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read the game map files (" + layoutFile + " and "
                    + contentFile + "): " + e.getMessage());
        } catch (MapFileException e) {
            System.err.println("The game map files contain invalid data: " + e.getMessage());
        }
    }
}
