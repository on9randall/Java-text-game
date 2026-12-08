
package org.uob.a2.gameobjects;

public class Exit {

    private String name;
    private Room source;
    private Room destination;
    private boolean locked;
    private Key key;

    public Exit(String name, Room destination) {
        this.name = name;
        this.destination = destination;
        this.locked = false;
        this.key = null;
    }

    public String getName() {
        return name;
    }

    public String getname() {
        return name;
    }

    public Room getSource() {
        return source;
    }

    public Room getDestination() {
        return destination;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setSource(Room source) {
        this.source = source;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public void setKey(Key key) {
        this.key = key;
    }

    public Key getKey() {
        return key;
    }

    public boolean unlock(Key key) {
        if (this.key == key) {
            locked = false;
            return true;
        }

        return false;
    }
}
