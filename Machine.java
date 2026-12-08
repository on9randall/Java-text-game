package org.uob.a2.gameobjects;
import org.uob.a2.simulation.Tickable;

public abstract class Machine extends GameObject implements Tickable {

    private boolean isOn;

    public Machine(String name, String description, boolean isOn) {
        super(name, description);
        this.isOn = isOn;
    }

    public boolean isOn() {
        return isOn;
    }

    public void toggle() {
        isOn = !isOn;
    }
}