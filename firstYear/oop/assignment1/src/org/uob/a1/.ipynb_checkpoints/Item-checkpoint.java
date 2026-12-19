package org.uob.a1;

public class Item {
    String name;
    String description;
    boolean usable;
    boolean visible;
    
    public Item(String name, String description, boolean usable, boolean visible) {
        this.name = name;
        this.description = description;
        this.usable = usable;
        this.visible = visible;
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public void changeDescription (String description) {
        this.description = description;
    }

    public boolean isUsable() {
        return this.usable;
    }

    public void changeUse() {
        this.usable = !(this.usable);
    }

    public boolean isVisible() {
        return this.visible;
    }

    public void changeVisibility() {
        this.visible = !(this.visible);
    }
}