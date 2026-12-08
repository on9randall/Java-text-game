package org.uob.a2.gameobjects;
import org.uob.a2.simulation.Producer;
import org.uob.a2.simulation.ResourceManage;

public class ProduceMachine extends Machine implements Producer {
    private String resource;
    private int amount;
    private ResourceManage resourceManage;
    
    public ProduceMachine(String name, String description, boolean isOn,String resource,int amount,ResourceManage resourceManage){
        super(name, description,isOn);
        this.resource = resource;
        this.amount = amount;
        this.resourceManage = resourceManage;
    }
    public String getResourceMade() {
        return resource;
}
    public int getAmountMade() {
        return amount;
    }
    public String tick() {
        if(isOn()){
            resourceManage.addAmount(resource, amount);
            return "Producer Machine: " + getName() + " produced " + amount + " " + resource + ".";
        }
        else{
            return "Producer Machine: " + getName() + " is not on.";
        }
    }
}