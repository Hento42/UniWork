package org.uob.a2.parser;

import org.uob.a2.*;
import org.uob.a2.engine.*;
import java.util.List;
import org.uob.a2.model.ResourceType;
import java.util.Map;

public class GraphCommand extends Command {

    public GraphCommand(List<String> words) {
        super(words);
    }

    public String execute(Context ctx) {

        // Checks the words entered against all of the resources, and if it is present calls the graph method with the resource type equivalent
        if (words.size() >= 2) {
            switch (words.get(1).toLowerCase()) {
                case "wood":
                    return graph(ctx, ResourceType.WOOD);
                case "iron_ore":
                case "ironore":
                    return graph(ctx, ResourceType.IRON_ORE);
                case "iron":
                    return graph(ctx, ResourceType.IRON);
                case "gold":
                    return graph(ctx, ResourceType.GOLD);
                case "grain":
                    return graph(ctx, ResourceType.GRAIN);
                case "meat":
                    return graph(ctx, ResourceType.MEAT);
                case "food":
                    return graph(ctx, ResourceType.FOOD);
                case "people":
                    return graph(ctx, ResourceType.PEOPLE);
                case "stone":
                    return graph(ctx, ResourceType.STONE);
                case "swords":
                case "sword":
                    return graph(ctx, ResourceType.SWORDS);
                case "swordsmen":
                case "swordsman":
                    return graph(ctx, ResourceType.SWORDSMEN);
                default:
                    return "Invalid Resource";
            }
        }
        return "Invalid Resource";
    }

    // Method to generate the graph of a particular resource over time
    public String graph(Context ctx, ResourceType res) {
        List<Map<ResourceType, Integer>> hist = ctx.state().getHistory();
        // Sets variables required
        int max = 0;
        int num = 0;
        String filler = ".";
        System.out.println("Graph of " + res);
        System.out.println("X-axis: Amount of resources, Y-axis: Tick");
        // Iterates through the history, and finds the correct resource type. If it is greater than the max value, makes it the new max
        for (int i = 0; i < hist.size(); i++) {
            for (Map.Entry<ResourceType, Integer> theMap : hist.get(i).entrySet()) {
                if (theMap.getKey().equals(res)) {
                    if (theMap.getValue() > max) {
                        max = theMap.getValue();
                    }
                }
            }
        }
        // Uses the max value found to produce a graph by generating a string of up to 42 characters with an X at the point of the resource
        // Then splits the max value to produce a graph with values at the bottom showing the scale
        // Prints a new line of the graph for each tick which takes place
        for (int i = 0; i < hist.size(); i++) {
            for (Map.Entry<ResourceType, Integer> theMap : hist.get(i).entrySet()) {
                if (theMap.getKey().equals(res)) {
                    num = (42*theMap.getValue()) / max;
                    if (num == 0) {
                        System.out.println(filler.repeat(0) + "X");
                    }
                    else {
                        System.out.println(filler.repeat(num-1) + "X");
                    }
                }
            }
        }
        System.out.println("|         |         |         |          |");
        return ("0" + "       " + max/4 + "      " + max/2 + "      " + 3*max/4 + "       " + max);
            
    }

}