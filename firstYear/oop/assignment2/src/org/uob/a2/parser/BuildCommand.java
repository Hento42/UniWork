package org.uob.a2.parser;

import org.uob.a2.*;
import org.uob.a2.engine.*;
import org.uob.a2.model.*;
import java.util.List;
import java.util.Map;

public class BuildCommand extends Command {

    public BuildCommand(List<String> words) {
        super(words);
    }

    public String execute(Context ctx) {

        // Defining the variables needed for building
        boolean valid = true;
        Map<ResourceType, Integer> costs;
        String name;
        int maxNum = 0;
        boolean present = false;

        // Checks there is a second word in the input
        if (words.size() >= 2) {

            // Checks what the second word is to compare it to the available entities
            // All of the producers and converters use the same methods, so I've only commented the first one
            // The consumers start the same but have a different end, so the ending of the first one has been commented
            switch (words.get(1).toLowerCase()) {
                case "lumber":
                case "mill":
                case "lumbermill":

                    // Creates a new entity, to check the costs are met
                    LumberMill lumber = new LumberMill();
                    costs = lumber.getCosts();
                    
                    for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                        if (ctx.state().getResourceAmount(entry.getKey()) < entry.getValue()) {
                            valid = false;
                        }
                    }

                    // If the costs are met, removes those resources from the inventory
                    if (valid) {
                        for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                            ctx.state().removeResource(entry.getKey(), entry.getValue());
                            // Iterates through all the producers, and for those of the same type, checks the number in its name
                            // From here, finds the maximum of those numbers and adds one to it, to produce the new name for the entity
                            // This ensures all the entity names are unique
                            for (Producer prod : ctx.state().getProducers()){
                                if (prod.getName().split("-")[0].equals("LumberMill")){
                                    if (maxNum < Integer.valueOf(prod.getName().split("-")[1])) {
                                        maxNum = Integer.valueOf(prod.getName().split("-")[1]);   
                                    }
                                }
                            }
                        }
                        // Updates the name of the entity with the new number to make it unique, then adds the producer to the list of producers
                        lumber.setName("LumberMill-"+String.valueOf(maxNum+1));
                        ctx.state().addProducer(lumber);
                        return ("Lumber Mill built");
                    }
                    else {
                        return ("Insufficient resources");
                    }
                    
                case "farm":
                    Farm farm = new Farm();
                    costs = farm.getCosts();
                    
                    for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                        if (ctx.state().getResourceAmount(entry.getKey()) < entry.getValue()) {
                            valid = false;
                        }
                    }
                    if (valid) {
                        for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                            ctx.state().removeResource(entry.getKey(), entry.getValue());
                            for (Producer prod : ctx.state().getProducers()){
                                if (prod.getName().split("-")[0].equals("Farm")){
                                    if (maxNum < Integer.valueOf(prod.getName().split("-")[1])) {
                                        maxNum = Integer.valueOf(prod.getName().split("-")[1]);   
                                    }
                                }
                            }
                        }
                        farm.setName("Farm-"+String.valueOf(maxNum+1));
                        ctx.state().addProducer(farm);
                        return ("Farm built");
                    }
                    else {
                        return ("Insufficient resources");
                    }
                    
                case "mine":
                    Mine mine = new Mine();
                    costs = mine.getCosts();
                    
                    for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                        if (ctx.state().getResourceAmount(entry.getKey()) < entry.getValue()) {
                            valid = false;
                        }
                    }
                    if (valid) {
                        for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                            ctx.state().removeResource(entry.getKey(), entry.getValue());
                            for (Producer prod : ctx.state().getProducers()){
                                if (prod.getName().split("-")[0].equals("Mine")){
                                    if (maxNum < Integer.valueOf(prod.getName().split("-")[1])) {
                                        maxNum = Integer.valueOf(prod.getName().split("-")[1]);   
                                    }
                                }
                            }
                        }
                        mine.setName("Mine-"+String.valueOf(maxNum+1));
                        ctx.state().addProducer(mine);
                        return ("Mine built");
                    }
                    else {
                        return ("Insufficient resources");
                    }
                    
                case "quarry":
                    Quarry quarry = new Quarry();
                    costs = quarry.getCosts();
                    
                    for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                        if (ctx.state().getResourceAmount(entry.getKey()) < entry.getValue()) {
                            valid = false;
                        }
                    }
                    if (valid) {
                        for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                            ctx.state().removeResource(entry.getKey(), entry.getValue());
                            for (Producer prod : ctx.state().getProducers()){
                                if (prod.getName().split("-")[0].equals("Quarry")){
                                    if (maxNum < Integer.valueOf(prod.getName().split("-")[1])) {
                                        maxNum = Integer.valueOf(prod.getName().split("-")[1]);   
                                    }
                                }
                            }
                        }
                        quarry.setName("Quarry-"+String.valueOf(maxNum+1));
                        ctx.state().addProducer(quarry);
                        return ("Quarry built");
                    }
                    else {
                        return ("Insufficient resources");
                    }
                    
                case "hunting":
                case "cabin":
                case "hunting cabin":
                    HuntingCabin cabin = new HuntingCabin();
                    costs = cabin.getCosts();
                    
                    for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                        if (ctx.state().getResourceAmount(entry.getKey()) < entry.getValue()) {
                            valid = false;
                        }
                    }
                    if (valid) {
                        for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                            ctx.state().removeResource(entry.getKey(), entry.getValue());
                            for (Producer prod : ctx.state().getProducers()){
                                if (prod.getName().split("-")[0].equals("HuntingCabin")){
                                    if (maxNum < Integer.valueOf(prod.getName().split("-")[1])) {
                                        maxNum = Integer.valueOf(prod.getName().split("-")[1]);   
                                    }
                                }
                            }
                        }
                        cabin.setName("HuntingCabin-"+String.valueOf(maxNum+1));
                        ctx.state().addProducer(cabin);
                        return ("Hunting Cabin built");
                    }
                    else {
                        return ("Insufficient resources");
                    }
    
                case "furnace":
                    Furnace furnace = new Furnace();
                    costs = furnace.getCosts();
                    
                    for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                        if (ctx.state().getResourceAmount(entry.getKey()) < entry.getValue()) {
                            valid = false;
                        }
                    }
                    if (valid) {
                        for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                            ctx.state().removeResource(entry.getKey(), entry.getValue());
                            for (Converter conv : ctx.state().getConverters()){
                                if (conv.getName().split("-")[0].equals("Furnace")){
                                    if (maxNum < Integer.valueOf(conv.getName().split("-")[1])) {
                                        maxNum = Integer.valueOf(conv.getName().split("-")[1]);   
                                    }
                                }
                            }
                        }
                        furnace.setName("Furnace-"+String.valueOf(maxNum+1));
                        ctx.state().addConverter(furnace);
                        return ("Furnace built");
                    }
                    else {
                        return ("Insufficient resources");
                    }
                    
                case "blacksmith":
                    Blacksmith smith = new Blacksmith();
                    costs = smith.getCosts();
                    
                    for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                        if (ctx.state().getResourceAmount(entry.getKey()) < entry.getValue()) {
                            valid = false;
                        }
                    }
                    if (valid) {
                        for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                            ctx.state().removeResource(entry.getKey(), entry.getValue());
                            for (Converter conv : ctx.state().getConverters()){
                                if (conv.getName().split("-")[0].equals("Blacksmith")){
                                    if (maxNum < Integer.valueOf(conv.getName().split("-")[1])) {
                                        maxNum = Integer.valueOf(conv.getName().split("-")[1]);   
                                    }
                                }
                            }
                        }
                        smith.setName("Blacksmith-"+String.valueOf(maxNum+1));
                        ctx.state().addConverter(smith);
                        return ("Blacksmith built");
                    }
                    else {
                        return ("Insufficient resources");
                    }
                    
                case "barracks":
                    Barracks barracks = new Barracks();
                    costs = barracks.getCosts();
                    
                    for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                        if (ctx.state().getResourceAmount(entry.getKey()) < entry.getValue()) {
                            valid = false;
                        }
                    }
                    if (valid) {
                        for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                            ctx.state().removeResource(entry.getKey(), entry.getValue());
                            for (Converter conv : ctx.state().getConverters()){
                                if (conv.getName().split("-")[0].equals("Barracks")){
                                    if (maxNum < Integer.valueOf(conv.getName().split("-")[1])) {
                                        maxNum = Integer.valueOf(conv.getName().split("-")[1]);   
                                    }
                                }
                            }
                        }
                        barracks.setName("Barracks-"+String.valueOf(maxNum+1));
                        ctx.state().addConverter(barracks);
                        return ("Barracks built");
                    }
                    else {
                        return ("Insufficient resources");
                    }
                    
                case "kitchen":
                    Kitchen kitchen = new Kitchen();
                    costs = kitchen.getCosts();
                    
                    for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                        if (ctx.state().getResourceAmount(entry.getKey()) < entry.getValue()) {
                            valid = false;
                        }
                    }
                    if (valid) {
                        for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                            ctx.state().removeResource(entry.getKey(), entry.getValue());
                            for (Converter conv : ctx.state().getConverters()){
                                if (conv.getName().split("-")[0].equals("Kitchen")){
                                    if (maxNum < Integer.valueOf(conv.getName().split("-")[1])) {
                                        maxNum = Integer.valueOf(conv.getName().split("-")[1]);   
                                    }
                                }
                            }
                        }
                        kitchen.setName("Kitchen-"+String.valueOf(maxNum+1));
                        ctx.state().addConverter(kitchen);
                        return ("Kitchen built");
                    }
                    else {
                        return ("Insufficient resources");
                    }
                    
                case "house":
                    House house = new House();
                    costs = house.getCosts();
                    
                    for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                        if (ctx.state().getResourceAmount(entry.getKey()) < entry.getValue()) {
                            valid = false;
                        }
                    }
                    if (valid) {
                        for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                            ctx.state().removeResource(entry.getKey(), entry.getValue());
                            for (Converter conv : ctx.state().getConverters()){
                                if (conv.getName().split("-")[0].equals("House")){
                                    if (maxNum < Integer.valueOf(conv.getName().split("-")[1])) {
                                        maxNum = Integer.valueOf(conv.getName().split("-")[1]);   
                                    }
                                }
                            }
                        }
                        house.setName("House-"+String.valueOf(maxNum+1));
                        ctx.state().addConverter(house);
                        return ("House built");
                    }
                    else {
                        return ("Insufficient resources");
                    }
    
                case "trade":
                case "tradeship":
                    TradeShip trade = new TradeShip();
                    costs = trade.getCosts();
                    
                    for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                        if (ctx.state().getResourceAmount(entry.getKey()) < entry.getValue()) {
                            valid = false;
                        }
                    }
                    // Checks if the consumer trying to built already exists to prevent any extra being built
                    // No name check needed, since only one of each consumer is present so the name is unique regardless
                    for (Consumer cons : ctx.state().getConsumers()){
                        if (cons.getName().equals("TradeShip")){
                            present = true;
                        }
                    }
                    if (valid && !present) {
                        for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                            ctx.state().removeResource(entry.getKey(), entry.getValue());
                        }
                        // Updating the cost to allow for the upgrades
                        trade.addCost(ResourceType.WOOD, 200);
                        trade.addCost(ResourceType.IRON, 20);
                        trade.addCost(ResourceType.GOLD, 100);
                        ctx.state().addConsumer(trade);
                        return ("Trade ship built");
                    }
                    else if (present){
                        return ("Trade ship already built");
                    }
                    else {
                        return ("Insufficient resources");
                    }
                    
                case "war":
                case "warship":
                    WarShip war = new WarShip();
                    costs = war.getCosts();
                    
                    for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                        if (ctx.state().getResourceAmount(entry.getKey()) < entry.getValue()) {
                            valid = false;
                        }
                    }
                    // Checks if the consumer trying to built already exists to prevent any extra being built
                    // No name check needed, since only one of each consumer is present so the name is unique regardless
                    for (Consumer cons : ctx.state().getConsumers()){
                        if (cons.getName().equals("WarShip")){
                            present = true;
                        }
                    }
                    if (valid && !present) {
                        for (Map.Entry<ResourceType, Integer> entry : costs.entrySet()) {
                            ctx.state().removeResource(entry.getKey(), entry.getValue());
                        }
                        // Updating the cost to allow for the upgrades
                        war.addCost(ResourceType.WOOD, 400);
                        war.addCost(ResourceType.IRON, 30);
                        war.addCost(ResourceType.GOLD, 150);
                        ctx.state().addConsumer(war);
                        return ("Warship built");
                    }
                    else if (present){
                        return ("Warship already built");
                    }
                    else {
                        return ("Insufficient resources");
                    }
            }
        }
        return ("Invalid entity");
    }

}