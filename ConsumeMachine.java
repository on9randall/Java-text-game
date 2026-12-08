package org.uob.a2.gameobjects;

import org.uob.a2.simulation.Consumer;
import org.uob.a2.simulation.Resource;
import org.uob.a2.simulation.ResourceManage;

public class ConsumeMachine extends Machine implements Consumer {
    private String resource;
    private int amount;
    private ResourceManage resourceManage;

    public ConsumeMachine(String name, String description, boolean isOn,
                          String resource, int amount, ResourceManage resourceManage) {
        super(name, description, isOn);
        this.resource = resource;
        this.amount = amount;
        this.resourceManage = resourceManage;
    }

    public String getResourceUsed() {
        return resource;
    }

    public int getAmountUsed() {
        return amount;
    }

    public String tick() {
        if (!isOn()) {
            return "Consumer Machine: " + getName() + " is not on.";
        }

        Resource storedResource = resourceManage.getResource(resource);
        if (storedResource == null || storedResource.getAmount() < amount) {
            return "Consumer Machine: " + getName() + " does not have enough " + resource + ".";
        }

        resourceManage.removeAmount(resource, amount);
        return "You used " + amount + " " + resource + ".";
    }
}
