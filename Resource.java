package org.uob.a2.simulation;

public class Resource {
    private String name;
    private int amount;

    public Resource(String name, int amount) {
        this.name = name;
        this.amount = amount;
    }
    public String getName(){
        return name;   
    }
    public int getAmount(){
        return amount;
    }
    public void addAmount(int amount) {
        this.amount = this.amount + amount;
    }
    public void removeAmount(int amount) {
        this.amount = this.amount - amount;
    }
}