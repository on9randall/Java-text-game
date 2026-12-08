package org.uob.a2.gameobjects;

/** A key item that unlocks exits leading to a target room. */
public class Key extends Item {
    private final Room targetRoom;

    public Key(String name, String description, Room usedIn, String usedText, Room targetRoom) {
        super(name, description, usedIn, usedText);
        this.targetRoom = targetRoom;
    }

    public Room getTargetRoom() {
        return targetRoom;
    }
}
