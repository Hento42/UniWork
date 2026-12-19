import java.nio.file.*;
import java.io.*;

public class StudentIn {
    public static void main (String[] args) {
        Path file = Paths.get("/jupyter/work/oop/week7/student.txt");
        String s = new String();
        
        try {
            InputStream input = new BufferedInputStream(Files.newInputStream(file));
            BufferedReader reader = new BufferedReader (new InputStreamReader(input));

            s = reader.readLine();

            while (s != null) {
                String[] array;
                array = s.split(", ");
                for (int i = 0; i < 3; i++) {
                    System.out.println(array[i]);
                }
                s = reader.readLine();
            }
            reader.close();
        }
            
        catch(Exception e) {
            System.out.println("No such file");
        }
    }
}