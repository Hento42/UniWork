package org.uob.a2.parser;

import org.uob.a2.*;
import org.uob.a2.engine.*;
import java.util.List;

public class InfoCommand extends Command {

    public InfoCommand(List<String> words) {
        super(words);
    }

    public String execute(Context ctx) {

        // If no extra words are entered, prints a generic info menu
        // If there are, it compares them to the different info commands to print a specific info menu
        if (words.size() >= 2) {
        
            switch (words.get(1).toLowerCase()) {
                // Prints all the current entities that are built in the simulation
                case "entities":
                case "entity":
                    System.out.println("");
                    System.out.println("List of the current entities:");
                    System.out.println("For more details on specific entity type, use Info <Entity type>");
                    System.out.println("");
                    System.out.println("Producers");
                    System.out.println("Type, Name, Resources produced");
                    for (Producer prod : ctx.state().getProducers()){
                        System.out.println(prod.toCSV());
                    }
                    System.out.println("");
                    System.out.println("Converters");
                    System.out.println("Type, Name, Resources converted to/from");        
                    for (Converter conv : ctx.state().getConverters()){
                        System.out.println(conv.toCSV());
                    }
                    System.out.println("");
                    System.out.println("Consumers");
                    System.out.println("Type, Name, Resources consumed, gold when full, level, resources stored");        
                    for (Consumer cons : ctx.state().getConsumers()){
                        System.out.println(cons.toCSV());
                    }
                    break;
                // Prints the user's current inventory
                case "resources":
                case "resource":
                    System.out.println(ctx.state().getInventory());
                    break;
                // Prints generic information about all of the specific entities
                case "lumber":
                case "mill":
                case "lumbermill":
                    System.out.println("");
                    System.out.println("Lumber Mill:");
                    System.out.println("Producer");
                    System.out.println("15 wood per tick");
                    System.out.println("Building cost:");
                    System.out.println("50 wood, 15 stone");
                    break;
                case "farm":
                    System.out.println("");
                    System.out.println("Farm:");
                    System.out.println("Producer");
                    System.out.println("5 grain per tick");
                    System.out.println("Building cost:");
                    System.out.println("20 wood, 5 stone");
                    break;
                case "mine":
                    System.out.println("");
                    System.out.println("Mine:");
                    System.out.println("Producer");
                    System.out.println("5 iron ore per tick");
                    System.out.println("Building cost:");
                    System.out.println("100 wood, 70 stone");
                    break;
                case "quarry":
                    System.out.println("");
                    System.out.println("Quarry:");
                    System.out.println("Producer");
                    System.out.println("10 stone per tick");
                    System.out.println("Building cost:");
                    System.out.println("100 wood, 30 stone");
                    break;
                case "hunting":
                case "cabin":
                case "hunting cabin":
                    System.out.println("");
                    System.out.println("Hunting cabin:");
                    System.out.println("Producer");
                    System.out.println("10 meat per tick");
                    System.out.println("Building cost:");
                    System.out.println("50 wood, 15 stone");
                    break;
    
                case "furnace":
                    System.out.println("");
                    System.out.println("Furnace:");
                    System.out.println("Converter");
                    System.out.println("5 iron ore + 20 wood -> 2 iron + 3 stone");
                    System.out.println("Building cost:");
                    System.out.println("70 wood, 100 stone");
                    break;
                case "blacksmith":
                    System.out.println("");
                    System.out.println("Blacksmith:");
                    System.out.println("Converter");
                    System.out.println("1 iron ore + 10 wood -> 1 sword");
                    System.out.println("Building cost:");
                    System.out.println("200 wood, 400 stone");
                    break;
                case "barracks":
                    System.out.println("");
                    System.out.println("Barracks:");
                    System.out.println("Converter");
                    System.out.println("1 person + 2 swords + 10 food -> 1 swordsman");
                    System.out.println("Building cost:");
                    System.out.println("500 wood, 800 stone");
                    break;
                case "kitchen":
                    System.out.println("");
                    System.out.println("Kitchen:");
                    System.out.println("Converter");
                    System.out.println("5 grain + 5 meat -> 5 food");
                    System.out.println("Building cost:");
                    System.out.println("60 wood, 80 stone");
                    break;
                case "house":
                    System.out.println("");
                    System.out.println("House:");
                    System.out.println("Converter");
                    System.out.println("20 food -> 1 person");
                    System.out.println("Building cost:");
                    System.out.println("50 wood, 25 stone");
                    break;
    
                case "trade":
                case "tradeship":
                    System.out.println("");
                    System.out.println("Trade ship:");
                    System.out.println("Consumer");
                    System.out.println("20 iron, stone, and food per level -> 25 gold per level");
                    System.out.println("Building cost:");
                    System.out.println("400 wood, 10 iron");
                    System.out.println("Upgrade cost:");
                    System.out.println("200 wood, 20 iron, 50 gold (doubles for each level)");
                    break;
                case "war":
                case "warship":
                    System.out.println("");
                    System.out.println("Warship:");
                    System.out.println("Consumer");
                    System.out.println("16 swordsmen per level -> 100 gold per level");
                    System.out.println("Building cost:");
                    System.out.println("700 wood, 20 iron");
                    System.out.println("Upgrade cost:");
                    System.out.println("400 wood, 30 iron, 150 gold (doubles for each level)");
                    break;
                    
                default:
                    System.out.println("Invalid entity");
                    break;
            }
        }
        else {
            System.out.println("Info commands:");
            System.out.println("Help entities - Provides details on the current entities in the simulation");
            System.out.println("Help <Entity> - Provides information about a specific entity type");
        }
        return "";
    }


}