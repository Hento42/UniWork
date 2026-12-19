public class Bored {
    public static void main (String[] args){

        for (int i = 1; i < 1001; i++) {
            if (i % 5 == 0 && i % 3 == 0) {
                System.out.println("Fizzbuzz");}
            else if (i % 5 == 0) {
                System.out.println("Buzz");}
            else if (i % 3 == 0) {
                System.out.println("Fizz");}
            else {
                System.out.println(i);}
        }

    }
}