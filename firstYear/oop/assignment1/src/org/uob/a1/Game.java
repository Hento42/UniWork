package org.uob.a1;

import java.util.Scanner; 

public class Game {  
    
    public static void main(String args[]) {

        // Game setup

        Map gameMap = new Map (10,7);
        Position playerPosition = new Position(3,2);
        Room currentRoom;
        Score playerScore = new Score(0);
        String instruction = new String();
        Scanner inputDevice = new Scanner (System.in);
        String[] instructions;
        String mainInstruction = new String();
        Inventory inventory = new Inventory();
        Room[][] gameRooms = new Room[10][7];
        boolean found = false;
        
        // Creating the items the game contains

        Item crowbar = new Item ("Crowbar", "A large metal crowbar.", true, true);
        Item key = new Item ("Key", "A large gold key.", true, false);
        Item torch = new Item ("Torch", "A large metal torch.", true, true);
        Item keyring = new Item ("Keyring", "A ring with many keys attached.", true, true);
        Item battery = new Item ("Battery", "A large battery.", true, false);
        Item brick = new Item ("Brick", "It's just a brick.", true, false);
        Item blueprints = new Item ("Blueprints", "A large blue scroll of paper with the blueprints to some strange device drawn on them.", false, false);
        Item barrelOne = new Item ("Barrel", "A very light plastic barrel.", true, true);
        Item barrelTwo = new Item ("Barrel", "A very light plastic barrel.", true, true);
        Item rope = new Item ("Rope", "A long stretch of rope.", true, true);
        Item raft = new Item ("Raft", "A raft made of two barrels tied together with rope.", true, false);
        Item wireCutters = new Item ("Cutters", "A small pair of wire cutters.", true, true);
        Item wire = new Item ("Wire", "A long piece of wire", true, false);
        Item coil = new Item ("Coil", "A coil of wire", true, false);

        Item[] gameItems = new Item[]{crowbar, key, torch, keyring, battery, brick, blueprints, barrelOne, barrelTwo, rope, raft, wireCutters, wire, coil};

        // Creating the features the game contains
        Feature cabinet = new Feature("Cabinet", "A locked filing cabinet.", "You unlock the cabinet and open the drawer.", "An unlocked filing cabinet.");
        cabinet.setContained(brick);
        cabinet.setRequired(keyring);
        Feature chair = new Feature("Chair", "A standard office chair.", "You step up onto the chair and then onto the desk.", "A useful chair to climb onto the desk.");
        Feature drawer = new Feature("Drawer", "A small drawer in the side of the desk.", "You open the drawer, and it contains a key.", "An empty drawer.");
        drawer.setContained(key);
        Feature camera = new Feature("Camera", "A battery powered camera attached to the wall, it has a small glowing red light on it.", "You hit the camera with your crowbar, and it breaks. A large battery falls out and you pick it up.", "A broken camera on the floor.");
        camera.setContained(battery);
        camera.setRequired(crowbar);
        Feature screen = new Feature("Screen", "A small monitor with flickering characters going across it.", "You smash the screen with your crowbar.", "A broken screen.");
        screen.setRequired(crowbar);
        Feature grateOne = new Feature("Grate", "A slatted metal grate.", "You break the grate with your crowbar, opening a gap into the vent.", "A gap into the air vent.");
        grateOne.setRequired(crowbar);
        grateOne.changeUsable();
        Feature grateTwo = new Feature("Grate", "A slatted metal grate.", "You break the grate with your crowbar, opening a gap out of the vent.", "A gap out of the air vent.");
        grateTwo.setRequired(crowbar);
        Feature lockedDoor = new Feature("Door", "A locked wooden door.", "You place the key in the lock and turn it. The door unlocks with a click and swings open.", "An open wooden door.");
        lockedDoor.setRequired(key);
        Feature electronicDoor = new Feature("Door", "A large, locked, electronic door. An exposed circuit sits on the wall next to it, with a large gap between two wires.", "The keys short circuit the door mechanism, and the door hisses open. Sparks fly out of the circuit.", "An open electronic door, with a faint smell of smoke.");
        electronicDoor.setRequired(coil);
        Feature water = new Feature("Water", "A large pool of water in the basement, it can't be crossed.", "You sit on the raft and push yourself off from the wall, reaching the other side.", "A large pool of water with a raft to cross it.");
        water.setRequired(raft);
        Feature fuseBox = new Feature("Fuse", "A small grey fuse box on the basement wall, there is a large gap on the left hand side of the box.", "You place the battery into the gap, and a small green light illuminates. You pull the lever attached down, and after a couple of seconds the lights flicker and switch on.", "A small grey fuse box on the basement wall.");
        fuseBox.setRequired(battery);
        Feature ropeCage = new Feature("Cage", "A small metal cage with an open top, attached to the same rope as the blueprints.", "You place the brick into the cage and it begins to descend. With a smash the box containing the blueprints breaks the glass floor and is within reach.", "A small metal cage contining a brick, which is below the floor.");
        ropeCage.setRequired(brick);
        ropeCage.setContained(blueprints);
        Feature painting = new Feature ("Painting", "A large painting of a group of scientists, hung on the wall with large hook and some metal wire.", "You cut both ends of the wire with the wire cutters, and the paiting falls to the floor. You pick up the wire.", "A large painting of a group of scientists, propped up on the floor.");
        painting.setRequired(wireCutters);
        painting.setContained(wire);
        Feature storeDoor = new Feature ("Door", "A small rectangular metal door, with a broken window in the top.", "You hook the wire through the window of the door, and turn the key that was in the other side of the lock, unlocking the door.", "A small, rectangular, open door.");
        storeDoor.setRequired(wire);

        Feature[] gameFeatures = new Feature[]{cabinet, chair, drawer, camera, screen, grateOne, grateTwo, lockedDoor, electronicDoor, water, fuseBox, ropeCage, painting, storeDoor};
            
        // Creating the rooms with the items they contain

        Room lab = new Room ("Lab", "You are in abandoned laboratory with black tiled floors and white walls. Looking around you see assorted lab equipment, some of which is broken. There is a circular metal door in the north wall, and a wooden Door to the east. At your feet is the coil of Rope you used to descend, and on one of the desks is a small pair of wire Cutters.", 'l', new Position (3,2));
        lab.addFeatures(new Feature[]{cabinet, lockedDoor});
        lab.addItems(new Item[]{rope, wireCutters});
        lab.addMoves(new String[]{"You walk towards the circular metal door and it slides open. You walk north through the door.", "The door won't open, there is a large gold lock below the handle.", "There is nowhere to walk to the south.", "There is nowhere to walk to the west."});
        lab.displayFeatures();
        lab.addAdjacent(new boolean[]{true, false, false, false});
        gameRooms[3][2] = lab;

        Room airlock = new Room ("Airlock", "You are in a long metal room with a metal circular door at the north and south end.", 'a', new Position (3,1));
        airlock.addMoves(new String[]{"The door slides open, and you walk through.", "There is nowhere to walk to the east.", "You walk back through into the lab.", "There is nowhere to walk to the west."});
        airlock.addAdjacent(new boolean[]{true, false, true, false});
        gameRooms[3][1] = airlock;
        
        Room office = new Room ("Office", "You are standing in an old office with the same walls and floor as the lab, and a computer Screen flickering with strings of random characters on the wall. In the office is a Chair pushed under the desk along the west wall, a Drawer, and a Battery powered Camera on the wall. The only door is from the way you entered, but to the west is a small air duct with a Grate over it.", 'o', new Position (3,0));
        office.addFeatures(new Feature[]{chair, drawer, camera, screen, grateOne});
        office.addMoves(new String[]{"There is nowhere to walk to the north.", "There is nowhere to walk to the east.", "You walk back through into the airlock.", "There is nowhere to walk to the west."});
        office.addAdjacent(new boolean[]{false, false, true, false});
        gameRooms[3][0] = office;
        
        Room airDuct = new Room ("Air duct", "You are crawling through a small metal air vent.", 'd', new Position(2,0));
        airDuct.addMoves(new String[]{"You come across a dead end, and have to crawl back.", "You crawl back through into the office.", "There are no vents leading south.", "You reach a closed Grate at the end of the vent."});
        airDuct.addFeatures(new Feature[]{grateTwo});
        airDuct.addAdjacent(new boolean[]{false, true, false, false});
        gameRooms[2][0] = airDuct;
        airDuct.addPuzzle();
        
        Room security = new Room ("Security Room", "You are standing in a security room, filled with swicthed off monitors. A Torch sits face down on the desk and on the wall hangs a Keyring filled with keys. To the south is a door, but it seems to be locked from the outside.", 's', new Position (1,0));
        security.addItems(new Item[]{torch, keyring});
        security.addMoves(new String[]{"There is nowhere to walk to the north.", "You crawl back into the air vent.", "The door won't open, its locked from the outside. There is no way to open it.", "There is nowhere to walk to the west."});
        security.addAdjacent(new boolean[]{false, true, false, false});
        gameRooms[1][0] = security;

        Room corridor = new Room ("Corridor", "You are in an old corridor, with open doors to the east and west, and a small rectangular metal Door to the south. ", 'c', new Position (4,2));
        corridor.addMoves(new String[]{"There is nowhere to walk to the north.", "You walk towards the open door.", "The door is locked, but the small window in the door is broken.", "You walk back through into the lab."});
        corridor.addAdjacent(new boolean[]{false, true, false, true});
        corridor.addFeatures(new Feature[]{storeDoor});
        gameRooms[4][2] = corridor;

        Room storeRoom = new Room ("Store Room", "You are in a small store room, which is empty except for one desk. You notice a Crowbar under the desk.", 'r', new Position (4,3));
        storeRoom.addMoves(new String[]{"You walk back into the corridor.", "There is nowhere to walk to the east.", "There is nowhere to walk to the south.", "There is nowhere to walk to the west."});
        storeRoom.addItem(crowbar);
        storeRoom.addAdjacent(new boolean[]{true, false, false, false});
        gameRooms[4][3] = storeRoom;
        storeRoom.addPuzzle();

        Room corridorTwo = new Room ("Corridor", "You are in an old corridor, with open doors to the east and west. A large Painting is hanging on the north wall.", 'c', new Position (5,2));
        corridorTwo.addMoves(new String[]{"There is nowhere to walk to the north.", "You walk towards the open door.", "There is nowhere to walk to the south.", "You walk back towards the lab."});
        corridorTwo.addAdjacent(new boolean[]{false, true, false, true});
        corridorTwo.addFeatures(new Feature[]{painting});
        gameRooms[5][2] = corridorTwo;

        Room corridorThree = new Room ("Corridor", "You are in an old corridor, with open doors to the east and west.", 'c', new Position (6,2));
        corridorThree.addMoves(new String[]{"There is nowhere to walk to the north.", "You walk through the open door.", "There is nowhere to walk to the south.", "You walk back towards the lab."});
        corridorThree.addAdjacent(new boolean[]{false, true, false, true});
        gameRooms[6][2] = corridorThree;

        Room waitingOne = new Room ("Waiting Room", "You are in a large waiting room, with chairs at one end and a desk at the other. In the east wall of the top of the room is a large electronic door, and in the south of the room is a small rusty iron door.", 'w', new Position (7,2));
        waitingOne.addMoves(new String[]{"You walk north, further into the waiting room.", "There is nowhere to walk to the east.", "The rusty iron door creaks open and you walk through into the dark.", "You walk back through into the corridor."});
        waitingOne.addAdjacent(new boolean[]{true, false, true, true});
        gameRooms[7][2] = waitingOne;
        
        Room waitingTwo = new Room ("Waiting Room", "You are in a large waiting room, with chairs at one end and a desk at the other. In the east wall of the top of the room is a large electronic door, and in the south of the room is a small rusty iron door.", 'w', new Position (7,1));
        waitingTwo.addMoves(new String[]{"There is nowhere to walk to the north.", "The electronic door won't budge.", "You walk back to the south of the waiting room.", "There is nowhere to walk to the west."});
        waitingTwo.addFeatures(new Feature[]{electronicDoor});
        waitingTwo.addAdjacent(new boolean[]{false, false, true, false});
        gameRooms[7][1] = waitingTwo;
        waitingTwo.addPuzzle();

        Room vault = new Room ("Vault", "A large room full of shelves. At one end of the room, beneath a glass floor you can see the blueprints you came for, and they are attached to a rope with a cage suspended in the air at the other end.", 'v', new Position (8,1));
        vault.addMoves(new String[]{"There is nowhere to walk to the north.", "There is nowhere to walk to the east.", "There is nowhere to walk to the south.", "You walk back through to the waiting room."}); 
        vault.addFeatures(new Feature[]{ropeCage});
        vault.addItem(blueprints);
        vault.addAdjacent(new boolean[]{false, false, false, true});
        gameRooms[8][1] = vault;
        vault.addPuzzle();

        Room staircase = new Room ("Staircase", "You nearly trip over something plastic and hear it bounce down some steps. The room is too dark to see anything else.", 't', new Position (7,3));
        staircase.addMoves(new String[]{"You walk back out into the waiting room.", "There is nowhere to walk to the east.", "You slowly walk down the steps, and through an opening in the wall.", "There is nowhere to walk to the west."});
        staircase.addFeatures(new Feature[]{fuseBox});        
        staircase.addItem(barrelOne);
        staircase.addAdjacent(new boolean[]{true, false, true, false});
        gameRooms[7][3] = staircase;
        staircase.addPuzzle();

        Room basement = new Room ("Basement", "The room is too dark to see anything, but you hear running water.", 'b', new Position (7,4));
        basement.addMoves(new String[]{"You walk back to the staircase.", "There is nowhere to walk to the east.", "You can't swim across the water.", "There is nowhere to walk to the west."}); 
        basement.addItem(barrelTwo);
        basement.addFeatures(new Feature[]{water});
        basement.addAdjacent(new boolean[]{true, false, false, false});
        gameRooms[7][4] = basement;
        basement.addPuzzle();
        
        Room carPark = new Room ("Underground Car Park", "You are in an abandoned car park, with flickering lights. In the distance you see a green glowing sign on the west wall.", 'p', new Position (7,5));
        carPark.addMoves(new String[]{"You walk back into the basement.", "There is nowhere to walk to the east.", "There is nowhere to walk to the south.", "You walk towards the sign and push open the fire escape door."});
        carPark.addAdjacent(new boolean[]{true, false, false, true});
        gameRooms[7][5] = carPark;

        Room exit = new Room ("Exit", "You are outside, in a busy city, at the base of some steps.", 'e', new Position (6,5));
        exit.addMoves(new String[]{"You climb the steps and walk away from the building.", "You walk back into the basement.", "You climb the steps and walk away from the building.", "You climb the steps and walk away from the building."});
        exit.addAdjacent(new boolean[]{false, true, false, false});
        gameRooms[6][5] = exit;

    
        // Playing the game

        currentRoom = lab;
        currentRoom.visitRoom(playerScore);
        currentRoom.placeOnMap(gameMap);
        System.out.println("You drop into the lab through the roof, and the rope coils at your feet as you look around.");

        while (!mainInstruction.equals("quit")) {
            System.out.print(">> ");
            instruction = inputDevice.nextLine();
            instructions = instruction.split("\\s+");
            mainInstruction = instructions[0];

            switch (instructions[0]) {
                case "quit":
                    break;
                    
                case "move":
                    if (instructions.length > 1) {
                        switch (instructions[1]) {
                            case "north":
                                System.out.println(currentRoom.getMove("north"));
                                if (currentRoom.getAdjacent(instructions[1])) {
                                    playerPosition.y --;
                                }
                                if (currentRoom == exit) {
                                    mainInstruction = "quit";
                                }
                                break;
                            case "east":
                                System.out.println(currentRoom.getMove("east"));
                                if (currentRoom.getAdjacent(instructions[1])) {
                                    playerPosition.x ++;
                                }
    
                                break;
                            case "south":
                                System.out.println(currentRoom.getMove("south"));
                                if (currentRoom.getAdjacent(instructions[1])) {
                                    playerPosition.y ++;
                                }
                                if (currentRoom == exit) {
                                    mainInstruction = "quit";
                                }    
                                break;
                            case "west":
                                System.out.println(currentRoom.getMove("west"));
                                if (currentRoom.getAdjacent(instructions[1])) {
                                    playerPosition.x --;
                                }
                                if (currentRoom == exit) {
                                    mainInstruction = "quit";
                                }
                                break;
                            default:
                                System.out.println("Invalid direction");
                        }
                            currentRoom = gameRooms[playerPosition.x][playerPosition.y];
                            currentRoom.visitRoom(playerScore);
                            currentRoom.placeOnMap(gameMap);
                    }
                    break;
                    
                case "look":
                    if (instructions.length == 1) {
                        System.out.println(currentRoom.getDescription());
                    }
                    else {
                        found = false;
                        if (inventory.hasItem(instructions[1]) != -1) {
                            System.out.println(inventory.getItem(inventory.hasItem(instructions[1])).getDescription());
                            found  = true;
                        }
                        Feature[] theFeatures = currentRoom.displayFeatures();
                        if (theFeatures != null) {
                            for (int i = 0; i < theFeatures.length; i++){
                                if (theFeatures[i].getName().equals((instructions[1]))) {
                                    found = true;
                                    System.out.println(theFeatures[i].getDescription());
                                }
                            }
                        }
                        if (!found) {
                            System.out.println("Invalid object");
                        }
                    }
                    break;
                    
                case "inventory":
                    System.out.println(inventory.displayInventory());
                    break;
                    
                case "score":
                    System.out.println(playerScore.getScore());
                    break;
                    
                case "map":
                    System.out.println(gameMap.display());
                    break;
                    
                case "help":
                    System.out.println("Available commands:");
                    System.out.println("1. quit: Quits the game.");
                    System.out.println("2. move <direction>: Moves in the direction specified.");
                    System.out.println("3. look: Prints a description of the current room.");
                    System.out.println("4. look <item>: Prints a description of an item in your inventory.");
                    System.out.println("5. look <feature>: Prints a description of a feature in your current room.");
                    System.out.println("6. inventory: Prints all the items in your inventory.");
                    System.out.println("7. score: Prints your current score.");
                    System.out.println("8. map: Displays the map of the rooms you have explored.");
                    System.out.println("9. pickup <item>: Picks up the item specified if you are able to.");
                    System.out.println("10. use <item>: Uses the item specified if it is in your inventory.");
                    System.out.println("11. use <feature>: Uses the feature specified if it is the same room and needs no special item.");                    
                    System.out.println("12. use <item> on <item/feature>: Uses the item specified on the other object specified.");
                    System.out.println("13. use <item> on <item> and <item>: Uses the item specified on the other items specified.");
                    System.out.println("Note: All item and feature key words have the first letter capitalised and are only one word.");
                    break;

                case "pickup":
                    found = false;
                    if (instructions.length > 1) {
                        for (int i = 0; i < gameItems.length; i ++) {
                            if (gameItems[i].getName().equals(instructions[1])) {
                                Item theItem = currentRoom.pickupItem(gameItems[i]);
                                if (theItem != null && theItem.isVisible()) {
                                    inventory.addItemClass(instructions[1], theItem);
                                    System.out.println("You picked up " + theItem.getName());
                                    found = true;
                                    // Puzzle 1
                                    if (theItem == crowbar) {
                                        storeRoom.solvePuzzle(playerScore);
                                    }
                                }
                            }
                        }
                    }
                    if (!found) {
                        System.out.println("Invalid command");
                    }
                    break;
                    
                case "use":
                    found = false;
                    if (instructions.length > 1) {
                        if (instructions.length == 2) {
                            if (instructions[1].equals("Torch") && !staircase.checkPuzzle()) {
                                if (currentRoom == staircase) {
                                    found = true;
                                    System.out.println("You are on a narrow staircase leading down, at the base of the steps is a plastic barrel. It must be what you heard falling down the steps. On the east wall at the base of the steps is what looks like a Fuse box.");
                                }
                                else if (currentRoom == basement) {
                                    found = true;
                                    System.out.println("You are in a flooded basement, you can't cross the water to reach the door on the other side. A plastic barrel floats in the water.");
                                }
                            }
                            else {
                                Feature[] theFeatures = currentRoom.displayFeatures();
                                if (theFeatures != null) {
                                    for (int i = 0; i < theFeatures.length; i++){
                                        if (theFeatures[i].getName().equals((instructions[1])) && theFeatures[i].getUsable()) {
                                            found = true;
                                            if (instructions[1].equals("Chair") && !theFeatures[i].getUsed()) {
                                                grateOne.changeUsable();
                                            }
                                            Item theItem = theFeatures[i].useItem(null);
                                            if (theItem != null) {
                                                inventory.addItemClass(theItem.getName(), theItem);
                                                System.out.println("You picked up: " + theItem.getName());
                                            }
                                        }
                                    }
                                }
                            }
                            if (!found) {
                                System.out.println("Invalid command");
                            }
                        }
                        else if (instructions.length == 4 && instructions[2].equals("on")) {
                            found = false;
                            Feature[] theFeatures = currentRoom.displayFeatures();
                            for (int i = 0; i < theFeatures.length; i++){
                                if (theFeatures[i].getName().equals((instructions[3])) && theFeatures[i].getUsable()) {
                                    if (inventory.hasItem(instructions[1]) != -1) {
                                        found = true;
                                        Item theItem = theFeatures[i].useItem(inventory.getItem(inventory.hasItem(instructions[1])));
                                        if (theFeatures[i] == grateOne) {
                                            office.changeAdjacent("west");
                                            office.editMove("west", "You climb up onto the chair and then the desk, and crawl into the air duct");
                                        }
                                        else if (theFeatures[i] == grateTwo) {
                                            airDuct.changeAdjacent("west");
                                            airDuct.editMove("west", "You crawl out of the air duct into the security room");
                                            // Puzzle 2
                                            airDuct.solvePuzzle(playerScore);
                                        }
                                        else if (theFeatures[i] == lockedDoor) {
                                            lab.changeAdjacent("east");
                                            lab.editMove("east", "You walk through the open door into a long corridor");
                                        }
                                        else if (theFeatures[i] == electronicDoor) {
                                            waitingTwo.changeAdjacent("east");
                                            waitingTwo.editMove("east", "You walk through the large open door into the vault");
                                            // Puzzle 3
                                            waitingTwo.solvePuzzle(playerScore);
                                        }
                                        else if (theFeatures[i] == storeDoor) {
                                            corridor.changeAdjacent("south");
                                            corridor.editMove("south", "You walk into the small store room");
                                        }
                                        else if (theFeatures[i] == water) {
                                            basement.changeAdjacent("south");
                                            basement.editMove("south", "You climb onto the raft and push yourself across the water");
                                            // Puzzle 6
                                            basement.solvePuzzle(playerScore);
                                        }
                                        else if (theFeatures[i] == ropeCage) {
                                            // Puzzle 4
                                            vault.solvePuzzle(playerScore);
                                        }
                                        else if (theFeatures[i] == fuseBox) {
                                            // Puzzle 5
                                            staircase.solvePuzzle(playerScore);
                                            staircase.changeDescription("You are on a narrow staircase leading down. On the east wall at the base of the steps is a Fuse box. There is a door at the top of the stairs in the north, and one at the foot of the stairs in the south.");
                                            basement.changeDescription("You are in a flooded basement, with a door at the south and the door to the staircase in the north.");
                                        }
                                        if (theItem != null) {
                                            inventory.addItemClass(theItem.getName(), theItem);
                                            System.out.println("You picked up: " + theItem.getName());
                                        }
                                        if (instructions[1].equals("Key")) {
                                            inventory.removeItem("Key");
                                            System.out.println("You leave the key in the door as it won't be needed again.");
                                        }
                                        else if (instructions[1].equals("Wire")) {
                                            inventory.removeItem("Wire");
                                            System.out.println("The wire snaps, so you leave it in the store room.");
                                        }
                                        else if (instructions[1].equals("Battery")) {
                                            inventory.removeItem("Battery");
                                        }
                                        else if (instructions[1].equals("Brick")) {
                                            inventory.removeItem("Brick");
                                        }
                                        else if (instructions[1].equals("Coil")) {
                                            inventory.removeItem("Coil");
                                        }
                                        else if (instructions[1].equals("Raft")) {
                                            inventory.removeItem("Raft");
                                        }
                                    }
                                }
                            }
                            if (inventory.hasItem(instructions[1]) != -1 && inventory.hasItem(instructions[3]) != -1) {
                                if (inventory.getItem(inventory.hasItem(instructions[1])).equals(wireCutters) && inventory.getItem(inventory.hasItem(instructions[3])).equals(keyring)) {
                                    found = true;
                                    inventory.removeItem("Keyring");
                                    inventory.addItemClass("Coil", coil);
                                    System.out.println("You cut the large keyring, dropping the keys, and are able to coil the wire into a large coil.");
                                }
                            }
                            if (!found) {
                                System.out.println("Invalid command");
                            }
                        }
                        else if (instructions.length == 6 && instructions[2].equals("on") && instructions[4].equals("and")) {
                            found = false;
                            if (inventory.hasItem(instructions[1]) != -1 && inventory.hasItem(instructions[3]) != -1 && inventory.hasItem(instructions[5]) != -1) {
                                if (inventory.getItem(inventory.hasItem(instructions[1])).equals(rope) && inventory.hasItemClass(barrelOne) && inventory.hasItemClass(barrelTwo)) {
                                    found = true;
                                    inventory.removeItem("Barrel");
                                    inventory.removeItem("Barrel");
                                    inventory.removeItem("Rope");
                                    inventory.addItemClass("Raft", raft);
                                    System.out.println("You tied two barrels together and made a raft");
                                }
                            }
                            if (!found) {
                                System.out.println("Invalid command");
                            }
                        }
                    }
                    break;
                    
                default:
                    System.out.println("Invalid command");
            }
        }





        System.out.println("Game Over");
        System.out.println("SCORE: " + playerScore.getScore());
        
    }
}