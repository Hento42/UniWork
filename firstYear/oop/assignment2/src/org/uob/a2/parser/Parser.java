package org.uob.a2.parser;

import org.uob.a2.*;

import java.util.List;
import java.util.Arrays;


public class Parser {

    public Parser() {
        
    }

    
    public Command parse(String command) {

        // Cleans the input given to parser and then switches it to identify which of the commands was run through parser
        // Allows for the use of both long form and short form commands
        String[] commandArray = command.trim().split("\\s+");
        String keyword = commandArray[0];
        List<String> commList = (Arrays.asList(commandArray));

        switch (keyword.toLowerCase()) {
            case "build":
            case "b":
                return new BuildCommand(commList);
            case "info":
            case "i":
                return new InfoCommand(commList);
            case "graph":
            case "g":
                return new GraphCommand(commList);
            case "save":
            case "s":
                return new SaveCommand(commList);
            case "load":
            case "l":
                return new LoadCommand(commList);
            case "tick":
            case "t":
            case "":
                return new TickCommand(commList);    
            case "help":
                return new HelpCommand(commList);
            case "sail":
                return new SailCommand(commList);
            case "cheat":
                return new CheatCommand(commList);
            case "quit":
                return new QuitCommand(commList);
            case "upgrade":
            case "u":
                return new UpgradeCommand(commList);
            default:
                return new InvalidCommand(commList);
        }
    }
}