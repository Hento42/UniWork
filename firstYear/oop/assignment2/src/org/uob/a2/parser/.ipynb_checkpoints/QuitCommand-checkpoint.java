package org.uob.a2.parser;

import org.uob.a2.*;
import org.uob.a2.engine.*;
import java.util.List;

public class QuitCommand extends Command {

    public QuitCommand(List<String> words) {
        super(words);
    }

    // Runs the quit command in engine to stop the while loop in Main.java and end the simulation
    public String execute(Context ctx) {
        ctx.engine().quitSim();
        return "Quit";
    }

}