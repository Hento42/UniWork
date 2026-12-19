package org.uob.a2.parser;

import org.uob.a2.*;
import org.uob.a2.engine.*;
import java.util.List;

public class LoadCommand extends Command {

    public LoadCommand(List<String> words) {
        super(words);
    }

    // When the load command is executed, it checks a filename is present and if it is runs the load command in engine, passing the filename
    public String execute(Context ctx) {
        if (words.size() >= 2) {
            return ctx.engine().load(this.words.get(1));
        }
        else {
            return "No filename entered";
        }
    }

}