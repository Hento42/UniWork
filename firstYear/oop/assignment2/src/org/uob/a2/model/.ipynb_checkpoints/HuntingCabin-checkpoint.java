package org.uob.a2.model;

import org.uob.a2.model.ResourceType;
import org.uob.a2.*;
import org.uob.a2.engine.*;

public class HuntingCabin extends Producer implements Tickable {

    public HuntingCabin() {
        // Passes the required values into the super method and the variables
        // Adds the cost required to build the entity
        super("HuntingCabin", ResourceType.MEAT, 10);

        this.addCost(ResourceType.WOOD, 50);
        this.addCost(ResourceType.STONE, 15);
    }

    // Produce command to add the resource generated to the inventory
    public void produce(Context ctx) {
        ctx.state().addResource(this.product, this.amount);
    }

    // Defines the way the information is stored in the file when saving
    public String toCSV() {
        return ("HuntingCabin," + name + "," + product.name() + "," + String.valueOf(amount));
    }

    // Ticks to allow the producing to occur
    public void tick(Context ctx) {
        this.produce(ctx);
    }
    
}