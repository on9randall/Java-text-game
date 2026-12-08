package org.uob.a2.simulation;

import java.util.ArrayList;
import org.uob.a2.gameobjects.Machine;

public class Simulation {

    private ArrayList<Machine> machines;
    private int tickCount;

    public Simulation() {
        machines = new ArrayList<>();
        tickCount = 0;
    }
    public void addMachine(Machine machine) {
        machines.add(machine);
    }
    public String tick() {

        String message = "";
        for (Machine machine : machines) {
            if (machine instanceof Producer && !(machine instanceof Consumer)) {
                message += machine.tick() + "\n";
            }
        }
        for (Machine machine : machines) {
            if (machine instanceof Producer && machine instanceof Consumer) {
                message += machine.tick() + "\n";
            }
        }

        for (Machine machine : machines) {
            if (machine instanceof Consumer && !(machine instanceof Producer)) {
                message += machine.tick() + "\n";
            }
        }

        tickCount++;
        return message;
    }
    public int getTickCount() {
        return tickCount;
    }
}