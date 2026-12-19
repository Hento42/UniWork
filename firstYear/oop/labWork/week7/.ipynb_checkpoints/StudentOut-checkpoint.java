import java.nio.file.*;
import java.io.*;
import static java.nio.file.StandardOpenOption.*;
import java.util.Scanner;

public class StudentOut {
    public static void main (String[] args) {
        Path file = Paths.get("/jupyter/work/oop/week7/student.txt");
        Scanner inputDevice = new Scanner(System.in);
        String s;
        int id;
        String name;
        String grade;
        
        try {
            OutputStream output = new BufferedOutputStream(Files.newOutputStream(file, CREATE, TRUNCATE_EXISTING));
            BufferedWriter writer = new BufferedWriter (new OutputStreamWriter(output));
            id = inputDevice.nextInt();
            inputDevice.nextLine();

            while (id >= 0) {

                name = inputDevice.nextLine();
                grade = inputDevice.nextLine();
                s = Integer.toString(id) + ", " + name + ", " + grade;
                
                writer.write(s);
                writer.newLine();
                
                id = inputDevice.nextInt();
                inputDevice.nextLine();
            }
                
            writer.flush();
            writer.close();
        }
            
        catch(Exception e) {
            System.out.println("No such file");
        }
    }
}