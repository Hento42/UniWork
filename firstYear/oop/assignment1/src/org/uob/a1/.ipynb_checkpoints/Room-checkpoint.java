package org.uob.a1;

public class Room {
    private String name;
    private String description;
    private char symbol;
    private Position position;
    private Item[] items;
    private boolean visited;
    private boolean puzzleSolved;
    private String[] moveMessages;
    private Feature[] features;
    private boolean[] adjacentRoom;

    public Room(String name, String description, char symbol, Position position) {
        this.name = name;
        this.description = description;
        this.symbol = symbol;
        this.position = position;
        this.visited = false;
        this.moveMessages = new String[4];
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public char getSymbol() {
        return this.symbol;
    }

    public Position getPosition()  {
        return this.position;
    }

    public void addItems(Item[] items) {
        this.items = items;
    }

    public Item pickupItem(Item item) {
        if (this.items != null) {
            if (this.items.length > 0) {
                boolean found = false;
                for (int i = 0; i < this.items.length; i++) {
                    if (this.items[i] == item) {
                        found = true;
                    }
                }
                Item[] newArray = new Item[this.items.length - 1];
                if (found) {
                    int count = 0;
                    for (int i = 0; i < this.items.length; i++) {
                        if (this.items[i] != item) {
                            newArray[count] = this.items[i];
                            count ++;
                        }
                    }
                    this.items = newArray;
                    return item;
                }
                else {
                    return null;
                }
            }
            else {
                return null;
            }
        }
        else {
            return null;
        }
    }

    public Item[] displayItems() {
        return this.items;
    }

    public void addItem(Item item) {
        if (this.items != null) {
            Item[] theArray = new Item[this.items.length+1];
            for (int i = 0; i < this.items.length; i++) {
                theArray[i] = this.items[i];
            }
            theArray[theArray.length-1] = item;
            this.items = theArray;
        }
        else {
            this.items = new Item[1];
            this.items[0] = item;
        }
    }

    public void placeOnMap(Map gameMap) {
        gameMap.placeRoom(this.position, this.symbol);
    }

    public boolean checkVisisted() {
        return this.visited;
    }

    public boolean checkPuzzle() {
        return this.puzzleSolved;
    }

    public void addPuzzle() {
        this.puzzleSolved = false;
    }

    public void solvePuzzle(Score theScore) {
        if (!this.puzzleSolved){
            this.puzzleSolved = true;
            theScore.solvePuzzle();
            System.out.println("Puzzle solved");
        }
    }

    public void visitRoom(Score theScore) {
        if (!this.visited){
            this.visited = true;
            theScore.visitRoom();
        }
    }

    public void addMoves(String[] messages) {
        this.moveMessages = messages;
    }

    public String getMove(String direction) {
        switch (direction) {
            case "north":
                return this.moveMessages[0];
            case "east":
                return this.moveMessages[1];
            case "south":
                return this.moveMessages[2];
            case "west":
                return this.moveMessages[3];
            default:
                return "";
        }
    }

    public void editMove (String direction, String newMessage) {
        switch (direction) {
            case "north":
                this.moveMessages[0] = newMessage;
                break;
            case "east":
                this.moveMessages[1] = newMessage;
                break;
            case "south":
                this.moveMessages[2] = newMessage;
                break;
            case "west":
                this.moveMessages[3] = newMessage;
                break;
            default:
                break;
        }
    }

    public void addFeatures(Feature[] features) {
        this.features = features;
    }

    public Feature[] displayFeatures() {
        return this.features;
    }

    public void addAdjacent(boolean[] adjArray) {
        this.adjacentRoom = adjArray;
    }

    public boolean getAdjacent(String direction) {
        switch (direction) {
            case "north":
                return adjacentRoom[0];
            case "east":
                return adjacentRoom[1];
            case "south":
                return adjacentRoom[2];
            case "west":
                return adjacentRoom[3];
            default:
                System.out.println("Invalid Direction");
                return false;
        }
    }

    public void changeAdjacent(String direction) {
        switch (direction) {
            case "north":
                adjacentRoom[0] = !adjacentRoom[0];
                break;
            case "east":
                adjacentRoom[1] = !adjacentRoom[1];
                break;
            case "south":
                adjacentRoom[2] = !adjacentRoom[2];
                break;
            case "west":
                adjacentRoom[3] = !adjacentRoom[3];
                break;
            default:
                break;
        }
    }

    public void changeDescription(String description) {
        this.description = description;
    }
}