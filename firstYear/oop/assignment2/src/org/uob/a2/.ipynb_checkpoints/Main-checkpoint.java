package org.uob.a2;
import org.uob.a2.engine.*;
import org.uob.a2.parser.*;
import org.uob.a2.model.*;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        // Creating the state and engine for command context
        SimulationState simState = new SimulationState();
        Engine simEngine = new Engine(simState);
        Context ctx = new Context(simEngine, simState);
        
        // Defining variables to run the simulation
        Parser parser = new Parser();
        simState.initLists();
        Scanner inputDevice = new Scanner (System.in);

        // Adding some resources to start with so you can build starting entities
        simState.addResource(ResourceType.WOOD, 300);
        simState.addResource(ResourceType.STONE, 150);

        // Main simulation loop to parse user input and run the commands
        while (simEngine.isRunning()) {
            System.out.print("[" + simEngine.getCurrentTick() + "] => Enter command: ");
            System.out.println(parser.parse(inputDevice.nextLine()).execute(ctx));
       }
   }
} 