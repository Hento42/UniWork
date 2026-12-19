package org.uob.a2.parser;

import org.uob.a2.*;
import org.uob.a2.engine.*;
import java.util.List;

import java.nio.file.*;
import java.io.*;
import static java.nio.file.StandardOpenOption.*;

public class SaveCommand extends Command {

    public SaveCommand(List<String> words) {
        super(words);
    }

    // When the save command is executed, it checks a filename is present and if it is runs the save command in engine, passing the filename
    public String execute(Context ctx) {
        if (words.size() >= 2) {
            return ctx.engine().save(this.words.get(1));
        }
        else {
            return "No filename entered";
        }
    }
}