package org.uob.a2.model;

import org.uob.a2.model.ResourceType;
import org.uob.a2.*;
import org.uob.a2.engine.*;

public class House extends Converter implements Tickable {

    public House() {
        // Passes the required values into the super method and the variables
		// Adds the cost required to build the entity
        super("House", ResourceType.FOOD, 20, ResourceType.PEOPLE, 1);

        this.addCost(ResourceType.WOOD, 50);
        this.addCost(ResourceType.STONE, 25);
    }

    // Convert command to remove the input resources and add the output resources generated to the inventory
    public void convert(Context ctx) {
        if (ctx.state().getResourceAmount(input) >= inputAmount) {
            ctx.state().removeResource(input, inputAmount);
            ctx.state().addResource(output, outputAmount);
        }
    }

    // Defines the way the information is stored in the file when saving
    public String toCSV() {
        return ("House,"+name+","+this.input+","+this.inputAmount+","+this.output+","+this.outputAmount);
    }

    // Ticks to allow the converting to occur
    public void tick(Context ctx) {
        this.convert(ctx);
    }
}