
package org.uob.a2.gameobjects;

public abstract class GameObject {

    private String name;
    private String description;

    public GameObject(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {     // Allows the description to be changed.
        this.description = description;
    }
}
