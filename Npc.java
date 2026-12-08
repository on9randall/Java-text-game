package org.uob.a2.gameobjects;


public class Npc extends GameObject{

    private String dialogue;
    
    public Npc(String name, String dialogue) {
        super(name,dialogue);
        this.dialogue = dialogue;
    }
    public String getdialogue() {
        return dialogue;
    }
}
