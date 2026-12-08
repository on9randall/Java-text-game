package org.uob.a2.gameobjects;
import org.uob.a2.simulation.Consumer;
import org.uob.a2.simulation.ResourceManage;
import org.uob.a2.simulation.Resource;
import org.uob.a2.simulation.Producer;
public class ConvertMachine extends Machine implements Consumer,Producer{   //follows the rule defined in consumer and producer
    private String resourceUsed;
    private int amountUsed;
    private String resourceMade;
    private int amountMade;
    private ResourceManage resourceManage;
    
    public ConvertMachine(String name, String description, boolean isOn,String resourceUsed, int amountUsed,String resourceMade, int amountMade,ResourceManage resourceManage) {
        super(name, description, isOn);
        this.resourceUsed = resourceUsed;
        this.amountUsed = amountUsed;
        this.resourceMade = resourceMade;
        this.amountMade = amountMade;
        this.resourceManage = resourceManage;
    }
        public String getResourceUsed() {
            return resourceUsed;
    }
        public int getAmountUsed() {
            return amountUsed;
    }
        public String getResourceMade() {
            return resourceMade;
    }
        public int getAmountMade() {
            return amountMade;
    }
    public String tick() {
    if (!isOn()) {
        return "Converter Machine: " + getName() + " is not on.";
    }
    Resource storedResource = resourceManage.getResource(resourceUsed);
    if (storedResource == null || storedResource.getAmount() < amountUsed) {
        return "Converter Machine: " + getName() + " does not have enough " + resourceUsed + ".";
    }
    resourceManage.removeAmount(resourceUsed, amountUsed);
    resourceManage.addAmount(resourceMade, amountMade);
    return "Converter Machine: " + getName() + " converted " + amountUsed + " " + resourceUsed + " into " + amountMade + " " + resourceMade + ".";
}
    }
