package org.uob.a2.simulation;

import java.util.ArrayList;

public class ResourceManage {

    private ArrayList<Resource> resources;

    public ResourceManage() {    // use to store multiple Resource objects.
        resources = new ArrayList<>();
    }
    public void addResource(Resource resource) {    // // Adds a Resource object to the resources list.
        resources.add(resource);
    }
    public Resource getResource(String name){   // find resource by name
        for (Resource resource : resources) {
            if(resource.getName().equals(name)){
                return resource;
            }
        }
            return null;
    }
    public ArrayList<Resource> getAllResources() {
        return resources;
    }
    public void addAmount(String name, int amount) {
        Resource resource = getResource(name);
        if (resource != null) {
            resource.addAmount(amount);
        }
    }
    public void removeAmount(String name, int amount) {  // Finds a resourcedecreases its stored amount if available.
        Resource resource = getResource(name);
        if (resource != null && resource.getAmount() >= amount) {
            resource.removeAmount(amount);
        }
    }
}