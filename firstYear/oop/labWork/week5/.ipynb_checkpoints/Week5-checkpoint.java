import java.util.Random;

public class Week5{
    public static void main(String[] args){
        Random generator = new Random();

        /*
        Chromosome x = new Chromosome(10, generator);
        Chromosome y = x.copy();
        System.out.println(x);

        x.mutate();
        System.out.println(x);
        System.out.println(y);
        System.out.println(x.fitness());
        */
        /*
        Chromosome x = new Chromosome(10, generator);
        System.out.println(x); System.out.println(x.fitness());

        for (int i = 0; i < 100; i++){
            Chromosome y = x.copy();
            y.mutate();
            if (y.fitness() > x.fitness()){
                x = y.copy();
            }
        }
        System.out.println(x); System.out.println(x.fitness());
        */

        Chromosome x = new Chromosome(10, generator);
        System.out.println(x); 
        System.out.println(x.fitness());
        System.out.println(x.leadingOnes());
        int length = 10;
        int count = 0;
        while (count < 1000 && x.fitness() < length){
            count ++;
            Chromosome y = x.copy();
            y.mutate();
            if (y.fitness() > x.fitness()){
                x = y.copy();
            }
        }
        System.out.println(x); 
        System.out.println(x.fitness());
        System.out.println(count);
        
        System.out.println(x.leadingOnes());
    }
}