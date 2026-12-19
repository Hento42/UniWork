import java.util.Scanner;

public class HowOld {
    public static void main (String[] args) {
        Scanner inputDevice = new Scanner (System.in);

        System.out.println("Enter your age");
        int age = inputDevice.nextInt();
        inputDevice.nextLine();

        System.out.println("Enter your name");
        String name = inputDevice.nextLine();

        System.out.println("Enter a number");
        int years = inputDevice.nextInt();
        inputDevice.nextLine();

        int newAge = age + years;

        System.out.println("In " + years + " years time, " + name + " will be " + newAge + " years old");
    }
}
