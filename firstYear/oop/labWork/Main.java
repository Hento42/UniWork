public class Main{
    public static void main(String[] args){
        System.out.println("Hello World!");
        String name = "Beeblebrox";
        System.out.println("Zaphod " + name);
        // This is a comment
        /* This is a multi-
            line comment */
        int answer;
        answer = 42;
        final String phrase = "Don't panic";
        System.out.println("The sum is " + answer + answer); // Prints 4242
        System.out.println("The sum is " + (answer + answer)); // Prints 84
        int num = answer * answer;
        System.out.println(num);
        int x = 3, y = 1, z = 4;
        System.out.println(x + y + z);
        System.out.println(x + "." + y + z);
        float a, b, c;
        a = b = c = 3.1415926535897932384626433832795028841971693993751058209749445923078164062862089986280348253421170679f;
        System.out.println(a);
        System.out.println(a + b + c);
        System.out.printf("%.20f",a);
        System.out.println("");
        double pi = 3.1415926535897932384626433832795028841971693993751058209749445923078164062862089986280348253421170679d;
        System.out.println(pi);
        System.out.printf("%.100f",pi); // The same is returned due to automatic widening casting
        System.out.println("");
        float d = 35e3f;
        double e = 12E4d;
        System.out.println(d + " " + e);
        var f = 5; // f is an int
        double myDouble = 9.78d;
        int myInt = (int) myDouble; // Manual casting: double to int
        System.out.println(myDouble); // Outputs 9.78
        System.out.println(myInt);    // Outputs 9
        System.out.println(++answer);
        System.out.println(answer);
        System.out.println(--answer);
        System.out.println(Math.max(5, 10));
        System.out.println((int)(Math.random() * 101)); // 0 to 100

        if (42 > 40) {
            System.out.println("This is an if statement");
        } // Can also be used without { } if the statement only has one line

        int time = 22;
        if (time < 10) {
          System.out.println("Good morning.");
        } else if (time < 18) {
          System.out.println("Good day.");
        } else {
          System.out.println("Good evening.");
        }

        int theTime = 20;
        String result = (theTime < 18) ? "Good day." : "Good evening.";
        System.out.println(result); 
        /* This works the same as:
        int theTime = 20;
        if (theTime < 18) {
          System.out.println("Good day.");
        } else {
          System.out.println("Good evening.");
        } */

        // Works instead of multiple if statements
        int day = 4;
        switch (day) {
          case 1:
            System.out.println("Monday");
            break;
          case 2:
            System.out.println("Tuesday");
            break;
          case 3:
            System.out.println("Wednesday");
            break;
          case 4:
            System.out.println("Thursday");
            break;
          case 5:
            System.out.println("Friday");
            break;
          case 6:
            System.out.println("Saturday");
            break;
          case 7:
            System.out.println("Sunday");
            break;
        }

        int countdown = 3;

        while (countdown > 0) {
          System.out.println(countdown);
          countdown--;    
        }

        int i = 0;
        do {
          System.out.println(i);
          i++;
        }
        while (i < 5);

        for (int j = 0; j < 5; j++) {
          System.out.println(j);
        }

    }
}