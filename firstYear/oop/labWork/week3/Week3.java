import java.util.Scanner;

public class Week3 {
    public static void main (String[] args) {

        Scanner inputDevice = new Scanner (System.in);

        System.out.println("Enter an integer");
        int num = inputDevice.nextInt();
        inputDevice.nextLine();

        System.out.println(num);


        if (num > 0) {
            System.out.println(num + " is greater than 0");
        }
        else {
            System.out.println(num + " is not greater than 0");
        }


        boolean isEven = (num % 2 == 0);
        System.out.println(num + " is even: " + isEven);

        if (num > 0 && isEven) {
            System.out.println(num + " is positive and even");
        }

        if (num > 0 || isEven) {
            System.out.println(num + " is positive or even");
        }

        Day day = new Day(2024,10,13);
        System.out.println(day);
        System.out.println("Is new year: " + day.newYear());
        System.out.println("Is century: " + day.isCentury());
        System.out.println("Is leap year: " + day.isLeapYear());
        System.out.println("Day of week: " + day.dayOfWeek());

        Day dayTwo = new Day(2000,1,1);
        System.out.println(dayTwo);
        System.out.println("Is new year: " + dayTwo.newYear());
        System.out.println("Is century: " + dayTwo.isCentury());
        System.out.println("Is leap year: " + dayTwo.isLeapYear());
        System.out.println("Day of week: " + dayTwo.dayOfWeek());

        Day dayThree = new Day(1900,1,1);
        System.out.println(dayThree);
        System.out.println("Is new year: " + dayThree.newYear());
        System.out.println("Is century: " + dayThree.isCentury());
        System.out.println("Is leap year: " + dayThree.isLeapYear());
        System.out.println("Day of week: " + dayThree.dayOfWeek());

        Day dayFour = new Day(2025,10,13);
        System.out.println(dayFour);
        System.out.println("Is new year: " + dayFour.newYear());
        System.out.println("Is century: " + dayFour.isCentury());
        System.out.println("Is leap year: " + dayFour.isLeapYear());
        System.out.println("Day of week: " + dayFour.dayOfWeek());
        

    }
}