package org.uob.a2.model;

import org.uob.a2.model.ResourceType;
import org.uob.a2.*;
import org.uob.a2.engine.*;

public class Barracks extends Converter implements Tickable {

    // Creates new variables for additional inputs/outputs
    protected ResourceType inputTwo;
    protected int inputAmountTwo;
    protected ResourceType inputThree;
    protected int inputAmountThree;

    public Barracks() {
        // Passes the required values into the super method and the variables
		// Adds the cost required to build the entity
        super("Barracks", ResourceType.PEOPLE, 1, ResourceType.SWORDSMEN, 1); 
        this.inputTwo =  ResourceType.SWORDS;
        this.inputAmountTwo = 2;
        this.inputThree = ResourceType.FOOD;
        this.inputAmountThree = 10;

        this.addCost(ResourceType.WOOD, 500);
        this.addCost(ResourceType.STONE, 800);
    }

    // Extra methods to return additional resources and amounts if they aren't defined in the converter parent class
    public ResourceType getInputTwo() {
        return inputTwo;
    }
    
    public int getInputAmountTwo() {
        return inputAmountTwo;
    }

    public ResourceType getInputThree() {
        return inputThree;
    }
    
    public int getInputAmountThree() {
        return inputAmountThree;
    }

    // Convert command to remove the input resources and add the output resources generated to the inventory
    public void convert(Context ctx) {
        if (ctx.state().getResourceAmount(input) >= inputAmount && ctx.state().getResourceAmount(inputTwo) >= inputAmountTwo && ctx.state().getResourceAmount(inputThree) >= inputAmountThree) {
            ctx.state().removeResource(input, inputAmount);
            ctx.state().removeResource(inputTwo, inputAmountTwo);
            ctx.state().removeResource(inputThree, inputAmountThree);
            ctx.state().addResource(output, outputAmount);
        }
    }

    // Defines the way the information is stored in the file when saving
    public String toCSV() {
        return ("Barracks,"+name+","+this.input+","+this.inputAmount+","+this.inputTwo+","+this.inputAmountTwo+","+this.inputThree+","+this.inputAmountThree+","+this.output+","+this.outputAmount);
    }

    // Ticks to allow the converting to occur
    public void tick(Context ctx) {
        this.convert(ctx);
    }
    
}