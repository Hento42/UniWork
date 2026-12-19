package org.uob.a2.parser;

import org.uob.a2.*;
import org.uob.a2.engine.*;
import java.util.List;

public class InvalidCommand extends Command {

    public InvalidCommand(List<String> words) {
        super(words);
    }

    public String execute(Context ctx) {
        // For any command not in the Parser switch returns an error message
        return ("Invalid command");
    }

}