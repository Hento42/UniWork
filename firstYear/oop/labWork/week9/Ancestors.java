import java.util.Random;

public class Ancestors {
    public static void main(String[] args) {

        Random generator = new Random();
        Population descend = new Population(10,generator);
        descend.initial();
        descend.display();

        System.out.println();

        int generations = descend.identicalAncestors(0);
        System.out.println(generations);
    }
}