package org.uob.a2.parser;

import org.uob.a2.*;
import org.uob.a2.engine.*;
import java.util.List;

public class HelpCommand extends Command {

    public HelpCommand(List<String> words) {
        super(words);
    }

    public String execute(Context ctx) {

        // If no extra words are entered, prints a generic help menu
        // If there are, it compares them to the different help commands to print a specific help menu
        System.out.println("");
        if (words.size() >= 2) {
            switch (words.get(1).toLowerCase()) {
                case "resources":
                case "resource":
                    System.out.println("Available resources: Wood, Iron ore, Iron, Gold, Grain, Meat, Food, People, Stone, Swords, Swordsmen");
                    break;
                case "entities":
                case "entity":
                    System.out.println("Available producers: Lumber mill, Farm, Mine, Quarry, Hunting Cabin");
                    System.out.println("Available converters: Furnace, Blacksmith, Barracks, Kitchen, House");
                    System.out.println("Available consumers: Trade ship, Warship");
                    System.out.println("To view information about Entities, use Info <Entity>");
                    break;
                case "commands":
                case "command":
                case "cmd":
                    System.out.println("Available commands:");
                    System.out.println("Build|b <Entity> - Builds an entity if you have the required resources");
                    System.out.println("Cheat - Gives a large amount of all the resources for testing");
                    System.out.println("Graph|g <Resource> - Provides a graph of the quantity of the resource over time");
                    System.out.println("Help - Provides a help menu");
                    System.out.println("Info|i <Entity> - Provides information about one of the entities");
                    System.out.println("Load|l <filename> - Loads data saved in a file into the simulation");
                    System.out.println("Quit - Stops the simulation");
                    System.out.println("Sail <Consumer> - Sails one of the consumer ships to provide gold");
                    System.out.println("Save|s <filename> - Saves the current simulation state in a file");
                    System.out.println("Tick|t - Progresses the simulation by one tick");
                    System.out.println("Upgrade <Consumer> - Upgrades a consumer so it can consume more resources and provides more gold");
                    break;
                default:
                    System.out.println("Help commands:");
                    System.out.println("Help resources - Provides details on the resources");
                    System.out.println("Help entities - Provides details on the entities");
                    System.out.println("Help commands - Provides details on all the available commands");
            }
        }
        else {
            System.out.println("Help commands:");
            System.out.println("Help resources - Provides details on the resources");
            System.out.println("Help entities - Provides details on the entities");
            System.out.println("Help commands - Provides details on all the available commands");
        }
        return "";
    }

}