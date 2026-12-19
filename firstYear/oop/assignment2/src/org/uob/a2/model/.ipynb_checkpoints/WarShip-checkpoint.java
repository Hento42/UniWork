package org.uob.a2.model;

import org.uob.a2.model.ResourceType;
import org.uob.a2.*;
import org.uob.a2.engine.*;
import java.util.Map;

public class WarShip extends Consumer implements Tickable {

    // Defines the required variables, allowing scaling of amount and gold per level, and storing details about items stored in the file when saving
    // Adds the cost required to build the entity
    protected int goldAmount;

    protected int stored;
    protected int level;

    public WarShip() {
        // Passes the required values into the super method and the variables
        super("WarShip", ResourceType.SWORDSMEN, 16);
        this.goldAmount = 100;

        this.level = 1;
        this.stored = 0;

        this.addCost(ResourceType.WOOD, 700);
        this.addCost(ResourceType.IRON, 20);
        
    }

    // Consume command to remove the resources from the inventory if there are enough of them, and add them to stored
    // Prints a message if the consumer is full every tick
    public void consume(Context ctx) {
        if (ctx.state().getResourceAmount(this.consumedResource) >= amount*level && this.stored < this.amount*level) {
            ctx.state().removeResource(this.consumedResource, amount*level);
            this.stored += (amount*level);
        }
        if (this.stored >= this.amount*level) {
            System.out.println("Warship full, launch it with \"Sail <name>\"");
        }
    }

    // Defines the way the information is stored in the file when saving
    public String toCSV() {
        return ("WarShip,"+name+","+this.consumedResource+","+this.amount+","+this.goldAmount+","+this.level+","+this.stored);
    }

    // Ticks to allow the consuming to occur
    public void tick(Context ctx) {
        this.consume(ctx);
    }

    // Method to perform the final action on the consumer and collect the gold from the resources consumed, if the consumer is full
    public String sail(Context ctx) {
        if (this.stored >= this.amount*level) {
            this.stored = 0;
            ctx.state().addResource(ResourceType.GOLD, this.goldAmount*this.level);
            return ("The Warship sails off, and returns with " + this.goldAmount*this.level + " gold.");
        }
        else {
            return "The Warship is not full yet";
        }
    }

    // Method to add values to the stored variable when loading from a file
    public void addStored(int amountStored) {
        this.stored = amountStored;
        System.out.println(this.stored);
    }

    // Method to set the level when loading from a file
    public void setLevel(int level) {
        this.level = level;
    }

    // Method to level up, and update the cost to level up in future, by doubling it so it becomes exponentially more expensive
    public String levelUp(Context ctx) {
        for (Map.Entry<ResourceType, Integer> entry : this.getCosts().entrySet()) {
            ctx.state().removeResource(entry.getKey(), entry.getValue());
        }
        if (this.level == 1) {
            this.addCost(ResourceType.WOOD, 400);
            this.addCost(ResourceType.IRON, 30);
            this.addCost(ResourceType.GOLD, 150);
        }
        else {
            for (Map.Entry<ResourceType, Integer> cost : this.getCosts().entrySet()) {
                this.addCost(cost.getKey(), cost.getValue()*2);
            }
        }
        this.level += 1;
        return (this.name + " levelled up to level " + this.level);
    }

}