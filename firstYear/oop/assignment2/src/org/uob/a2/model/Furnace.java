package org.uob.a2.model;

import org.uob.a2.model.ResourceType;
import org.uob.a2.*;
import org.uob.a2.engine.*;

public class Furnace extends Converter implements Tickable {

    // Creates new variables for additional inputs/outputs
    protected ResourceType inputTwo;
    protected int inputAmountTwo;
    protected ResourceType outputTwo;
    protected int outputAmountTwo;

    public Furnace() {
        // Passes the required values into the super method and the variables
		// Adds the cost required to build the entity
        super("Furnace", ResourceType.IRON_ORE, 5, ResourceType.STONE, 3); 
        this.inputTwo = ResourceType.WOOD;
        this.inputAmountTwo = 20;
        this.outputTwo = ResourceType.IRON;
        this.outputAmountTwo = 2;

        this.addCost(ResourceType.WOOD, 70);
        this.addCost(ResourceType.STONE, 100);
    }

    // Extra methods to return additional resources and amounts if they aren't defined in the converter parent class
    public ResourceType getInputTwo() {
        return inputTwo;
    }
    
    public int getInputAmountTwo() {
        return inputAmountTwo;
    }

    public ResourceType getOutputTwo() {
        return inputTwo;
    }
    
    public int getOutputAmountTwo() {
        return inputAmountTwo;
    }

    // Convert command to remove the input resources and add the output resources generated to the inventory
    public void convert(Context ctx) {
        if (ctx.state().getResourceAmount(input) >= inputAmount && ctx.state().getResourceAmount(inputTwo) >= inputAmountTwo) {
            ctx.state().removeResource(input, inputAmount);
            ctx.state().removeResource(inputTwo, inputAmountTwo);
            ctx.state().addResource(output, outputAmount);
            ctx.state().addResource(outputTwo, outputAmountTwo);
        }
    }

    // Defines the way the information is stored in the file when saving
    public String toCSV() {
        return ("Furnace,"+name+","+this.input+","+this.inputAmount+","+this.inputTwo+","+this.inputAmountTwo+","+this.output+","+this.outputAmount+","+this.outputTwo+","+this.outputAmountTwo);
    }

    // Ticks to allow the converting to occur
    public void tick(Context ctx) {
        this.convert(ctx);
    }
    
}