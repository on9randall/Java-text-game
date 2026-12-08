
package org.uob.a2.gameobjects;


import java.util.ArrayList;

public class Room extends GameObject {

    private ArrayList<Exit> exits = new ArrayList<Exit>();
    private ArrayList<Item> items = new ArrayList<Item>();
    private ArrayList<Npc> npcs = new ArrayList<Npc>();
    private ArrayList<Machine> machines = new ArrayList<Machine>();

    public Room(String name, String description) {
        super(name, description);
    }

    public void addExit(Exit exit) {
        exits.add(exit);
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public void addNpc(Npc npc) {
        npcs.add(npc);
    }

    public void addMachine(Machine machine) {
        machines.add(machine);
    }
    public ArrayList<Machine> getMachines() {
        return machines;
    }

    public ArrayList<Exit> getexits() {
        return exits;
    }

    public ArrayList<Item> getitems() {
        return items;
    }

    public ArrayList<Npc> getnpcs() {
        return npcs;
    }

    public Machine getMachine(String name) {
        for (Machine machine : machines) {
            if (machine.getName().equals(name)) {
                return machine;
            }
        }
        return null;
    }

    public String toString() {
        String RoomNaDe = getName() + "\n" + getDescription();

        for (Exit exit : exits) {
            RoomNaDe += "\n" + exit.getName();
        }

        for (Item item : items) {
            RoomNaDe += "\n" + item.getName();
        }

        for (Npc npc : npcs) {
            RoomNaDe += "\n" + npc.getName();
        }

        for (Machine machine : machines) {
            RoomNaDe += "\n" + machine.getName();
        }

        return RoomNaDe;
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public void removeNpc(Npc npc) {
        npcs.remove(npc);
    }
}
