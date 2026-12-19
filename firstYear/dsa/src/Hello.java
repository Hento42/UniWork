import java.util.Scanner;

public class Hello {
    public static void main(String[] args) {
        Scanner inputDevice = new Scanner(System.in);

        System.out.println("Enter your age");
        int age = inputDevice.nextInt();

        System.out.println("Enter your name");
        String name = inputDevice.nextLine();

        System.out.println(name + " is " + age + " years old");
    }
}