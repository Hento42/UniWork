package org.uob.a2.model;

import org.uob.a2.model.ResourceType;
import org.uob.a2.*;
import org.uob.a2.engine.*;

public class Blacksmith extends Converter implements Tickable {

    // Creates new variables for additional inputs/outputs
    protected ResourceType inputTwo;
    protected int inputAmountTwo;

    public Blacksmith() {
        // Passes the required values into the super method and the variables
        // Adds the cost required to build the entity

        super("Blacksmith", ResourceType.IRON, 1, ResourceType.SWORDS, 1); 
        this.inputTwo = ResourceType.WOOD;
        this.inputAmountTwo = 10;

        this.addCost(ResourceType.WOOD, 200);
        this.addCost(ResourceType.STONE, 400);
    }

    // Extra methods to return additional resources and amounts if they aren't defined in the converter parent class
    public ResourceType getInputTwo() {
        return inputTwo;
    }
    
    public int getInputAmountTwo() {
        return inputAmountTwo;
    }

    // Convert command to remove the input resources and add the output resources generated to the inventory
    public void convert(Context ctx) {
        if (ctx.state().getResourceAmount(input) >= inputAmount && ctx.state().getResourceAmount(inputTwo) >= inputAmountTwo) {
            ctx.state().removeResource(input, inputAmount);
            ctx.state().removeResource(inputTwo, inputAmountTwo);
            ctx.state().addResource(output, outputAmount);
        }
    }

    // Defines the way the information is stored in the file when saving
    public String toCSV() {
        return ("Blacksmith,"+name+","+this.input+","+this.inputAmount+","+this.inputTwo+","+this.inputAmountTwo+","+this.output+","+this.outputAmount);
    }

    // Ticks to allow the converting to occur
    public void tick(Context ctx) {
        this.convert(ctx);
    }
    
}