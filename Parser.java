package org.uob.a2.parser;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.uob.a2.gameobjects.Exit;
import org.uob.a2.gameobjects.GameMap;
import org.uob.a2.gameobjects.Item;
import org.uob.a2.gameobjects.Key;
import org.uob.a2.gameobjects.Machine;
import org.uob.a2.gameobjects.Npc;
import org.uob.a2.gameobjects.Room;
import org.uob.a2.simulation.Resource;


public class Parser {
    private GameMap activeMap;
    private final List<Item> inventory = new ArrayList<>();
    private final Set<Key> rewardedKeys = new HashSet<>();
    private int score = 100;
    private int tickCount = 0;


    public String parse(GameMap map, String input) {
        if (map == null) return "There is no game map to play.";
        resetForNewMap(map);
        if (input == null || input.trim().isEmpty()) return "Enter a command. Type help for instructions.";

        String text = input.trim();
        int separator = text.indexOf(' ');
        String command = (separator < 0 ? text : text.substring(0, separator)).toLowerCase(Locale.ROOT);
        String argument = separator < 0 ? "" : text.substring(separator + 1).trim();

        switch (command) {
            case "move": return move(map, argument);
            case "look": return look(map, argument);
            case "take":
            case "get": return take(map, argument);
            case "inventory": return inventory();
            case "use":
            case "activate": return use(map, argument);
            case "talk": return talk(map, argument);
            case "score": return "Score: " + score;
            case "help": return help();
            case "toggle": return toggle(map, argument);
            case "wait": return tick(map, "You wait.");
            case "status": return status(map);
            case "run": return tick(map, "The simulation advances.");
            case "quit":
            case "exit":
                map.stop();
                return "Game ended.";
            default: return "Unknown command: " + command + ". Type help for instructions.";
        }
    }

    private void resetForNewMap(GameMap map) {
        if (activeMap == map) return;
        activeMap = map;
        inventory.clear();
        rewardedKeys.clear();
        score = 100;
        tickCount = 0;
    }

    private String move(GameMap map, String direction) {
        if (direction.isEmpty()) return "Specify a direction to move.";
        Room room = map.getCurrentRoom();
        for (Exit exit : room.getexits()) {
            if (!exit.getName().equalsIgnoreCase(direction)) continue;
            if (exit.isLocked()) return "The exit is locked.";
            map.setCurrentRoom(exit.getDestination());
            score--;
            return tick(map, "You move " + direction.toLowerCase(Locale.ROOT) + ".");
        }
        return "There is no exit in that direction.";
    }

    private String look(GameMap map, String target) {
        Room room = map.getCurrentRoom();
        if (target.isEmpty()) {
            String roomName = room.getName();
            int bracketIndex = roomName.lastIndexOf('(');
            String heading;
            if (bracketIndex >= 0 && roomName.endsWith(")")) {
                heading = roomName.substring(bracketIndex + 1, roomName.length() - 1) + " - " + roomName.substring(0, bracketIndex).trim();
            } else {
                heading = roomName;
        }
StringBuilder result = new StringBuilder(heading);
            result.append(System.lineSeparator()).append(room.getDescription());
            for (Item item : room.getitems()) {
                result.append(System.lineSeparator()).append("Item: ").append(item.getName());
            }
            for (Exit exit : room.getexits()) {
                result.append(System.lineSeparator()).append("Exit: ").append(exit.getName());
                if (exit.isLocked()) result.append(" (locked)");
            }
            for (Machine machine : room.getMachines()) {
                result.append(System.lineSeparator()).append(machine.getClass().getSimpleName().replace("Consume", "Consumer").replace("Convert", "Converter").replace("Produce", "Producer").replace("Machine", "")).append(" Machine: ").append(machine.getName());
            }
            for (Npc npc : room.getnpcs()) {
                result.append(System.lineSeparator()).append("Npc: ").append(npc.getName());
            }
            return result.toString();
        }

        String itemName = target.toLowerCase(Locale.ROOT).startsWith("at ")
                ? target.substring(3).trim() : target;
        for (Item item : room.getitems()) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return item.getName() + System.lineSeparator() + item.getDescription();
            }
        }
        for (Item item : inventory) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return item.getName() + System.lineSeparator() + item.getDescription();
            }
        }
        return "You do not see " + itemName + " here.";
    }

    private String take(GameMap map, String name) {
        if (name.isEmpty()) return "Specify an item to take.";
        Room room = map.getCurrentRoom();
        for (Item item : room.getitems()) {
            if (item.getName().equalsIgnoreCase(name)) {
                inventory.add(item);
                room.removeItem(item);
                return tick(map, "You took the " + item.getName() + ".");
            }
        }
        return "There is no " + name + " here.";
    }

    private String inventory() {
        if (inventory.isEmpty()) return "Your inventory is empty.";
        StringBuilder result = new StringBuilder("You are carrying:");
        for (Item item : inventory) {
            result.append(System.lineSeparator()).append(item.getName());
        }
        return result.toString();
    }

    private String use(GameMap map, String name) {
        if (name.isEmpty()) return "Specify an item to use.";
        Item item = findCarried(name);
        if (item == null) return "You are not carrying " + name + ".";

        String actionMessage = item.getusedText();
        if (item.getName().equalsIgnoreCase("lasergun")) map.setAlienDefeated(true);
        if (item instanceof Key) {
            Key key = (Key) item;
            int unlocked = unlockTarget(map, key);
            if (unlocked > 0 && rewardedKeys.add(key)) score += 10;
            if (unlocked == 0) actionMessage = "The key does not fit any locked exit here.";
        } else if (!item.getName().equalsIgnoreCase("lasergun") && item.getusedIn() != map.getCurrentRoom()) {
            return "You cannot use that item here.";
        }
        return tick(map, actionMessage);
    }

    private Item findCarried(String name) {
        for (Item item : inventory) {
            if (item.getName().equalsIgnoreCase(name)) return item;
        }
        return null;
    }

    private int unlockTarget(GameMap map, Key key) {
        Room target = key.getTargetRoom();
        if (target == null) return 0;

        boolean atMatchingEntrance = false;
        for (Exit exit : map.getCurrentRoom().getexits()) {
            if (exit.isLocked() && exit.getDestination() == target && exit.getKey() == key) {
                atMatchingEntrance = true;
                break;
            }
        }
        if (!atMatchingEntrance) return 0;

        ArrayDeque<Room> pending = new ArrayDeque<>();
        Set<Room> visited = new HashSet<>();
        pending.add(map.getCurrentRoom());
        int unlocked = 0;
        while (!pending.isEmpty()) {
            Room room = pending.removeFirst();
            if (!visited.add(room)) continue;
            for (Exit exit : room.getexits()) {
                if (exit.getDestination() == target && exit.isLocked() && exit.unlock(key)) unlocked++;
                pending.addLast(exit.getDestination());
            }
        }
        return unlocked;
    }

    private String talk(GameMap map, String name) {
        if (name.toLowerCase(Locale.ROOT).startsWith("to ")) name = name.substring(3).trim();
        if (name.isEmpty()) return "Who would you like to talk to?";
        for (Npc npc : map.getCurrentRoom().getnpcs()) {
            if (npc.getName().equalsIgnoreCase(name)) {
                return tick(map, npc.getdialogue());
            }
        }
        return "There is no " + name + " here.";
    }

    private String toggle(GameMap map, String name) {
        if (name.isEmpty()) return "Specify a machine to toggle.";
        Machine machine = map.getCurrentRoom().getMachine(name.toLowerCase(Locale.ROOT));
        if (machine == null) return "There is no " + name + " machine in this room.";
        machine.toggle();
        String state = machine.isOn() ? "ON" : "OFF";
        return tick(map, machine.getName() + " switched " + state + ".");
    }

    private String tick(GameMap map, String actionMessage) {
        String simulationMessage = map.tick();
        tickCount++;
        StringBuilder result = new StringBuilder(actionMessage == null ? "" : actionMessage.trim());
        if (simulationMessage != null && !simulationMessage.trim().isEmpty()) {
            if (result.length() > 0) result.append(System.lineSeparator());
            result.append(simulationMessage.trim());
        }
        if (!map.isRunning() && result.indexOf("The game is over.") < 0) {
            if (result.length() > 0) result.append(System.lineSeparator());
            result.append("The game is over.");
        }
        return result.toString();
    }

    private String status(GameMap map) {
        StringBuilder result = new StringBuilder("Tick: ").append(tickCount);
        for (Resource resource : map.getResourceManage().getAllResources()) {
            result.append(System.lineSeparator()).append(resource.getName())
                    .append(": ").append(resource.getAmount());
        }
        return result.toString();
    }
    private String help() {
                return "Commands:\n"
                + "move <direction>\n"
                + "look [item]\n"
                + "take/get <item>\n"
                + "inventory\n"
                + "use/activate <item>\n"
                + "talk <npc>\n"
                + "score\n"
                + "help\n"
                + "toggle <machine>\n"
                + "wait\n"
                + "status\n"
                + "quit.";
    }
}
