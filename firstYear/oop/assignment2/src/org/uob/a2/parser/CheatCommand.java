package org.uob.a2.parser;

import org.uob.a2.*;
import org.uob.a2.engine.*;
import java.util.List;

import org.uob.a2.model.ResourceType;


public class CheatCommand extends Command {

    public CheatCommand(List<String> words) {
        super(words);
    }

    public String execute(Context ctx) {
        for (ResourceType type : ResourceType.values()) {
            ctx.state().addResource(type, 10000);
        }
        return ("Cheat command run");
    }

}