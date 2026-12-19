import java.time.Period;
import java.util.Scanner;

public class ParseTest {
    public static void main (String[] args) {
        Scanner inputDevice = new Scanner (System.in);
        
        System.out.println("Enter the years");
        String years = inputDevice.nextLine();
        
        System.out.println("Enter the months");
        String months = inputDevice.nextLine();
        
        System.out.println("Enter the days");
        String days = inputDevice.nextLine();

        String time = "P" + years + "Y" + months + "M" + days + "D";

        /* Converting strings into period value
            using parse method */

        Period p = Period.parse(time);
        System.out.println("The time is: ");

        System.out.println(p.getYears() + " Years\n"
                           + p.getMonths() + " Months\n"
                           + p.getDays() + " Days\n");

        System.out.println(p);
        
    }
}