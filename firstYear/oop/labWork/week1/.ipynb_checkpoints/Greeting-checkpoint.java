import java.util.Scanner;

public class Greeting {
    public static void main (String[] args) {
        Scanner inputDevice = new Scanner (System.in);

        System.out.println("Enter your first name");
        String first = inputDevice.nextLine();

        System.out.println("Enter your last name");
        String last = inputDevice.nextLine();

        System.out.println(first + " " + last);
    }
}
