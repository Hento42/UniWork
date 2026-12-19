package org.uob.a2.model;

import org.uob.a2.model.ResourceType;
import org.uob.a2.*;
import org.uob.a2.engine.*;
import java.util.Map;

public class TradeShip extends Consumer implements Tickable {

    // Defines the required variables, allowing scaling of amount and gold per level, and storing details about items stored in the file when saving
    // Adds the cost required to build the entity
    protected ResourceType resourceTwo;
    protected int amountTwo;
    protected ResourceType resourceThree;
    protected int amountThree;
    protected int goldAmount;

    protected int level;
    protected int stored;

    public TradeShip() {
        // Passes the required values into the super method and the variables
        super("TradeShip", ResourceType.IRON, 20);

        this.level = 1;
        this.stored = 0;
        this.resourceTwo = ResourceType.STONE;
        this.amountTwo = 20;
        this.resourceThree = ResourceType.FOOD;
        this.amountThree = 20;
        this.goldAmount = 50;

        this.addCost(ResourceType.WOOD, 400);
        this.addCost(ResourceType.IRON, 10);
    }

    // Consume command to remove the resources from the inventory if there are enough of them, and add them to stored
    // Prints a message if the consumer is full every tick
    public void consume(Context ctx) {
        if (ctx.state().getResourceAmount(this.consumedResource) >= amount*level && ctx.state().getResourceAmount(this.resourceTwo) >= amountTwo*level && ctx.state().getResourceAmount(this.resourceThree) >= amountThree*level && this.stored < this.amount*level) {
            ctx.state().removeResource(this.consumedResource, amount*level);
            ctx.state().removeResource(this.resourceTwo, amountTwo*level);
            ctx.state().removeResource(this.resourceThree, amountThree*level);
            this.stored += (amount*level);
        }
        if (this.stored >= this.amount*level) {
            System.out.println("Trade Ship full, launch it with \"Sail <name>\"");
        }
    }

    // Defines the way the information is stored in the file when saving
    public String toCSV() {
        return ("TradeShip,"+name+","+this.consumedResource+","+this.amount+","+this.resourceTwo+","+this.amountTwo+","+this.resourceThree+","+this.amountThree+","+this.goldAmount+","+this.level+","+this.stored);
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
            return ("The trade ship sails off, and returns with " + this.goldAmount*this.level + " gold.");
        }
        else {
            return "The trade ship is not full yet";
        }
    }

    // Method to add values to the stored variable when loading from a file
    public void addStored(int amountStored) {
        this.stored = amountStored;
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
        for (Map.Entry<ResourceType, Integer> cost : this.getCosts().entrySet()) {
            this.addCost(cost.getKey(), cost.getValue()*2);
        }
        this.level += 1;
        return (this.name + " levelled up to level " + this.level);
    }

}