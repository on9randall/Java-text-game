
package org.uob.a2.gameobjects;

import java.util.ArrayList;
import org.uob.a2.simulation.ResourceManage;
import org.uob.a2.simulation.Simulation;

public class GameMap {

    private Room currentRoom;
    private boolean isRunning;
    private ArrayList<EndCondition> endConditions;
    private ResourceManage resourceManage;
    private Simulation simulation;
    private boolean alienDefeated = false;

    public GameMap(Room startingRoom) {
        currentRoom = startingRoom;
        isRunning = true;
        endConditions = new ArrayList<>();
        resourceManage = new ResourceManage();
        simulation = new Simulation();
    }

    public void setCurrentRoom(Room room) {
        this.currentRoom = room;
    }

    public void stop() {
        this.isRunning = false;
    }

    public boolean isRunning() {
        return isRunning;
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public void addEndCondition(EndCondition endCondition) {
        endConditions.add(endCondition);
    }

    public void setAlienDefeated(boolean defeated) {
        alienDefeated = defeated;
    }

    public boolean isAlienDefeated() {
        return alienDefeated;
    }

    public ResourceManage getResourceManage() {
        return resourceManage;
    }

    public void checkEndCondition() {
        for (EndCondition condition : endConditions) {
            if (condition.isMet(this)) {
                isRunning = false;
                System.out.println(condition.getMessage());
                break;
            }
        }
    }
    public String tick() {
        String message = simulation.tick();
        checkEndCondition();
        return message;
    }
    public void addMachine(Machine machine) {
        simulation.addMachine(machine);
    }
}
