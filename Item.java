package org.uob.a2.gameobjects;


public class Item extends GameObject {

    private Room usedIn;
    private String usedText;

    public Item(String name, String description, Room usedIn, String usedText) {
        super(name, description);  // send name and des to parent class gameobject
        this.usedIn = usedIn;
        this.usedText = usedText;
    }

    public Room getusedIn() {
        return usedIn;
    }

    public String getusedText() {
        return usedText;
    }
}
