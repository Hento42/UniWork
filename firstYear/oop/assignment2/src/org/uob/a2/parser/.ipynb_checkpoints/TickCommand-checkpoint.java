package org.uob.a2.parser;

import org.uob.a2.*;
import org.uob.a2.engine.*;
import java.util.List;

public class TickCommand extends Command {

    public TickCommand(List<String> words) {
        super(words);
    }

    public String execute(Context ctx) {

        // Iterates through all the entities and ticks them each time tick is run
        for (Producer prod : ctx.state().getProducers()){
            prod.tick(ctx);
        }

        for (Converter conv : ctx.state().getConverters()){
            conv.tick(ctx);
        }

        for (Consumer cons : ctx.state().getConsumers()){
            cons.tick(ctx);
        }
        return ctx.engine().nextTick();
    }

}