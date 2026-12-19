import java.util.stream.IntStream;
import java.util.ArrayList;
import java.util.stream.Stream;
import java.util.stream.Collectors;
import java.util.List;

public class Week10 {
    public static void main (String[] args) {

        boolean b = IntStream.iterate(0, x -> x+1).limit(10).anyMatch(x -> x % 3 == 0);
        System.out.println(b);

        boolean c = IntStream.iterate(0, x -> x+1).limit(100).map(x -> x * x).noneMatch(x -> x % 10 == 7);
        System.out.println(c);

        boolean d = IntStream.iterate(0, x -> x+1).peek(x -> System.out.println(x)).anyMatch(x -> x < 0);
        System.out.println(d);

        /*
        IntStream.rangeClosed(1,10).map(x -> x * 2).forEach(System.out :: println);
        System.out.println();
        IntStream.rangeClosed(1,10).map(x -> x * x).forEach(System.out :: println);
        System.out.println();
        
        IntStream.rangeClosed(0,9)
            .map(x -> x + 100)
            .filter(x -> x%2 == 0)
            .forEach(System.out :: println);
        System.out.println();

        IntStream.rangeClosed(0,19)
            .filter(x -> x%2 == 0)
            .forEach(System.out :: println);
        System.out.println();

        IntStream.rangeClosed(0,9)
            .map(x -> x * 2)
            .forEach(System.out :: println);
        

        IntStream.iterate(2,x -> x + 2).limit(10).forEach(System.out :: println);
        System.out.println();
        IntStream.iterate(0,x -> x + 1).limit(10).map(x -> x * 2).forEach(System.out :: println);
        
        System.out.println();
        IntStream.iterate(0,x -> x + 1).limit(20).filter(x -> x%2 == 0).forEach(System.out :: println);
        */
        
        /*ArrayList<String> list = new ArrayList<String> ();
        list.add("red");
        list.add("amber");
        list.add("green");*/

        //Stream<String> stream = list.stream();
        //stream.forEach(System.out::println);
        //stream.map(x -> x.toUpperCase()).forEach(System.out::println);
        //stream.map(String :: toUpperCase).forEach(System.out::println);
        //stream.filter(x -> x.length() == 5).forEach(System.out::println);
        //stream.peek(x -> System.out.println("Before: " + x))
        //    .filter(x -> x.length() == 5)
        //    .peek(x -> System.out.println("After: " + x))
        //    .forEach(System.out::println);

        /*ArrayList<String> listTwo = new ArrayList<String> ();

        stream.filter(x -> x.length() == 5)
            .forEach(x -> listTwo.add(x));

            System.out.println(listTwo);*/

        /*List<String> second = list.stream()
            .filter(x -> x.length() == 5)
            .collect(Collectors.toList());
        
        System.out.println(second);*/

    }
}