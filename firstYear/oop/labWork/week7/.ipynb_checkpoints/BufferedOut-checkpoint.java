import java.nio.file.*;
import java.io.*;
import static java.nio.file.StandardOpenOption.*;
import java.util.Scanner;

public class BufferedOut {
    public static void main (String[] args) {
        Path file = Paths.get("/jupyter/work/oop/week7/greeting.txt");
        Scanner inputDevice = new Scanner(System.in);
        String s = new String();
        
        try {
            OutputStream output = new BufferedOutputStream(Files.newOutputStream(file, CREATE, TRUNCATE_EXISTING));
            BufferedWriter writer = new BufferedWriter (new OutputStreamWriter(output));
            s = inputDevice.nextLine();

            while (!s.equals("QUIT")) {
                writer.write(s);
                writer.newLine();
                
                s = inputDevice.nextLine();
            }
                
            writer.flush();
            writer.close();
        }
            
        catch(Exception e) {
            System.out.println("No such file");
        }
    }
}