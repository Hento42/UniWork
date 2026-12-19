package org.uob.a2.engine;

import org.uob.a2.model.*;
import org.uob.a2.model.ResourceType;
import java.io.*;
import java.util.List;
import java.util.Arrays;

import java.util.ArrayList;
import java.nio.file.*;
import static java.nio.file.StandardOpenOption.*;


public class Engine {

    // Defining the variables required
    private SimulationState state;
    private int tick = 0;
    private String tickString = "";
    private boolean running = true;

    // Constructor to store the variables and add credits to follow instruction in document
    public Engine (SimulationState state) {
        this.state = state;
        this.state.addResource(ResourceType.CREDITS, 1000);
    }

    // Method to return the integer value of the current tick
    public int getCurrentTick() {
        return this.tick;
    }

    // Method to increment the tick, store the current inventory in history, and then print the inventory for the user
    public String nextTick() {
        this.tick += 1;
        state.updateHistory();
        System.out.println(state.getInventory());
        return this.tickString;
    }

    // Method to save the simulation to a file
    public String save(String filename) {

        // Defining the file path
        String thePath = "/jupyter/work/assignment2/hgt584/data/" + filename;
        Path file = Paths.get(thePath);

        // Saving the current tick at the top of the file
        String s = "CurrentTick,"+String.valueOf(this.getCurrentTick())+"\n";
        byte[] data = s.getBytes();

        try {
            OutputStream output = new BufferedOutputStream(Files.newOutputStream(file, CREATE, TRUNCATE_EXISTING));
            output.write(data);
            output.flush();
            output.close();
        }
        catch(Exception e) {
            return "Saving failed";
        }


        // Loops through all the resources, and if they are present in the inventory saves it to the file
        for (ResourceType type : ResourceType.values()) {
            
            s = (type+","+String.valueOf(this.state.getResourceAmount(type))+"\n");
            data = s.getBytes();

            if (this.state.getResourceAmount(type) != 0){
                try {
                    OutputStream output = new BufferedOutputStream(Files.newOutputStream(file, APPEND));
                    output.write(data);
                    output.flush();
                    output.close();
                }
                catch(Exception e) {
                    return "Saving failed";
                }
            }
        }

        
        // Loops through all the producers currently built and saves them to the file
        for (Producer prod : state.getProducers()){
            s = prod.toCSV()+"\n";
            data = s.getBytes();
    
            try {
                OutputStream output = new BufferedOutputStream(Files.newOutputStream(file, APPEND));
                output.write(data);
                output.flush();
                output.close();
            }
            catch(Exception e) {
                return "Saving failed";
            }
        }

        // Loops through all the converters currently built and saves them to the file
        for (Converter conv : state.getConverters()){
            s = conv.toCSV()+"\n";
            data = s.getBytes();
    
            try {
                OutputStream output = new BufferedOutputStream(Files.newOutputStream(file, APPEND));
                output.write(data);
                output.flush();
                output.close();
            }
            catch(Exception e) {
                return "Saving failed";
            }
        }

        // Loops through all the consumers currently built and saves them to the file
        for (Consumer cons : state.getConsumers()){
            s = cons.toCSV()+"\n";
            data = s.getBytes();
    
            try {
                OutputStream output = new BufferedOutputStream(Files.newOutputStream(file, APPEND));
                output.write(data);
                output.flush();
                output.close();
            }
            catch(Exception e) {
                return "Saving failed";
            }
        }

        
        return ("Saved to " + filename);
    }

    // A method used to check if a string has a corresponding enum value
    public boolean isStringInEnum(String input) {
        for (ResourceType value : ResourceType.values()) {
            if (value.name().equalsIgnoreCase(input.trim())) {
                return true; 
            }
        }
        return false;
    }

    // Method to load data saved in a file back into the simulation
    public String load(String filename) {
        
        // Getting the path and defining arrays to check whcih entities are present
        String thePath = "/jupyter/work/assignment2/hgt584/data/" + filename;
        Path file = Paths.get(thePath);
        String s = new String();
        String[] prods = {"Farm", "LumberMill", "Mine", "Quarry", "HuntingCabin"};
        String[] convs = {"Furnace", "Blacksmith", "Barracks", "Kitchen", "House"};
        String[] conss = {"TradeShip", "WarShip"};

        
        try {
            // Getting the input from the file
            InputStream input = new BufferedInputStream(Files.newInputStream(file));
            BufferedReader reader = new BufferedReader (new InputStreamReader(input));

            s = reader.readLine();
            String[] parts;

            // Looping until the input is null (no more data saved)
            while (s != null) {
                //System.out.println(s);

                // First updates the tick to match the save file
                parts = s.split(",");
                if (parts[0].equals("CurrentTick")) {
                    this.tick = Integer.valueOf(parts[1]);
                }
                    
                // Then checks if the string has an enum value to copy the resource values to the simulation
                else if (this.isStringInEnum(parts[0])) {
                    //System.out.println(parts[0]);
                    if (Integer.valueOf(parts[1]) != 0) {
                        this.state.updateResource(ResourceType.valueOf(parts[0]), Integer.valueOf(parts[1]));
                    }
                }

                // Checks through the remaining lines to find all the producers and add them to the current simulation
                else if (Arrays.asList(prods).contains(parts[0])) {
                    switch (parts[0].toLowerCase()) {
                        case "lumbermill":
                            LumberMill lumber = new LumberMill();
                            lumber.setName(parts[1]);
                            this.state.addProducer(lumber);
                            break;
                        case "farm":
                            Farm farm = new Farm();
                            farm.setName(parts[1]);
                            this.state.addProducer(farm);
                            break;
                        case "mine":
                            Mine mine = new Mine();
                            mine.setName(parts[1]);
                            this.state.addProducer(mine);
                            break;
                        case "quarry":
                            Quarry quarry = new Quarry();
                            quarry.setName(parts[1]);
                            this.state.addProducer(quarry);
                            break;
                        case "huntingcabin":
                            HuntingCabin cabin = new HuntingCabin();
                            cabin.setName(parts[1]);
                            this.state.addProducer(cabin);
                            break;
                    }
                }

                // Checks through the remaining lines to find all the converters and add them to the current simulation
                else if (Arrays.asList(convs).contains(parts[0])) {
                    switch (parts[0].toLowerCase()) {
                        case "furnace":
                            Furnace furnace = new Furnace();
                            furnace.setName(parts[1]);
                            this.state.addConverter(furnace);
                            break;
                        case "blacksmith":
                            Blacksmith blacksmith = new Blacksmith();
                            blacksmith.setName(parts[1]);
                            this.state.addConverter(blacksmith);
                            break;
                        case "barracks":
                            Barracks barracks = new Barracks();
                            barracks.setName(parts[1]);
                            this.state.addConverter(barracks);
                            break;
                        case "kitchen":
                            Kitchen kitchen = new Kitchen();
                            kitchen.setName(parts[1]);
                            this.state.addConverter(kitchen);
                            break;
                        case "house":
                            House house = new House();
                            house.setName(parts[1]);
                            this.state.addConverter(house);
                            break;
                    }
                }

                // Checks through the remaining lines to find all the consumers and add them to the current simulation
                else if (Arrays.asList(conss).contains(parts[0])) {
                    switch (parts[0].toLowerCase()) {
                        case "tradeship":
                            TradeShip trade = new TradeShip();
                            trade.setName(parts[1]);
                            trade.addStored(Integer.valueOf(parts[parts.length - 1]));
                            trade.setLevel(Integer.valueOf(parts[parts.length -2]));
                            this.state.addConsumer(trade);
                            break;
                        case "warship":
                            WarShip war = new WarShip();
                            war.setName(parts[1]);
                            war.addStored(Integer.valueOf(parts[parts.length - 1]));
                            war.setLevel(Integer.valueOf(parts[parts.length - 2]));
                            this.state.addConsumer(war);
                            break;
                    }
                }
                s = reader.readLine();
            }
            reader.close();
        }
            
        catch(Exception e) {
            return ("No file named " + filename + " found");
        }
        return ("Data loaded from " + filename);

    }

    // Method to update a variable to end the simulation when quit is run
    public void quitSim() {
        this.running = false;
    }

    // Method to check the running state to keep the simulation running
    public boolean isRunning() {
        return this.running;
    }
    
    // USED FOR TESTING
    public void initialiseDefaults() {
        //ADD ALL THE ENTITIES YOU CREATE TO THE PRODUCER, CONVERTER AND CONSUMER LISTS IN SIMULATIONSTATE HERE.
        this.state.initLists();
        this.state.addProducer(new Farm());
        this.state.addProducer(new HuntingCabin());
        this.state.addProducer(new LumberMill());
        this.state.addProducer(new Mine());
        this.state.addProducer(new Quarry());
        this.state.addConverter(new House());
        this.state.addConverter(new Barracks());
        this.state.addConverter(new Blacksmith());
        this.state.addConverter(new Kitchen());
        this.state.addConverter(new Furnace());
        this.state.addConsumer(new WarShip());
        this.state.addConsumer(new TradeShip());
        
    }

    
}