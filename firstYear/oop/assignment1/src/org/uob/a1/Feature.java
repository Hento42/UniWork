package org.uob.a1;

public class Feature {
    String name;
    String description;
    Item itemContained;
    Item itemRequired;
    String useMessage;
    String usedDescription;
    boolean used;
    boolean usable;
    
    public Feature(String name, String description, String useMessage, String usedDescription) {
        this.name = name;
        this.description = description;
        this.used = false;
        this.useMessage = useMessage;
        this.usedDescription = usedDescription;
        this.usable = true;
        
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

    public void setContained (Item item) {
        this.itemContained = item;
    }

    public void setRequired (Item item) {
        this.itemRequired = item;
    }

    public Item getContained () {
        return this.itemContained;
    }

    public Item getRequired () {
        return this.itemRequired;
    }

    public Item useItem (Item itemUsed) {
        if (itemUsed == this.itemRequired && !this.used) {
            System.out.println(useMessage);
            this.description = this.usedDescription;
            Item theItem = this.itemContained;
            this.itemContained = null;
            this.used = true;
            return theItem;
        }
        else {
            System.out.println("The item you used did nothing");
            return null;
        }
    }

    public boolean getUsed() {
        return this.used;
    }

    public boolean getUsable() {
        return this.usable;
    }

    public void changeUsable() {
        this.usable = !this.usable;
    }
}