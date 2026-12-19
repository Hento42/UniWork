package org.uob.a2.parser;

import org.uob.a2.*;
import org.uob.a2.engine.*;
import org.uob.a2.model.*;
import java.util.List;

public class SailCommand extends Command {

    public SailCommand(List<String> words) {
        super(words);
    }

    public String execute(Context ctx) {
        boolean found = false;

        // Checks a consumer name is entered, and if it is checks if the name matches a consumer
        // If the name does match, runs the sail command in the consumer class to perform the final action on the consumer
        if (words.size() >= 2) {
            switch (words.get(1).toLowerCase()) {
                case "tradeship":
                case "trade":
                    try {
                        for (Consumer cons : ctx.state().getConsumers()){
                            //System.out.println(cons.getName());
                            if (cons.getName().equals("TradeShip")) {
                                found = true;
                                return cons.sail(ctx);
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
                            //System.out.println(cons.getName());
                            if (cons.getName().equals("WarShip")) {
                                found = true;
                                return cons.sail(ctx);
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