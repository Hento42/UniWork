package org.uob.a2.engine;

import org.uob.a2.model.*;

import java.util.List;
import java.util.ArrayList;

import java.util.EnumMap;
import java.util.Map;

public class SimulationState {

    private List<Producer> producers;
    private List<Converter> converters;
    private List<Consumer> consumers;
    private Map<ResourceType, Integer> inventory = new EnumMap<>(ResourceType.class);
    private List<Map<ResourceType, Integer>> resourceHistory = new ArrayList<>();

    // Methods to return the entities unless the List is null, then it returns an empty list
    public List<Producer> getProducers() {
        if (producers != null) {
            return producers;
        }
        else {
            return new ArrayList<>(); 
        }
    }

    public List<Converter> getConverters() {
        if (converters != null) {
            return converters;
        }
        else {
            return new ArrayList<>(); 
        }
    }

    public List<Consumer> getConsumers() {
        if (consumers != null) {
            return consumers;
        }
        else {
            return new ArrayList<>(); 
        }
    }

    // Method to return the current simulation inventory
    public Map<ResourceType, Integer> getInventory() {
        return this.inventory;
    }

    // Method to add a resource to the the current inventory value (or create a new instance if it isn't present)
    public void addResource(ResourceType resource, int amount) {
        if (inventory.containsKey(resource)) {
            inventory.put(resource, inventory.get(resource) + amount);
        }
        else {
            inventory.put(resource, amount);            
        }
    }

    // Method to set the value of a resource to a defined value
    public void updateResource(ResourceType resource, int amount) {
        inventory.put(resource, amount);
    }

    // Method to get the current value of a resource if it is in the inventory
    public int getResourceAmount(ResourceType resource) {
        if (inventory.containsKey(resource)) {
            return inventory.get(resource);
        }
        else {
            return 0;
        }
    }

    // Removes an amount of a resource if possible
    public boolean removeResource(ResourceType resource, int amount) {
        if (inventory.get(resource) - amount >= 0) {
            inventory.put(resource, inventory.get(resource) - amount);
            return true;
        }
        else {
            return false;
        }
    }

    // Deep copies the inventory so it can be saved in history without reference declaration
    public Map<ResourceType, Integer> deepCopy (Map<ResourceType, Integer> original) {
        Map<ResourceType, Integer> deepCopy = new EnumMap<>(ResourceType.class);
        for (Map.Entry<ResourceType, Integer> entry : original.entrySet()) {
            int intCopy;
            intCopy = entry.getValue();
            deepCopy.put(entry.getKey(), intCopy);
        }
    return deepCopy;
    }

    // Method to store the current inventory state in history
    public void updateHistory() {
        resourceHistory.add(deepCopy(inventory));
    }

    // Return the current history
    public List<Map<ResourceType, Integer>> getHistory() {
        return resourceHistory;
    }

    // Method to initialise the lists so values can be added
    public void initLists() {
        producers = new ArrayList<>();
        converters = new ArrayList<>();
        consumers = new ArrayList<>();
    }

    // Methods to add entities to their corresponding lists
    public void addProducer(Producer producer) {
        producers.add(producer);
    }

    public void addConverter(Converter converter) {
        converters.add(converter);
    }

    public void addConsumer(Consumer consumer) {
        consumers.add(consumer);
    }
    
}