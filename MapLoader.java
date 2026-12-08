package org.uob.a2.loader;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import org.uob.a2.gameobjects.ConsumeMachine;
import org.uob.a2.gameobjects.ConvertMachine;
import org.uob.a2.gameobjects.Exit;
import org.uob.a2.gameobjects.GameMap;
import org.uob.a2.gameobjects.Item;
import org.uob.a2.gameobjects.Key;
import org.uob.a2.gameobjects.Machine;
import org.uob.a2.gameobjects.Npc;
import org.uob.a2.gameobjects.ProduceMachine;
import org.uob.a2.gameobjects.Room;
import org.uob.a2.simulation.Resource;

public class MapLoader {
    private String layoutFile;
    private String contentFile;

    public MapLoader(String layoutFile, String contentFile) {
        this.layoutFile = layoutFile;
        this.contentFile = contentFile;
    }

    public GameMap load() throws IOException, MapFileException {
        ArrayList<String> layoutLines = readLines(layoutFile);
        ArrayList<String> contentLines = readLines(contentFile);
        // Number of unnamed item slots available in each room
        Map<String, Integer> unnamedItemSlots = new HashMap<>();

        // Number of unnamed item slots already used in each room
        Map<String, Integer> usedUnnamedItemSlots = new HashMap<>();

        Set<String> roomIds = new HashSet<>();
        Map<String, String[]> roomDetails = new HashMap<>();
        Map<String, String> itemSlotRooms = new HashMap<>();
        Map<String, Integer> npcSlots = new HashMap<>();
        Map<String, String> lockedTargetSlots = new HashMap<>();
        Map<String, String> lockedSlotTargets = new HashMap<>();
        ArrayList<String[]> exitData = new ArrayList<>();
        String startId = null;

        // Collect room descriptions and content records before constructing the map.
        for (int i = 0; i < contentLines.size(); i++) {
            String line = contentLines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) continue;

            String[] fields = line.split(";", -1);
            if (fields[0].trim().equals("ROOM")) {
                if (fields.length != 4) {
                    throw new MapFileException(
                            "Invalid ROOM entry on content line " + (i + 1));
                }

                String id = fields[1].trim();
                String name = fields[2].trim();
                String description = fields[3].trim();

                if (id.isEmpty() || name.isEmpty()) {
                    throw new MapFileException(
                            "Invalid ROOM entry on content line " + (i + 1));
                }
                if (roomDetails.put(id, new String[] { name, description }) != null) {
                    throw new MapFileException("Duplicate ROOM entry for " + id);
                }
            }
        }

        for (int i = 0; i < layoutLines.size(); i++) {
            String line = layoutLines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) continue;

            String[] fields = line.split("\\s+");
            switch (fields[0]) {
                case "ROOM":
                    if (fields.length != 2 || !roomIds.add(fields[1])) {
                        throw new MapFileException(
                                "Invalid or duplicate ROOM on layout line " + (i + 1));
                    }
                    break;

                case "START":
                    if (fields.length != 2 || startId != null) {
                        throw new MapFileException(
                                "Invalid or duplicate START on layout line " + (i + 1));
                    }
                    startId = fields[1];
                    break;

                case "EXIT":
                    if (fields.length != 4) {
                        throw new MapFileException(
                                "Invalid EXIT on layout line " + (i + 1));
                    }
                    if (!fields[2].matches("(?i)North|South|East|West")) {
                        throw new MapFileException(
                                "Exit name must be a lowercase direction on layout line "
                                        + (i + 1));
                    }
                    exitData.add(new String[] { fields[1], fields[2], fields[3] });
                    break;

                case "ITEM_SLOT":
                    if (fields.length == 2) {
                // Unnamed slot: ITEM_SLOT R1
                String roomId = fields[1];
                unnamedItemSlots.put(roomId,unnamedItemSlots.getOrDefault(roomId, 0) + 1);

                } else if (fields.length == 3) {
                // Named slot: ITEM_SLOT R3 ITEM_SLOT_0
                String roomId = fields[1];
                String slotId = fields[2];
                if (itemSlotRooms.put(slotId, roomId) != null) {
                    throw new MapFileException("Duplicate item slot: " + slotId);
            }
            } else {
                throw new MapFileException("Invalid ITEM_SLOT format");
        }
            break;

                case "NPC_SLOT":
                    if (fields.length != 2) {
                        throw new MapFileException(
                                "Invalid NPC_SLOT on layout line " + (i + 1));
                    }
                    npcSlots.put(fields[1], npcSlots.getOrDefault(fields[1], 0) + 1);
                    break;

                case "LOCKED": {
                    if (fields.length != 3) {
                        throw new MapFileException(
                                "Invalid LOCKED on layout line " + (i + 1));
                    }
                    String target = fields[1];
                    String slot = fields[2];

                    if (lockedTargetSlots.containsKey(target)
                            || lockedSlotTargets.containsKey(slot)) {
                        throw new MapFileException(
                                "A locked room and key slot may only be declared once");
                    }
                    lockedTargetSlots.put(target, slot);
                    lockedSlotTargets.put(slot, target);
                    break;
                }

                default:
                    throw new MapFileException(
                            "Unknown layout keyword '" + fields[0] + "' on line " + (i + 1));
            }
        }
        if (startId == null) throw new MapFileException("Missing START line");
        if (roomIds.isEmpty()) throw new MapFileException("Layout has no rooms");
        if (!roomIds.contains(startId)) {
            throw new MapFileException("START references unknown room '" + startId + "'");
        }

        for (String id : roomIds) {
            if (!roomDetails.containsKey(id)) {
                throw new MapFileException("Missing content for room '" + id + "'");
            }
        }
        for (String id : roomDetails.keySet()) {
            if (!roomIds.contains(id)) {
                throw new MapFileException("ROOM content references unknown room '" + id + "'");
            }
        }
        Map<String, Room> rooms = new HashMap<>();
        for (String id : roomIds) {
            String[] detail = roomDetails.get(id);
            rooms.put(id, new Room(detail[0], detail[1]));
        }

        for (Map.Entry<String, String> slot : itemSlotRooms.entrySet()) {
            if (!rooms.containsKey(slot.getValue())) {
                throw new MapFileException(
                        "ITEM_SLOT references unknown room '" + slot.getValue() + "'");
            }
        }
        for (String id : npcSlots.keySet()) {
            if (!rooms.containsKey(id)) {
                throw new MapFileException("NPC_SLOT references unknown room '" + id + "'");
            }
        }
        for (Map.Entry<String, String> locked : lockedTargetSlots.entrySet()) {
            if (!rooms.containsKey(locked.getKey())) {
                throw new MapFileException(
                        "LOCKED references unknown target room '" + locked.getKey() + "'");
            }
            if (!itemSlotRooms.containsKey(locked.getValue())) {
                throw new MapFileException(
                        "LOCKED references unknown item slot '" + locked.getValue() + "'");
            }
        }

        ArrayList<Exit> exits = new ArrayList<>();
        Set<String> uniqueExits = new HashSet<>();

        for (String[] data : exitData) {
            Room source = rooms.get(data[0]);
            Room destination = rooms.get(data[2]);

            if (source == null || destination == null) {
                throw new MapFileException("EXIT references an unknown room");
            }
            if (!uniqueExits.add(data[0] + ";" + data[1])) {
                throw new MapFileException(
                        "Duplicate exit '" + data[1] + "' from room '" + data[0] + "'");
            }

            Exit exit = new Exit(data[1].toLowerCase(), destination);
            exit.setSource(source);
            source.addExit(exit);
            exits.add(exit);
        }

        GameMap map = new GameMap(rooms.get(startId));
        Set<String> occupiedItemSlots = new HashSet<>();
        Map<String, Key> keysByTarget = new HashMap<>();
        Map<String, Integer> usedNpcSlots = new HashMap<>();

        for (int i = 0; i < contentLines.size(); i++) {
            String line = contentLines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) continue;

            String[] fields = line.split(";", -1);
            for (int j = 0; j < fields.length; j++) {
                fields[j] = fields[j].trim();
            }

            switch (fields[0]) {
                case "ROOM":
                    if (fields.length != 4) {
                        throw new MapFileException(
                                "Invalid ROOM entry on content line " + (i + 1));
                    }
                    break;

                case "ITEM": {
                    if (fields.length != 5) {
                        throw new MapFileException(
                                "Invalid ITEM entry on content line " + (i + 1));
                    }

                    String slot = fields[1];
            String roomId = itemSlotRooms.get(slot);
            boolean unnamedSlot = roomId == null && rooms.containsKey(slot);
            if (unnamedSlot) {
                int used = usedUnnamedItemSlots.getOrDefault(slot, 0);
                int available = unnamedItemSlots.getOrDefault(slot, 0);
                if (used >= available) {
                    throw new MapFileException("No available unnamed item slot in room '" + slot + "'");
                }
                usedUnnamedItemSlots.put(slot, used + 1);
                roomId = slot;
            } else if (roomId == null) {
                throw new MapFileException("ITEM must use a declared item slot: '" + slot + "'");
            }
            if (!unnamedSlot && !occupiedItemSlots.add(slot)) {
                throw new MapFileException("Item slot filled more than once: '" + slot + "'");
            }
            if (!fields[2].matches("[a-z]+")) {
                        throw new MapFileException(
                                "Item name must be one lowercase word");
                    }

                    Room room = rooms.get(roomId);
                    String target = lockedSlotTargets.get(slot);

                    if (target == null) {
                        room.addItem(new Item(fields[2], fields[3], room, fields[4]));
                    } else {
                Key key = new Key(
                                fields[2], fields[3], room, fields[4], rooms.get(target));
                        room.addItem(key);
                        keysByTarget.put(target, key);
                    }
                    break;
                }

                case "NPC": {
                    if (fields.length != 4) {
                        throw new MapFileException(
                                "Invalid NPC entry on content line " + (i + 1));
                    }
                    if (!rooms.containsKey(fields[1])) {
                        throw new MapFileException(
                                "NPC references unknown room '" + fields[1] + "'");
                    }
                    if (!fields[2].matches("[a-z]+")) {
                        throw new MapFileException(
                                "NPC name must be one lowercase word");
                    }

                    int used = usedNpcSlots.getOrDefault(fields[1], 0);
                    int available = npcSlots.getOrDefault(fields[1], 0);
                    if (used >= available) {
                        throw new MapFileException(
                                "NPC has no available slot in room '" + fields[1] + "'");
                    }

                    usedNpcSlots.put(fields[1], used + 1);
                    rooms.get(fields[1]).addNpc(new Npc(fields[2], fields[3]));
                    break;
                }

                case "MACHINE": {
                    if (fields.length < 3) {
                        throw new MapFileException(
                                "Invalid MACHINE entry on content line " + (i + 1));
                    }

                    Room room = rooms.get(fields[1]);
                    if (room == null) {
                        throw new MapFileException(
                                "MACHINE references unknown room '" + fields[1] + "'");
                    }
                    if (fields.length < 6 || !fields[3].matches("[a-z]+")) {
                        throw new MapFileException(
                                "Machine name must be one lowercase word");
                    }

                    boolean on;
                    if (fields[5].equals("ON")) {
                        on = true;
                    } else if (fields[5].equals("OFF")) {
                        on = false;
                    } else {
                        throw new MapFileException("Machine state must be ON or OFF");
                    }

                    Machine machine;
                    if (fields[2].equals("PRODUCER") && fields.length == 8) {
                        int amount;
                        try {
                            amount = Integer.parseInt(fields[7]);
                        } catch (NumberFormatException ex) {
                            throw new MapFileException(
                                    "Invalid machine amount on content line " + (i + 1));
                        }
                        if (amount <= 0) {
                            throw new MapFileException("Machine amount must be positive");
                        }
                        ensureResource(map, fields[6]);
                    machine = new ProduceMachine(
                                fields[3], fields[4], on, fields[6], amount,
                                map.getResourceManage());
                    } else if (fields[2].equals("CONSUMER") && fields.length == 8) {
                        int amount;
                        try {
                            amount = Integer.parseInt(fields[7]);
                        } catch (NumberFormatException ex) {
                            throw new MapFileException(
                                    "Invalid machine amount on content line " + (i + 1));
                        }
                        if (amount <= 0) {
                            throw new MapFileException("Machine amount must be positive");
                        }
                        ensureResource(map, fields[6]);
                    machine = new ConsumeMachine(
                                fields[3], fields[4], on, fields[6], amount,
                                map.getResourceManage());
                    } else if (fields[2].equals("CONVERTER") && fields.length == 10) {
                        int amountUsed;
                        int amountMade;
                        try {
                            amountUsed = Integer.parseInt(fields[7]);
                            amountMade = Integer.parseInt(fields[9]);
                        } catch (NumberFormatException ex) {
                            throw new MapFileException(
                                    "Invalid converter amount on content line " + (i + 1));
                        }
                        if (amountUsed <= 0 || amountMade <= 0) {
                            throw new MapFileException(
                                    "Converter amounts must be positive");
                        }
                        ensureResource(map, fields[6]);
                    ensureResource(map, fields[8]);
                    machine = new ConvertMachine(
                                fields[3], fields[4], on, fields[6], amountUsed,
                                fields[8], amountMade, map.getResourceManage());
                    } else {
                        throw new MapFileException(
                                "Unknown or invalid machine type on content line " + (i + 1));
                    }

                    room.addMachine(machine);
                    map.addMachine(machine);
                    break;
                }

                case "RESOURCE": {
                    if (fields.length != 3) {
                        throw new MapFileException(
                                "Invalid RESOURCE entry on content line " + (i + 1));
                    }

                    int startingAmount;
                    try {
                        startingAmount = Integer.parseInt(fields[2]);
                    } catch (NumberFormatException ex) {
                        throw new MapFileException(
                                "Invalid resource amount on content line " + (i + 1));
                    }
                    if (startingAmount < 0) {
                        throw new MapFileException("Resource amount cannot be negative");
                    }
                    ensureResource(map, fields[1]);
                map.getResourceManage().addAmount(fields[1], startingAmount);
                    break;
                }

                default:
                    throw new MapFileException(
                            "Unknown content keyword '" + fields[0] + "' on line " + (i + 1));
            }
        }

        for (Map.Entry<String, String> lock : lockedTargetSlots.entrySet()) {
            Key key = keysByTarget.get(lock.getKey());
            if (key == null) {
                throw new MapFileException(
                        "Locked room has no key in slot '" + lock.getValue() + "'");
            }

            for (Exit exit : exits) {
                if (exit.getDestination() == rooms.get(lock.getKey())) {
                    exit.setLocked(true);
                    exit.setKey(key);
                }
            }
        }

        return map;
    }

    private ArrayList<String> readLines(String filename) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        File file = new File(filename);
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                lines.add(scanner.nextLine());
            }
        }
        return lines;
    }

    private void ensureResource(GameMap map, String name) {
        if (map.getResourceManage().getResource(name) == null) {
            map.getResourceManage().addResource(new Resource(name, 0));
        }
    }

}