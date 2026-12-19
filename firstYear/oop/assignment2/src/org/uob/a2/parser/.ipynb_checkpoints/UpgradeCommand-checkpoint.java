package org.uob.a2.parser;

import org.uob.a2.model.ResourceType;
import org.uob.a2.*;
import org.uob.a2.engine.*;
import java.util.Map;
import java.util.List;

public class UpgradeCommand extends Command {

    public UpgradeCommand(List<String> words) {
        super(words);
    }

    public String execute(Context ctx) {
        boolean valid = true;
        boolean found = false;

        // Checks a second word was entered, and compares it to the names of the consumers
        if (words.size() >= 2) {
            switch (words.get(1).toLowerCase()) {
                case "tradeship":
                case "trade":
                    try {
                        for (Consumer cons : ctx.state().getConsumers()){
                            if (cons.getName().equals("TradeShip")) {
                                found = true;
                                // Iterates through the required cost , and checks they are all met
                                for (Map.Entry<ResourceType, Integer> cost : cons.getCosts().entrySet()) {
                                    if (cost.getValue() > ctx.state().getResourceAmount(cost.getKey())){
                                        valid = false;
                                    }
                                }
                                // Runs the levelUp command if all the costs are met
                                if (valid) {
                                    return cons.levelUp(ctx);
                                }
                                else {
                                    return ("Not enough resources, you require: " + String.valueOf(cons.getCosts()));
                                }
                            }
                        }
                        if (!found) {
                            return "No trade ship consumer present";
                        }
                    }
                    catch(Exception e) {
                        return "No Trade ship consumer present";
                    }
                    break;
                case "warship":
                case "war":
                    try {
                        for (Consumer cons : ctx.state().getConsumers()){
                            if (cons.getName().equals("WarShip")) {
                                found = true;
                                for (Map.Entry<ResourceType, Integer> cost : cons.getCosts().entrySet()) {
                                    if (cost.getValue() > ctx.state().getResourceAmount(cost.getKey())){
                                        valid = false;
                                    }
                                }
                                if (valid) {
                                    return cons.levelUp(ctx);
                                }
                                else {
                                    return ("Not enough resources, you require: " + String.valueOf(cons.getCosts()));
                                }
                            }
                        }
                        if (!found) {
                            return "No Warship consumer present";
                        }
                    }
                    catch(Exception e) {
                        return "No Warship consumer present";
                    }
                    break;
                default:
                    return "Invalid consumer";
            }
        }
        return "Invalid consumer";
    }

}