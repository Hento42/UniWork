import java.util.Scanner;

public class StringTest {
    public static void main (String[] args) {
        Scanner inputDevice = new Scanner (System.in);
        
        System.out.println("Enter a string");
        String s = inputDevice.nextLine();

        String t = s.toLowerCase();

        System.out.println(t);

        int n = s.length();

        System.out.println(n);

        String u = s.toUpperCase();

        System.out.println(u);
    }
}
// read a string from a console and convert to lower case and print