import java.util.Random;

public class Week4 {
    public static void main (String[] args) {
        
        int data[] = new int[100];
        
        for (int i = 0; i < 100; i++) {
            Population p = new Population(100, 0.2, 0.3, 0.25);
            System.out.println(p);
    
            int count = 0;
            while (count < 200 && p.getInfections() > 0) {
                count ++;
                p.update();
            }
        data[i] = count;
        }

        double total = 0.0;
        for (int i = 0; i <100; i++) {
            total += data[i];
        }
        double average = total/100;
        System.out.println("Average time for infection to disappear is " + average);
        
        

        /*int count = 0;
        while (count < 200 && p.getInfections() > 0) {
            count ++;
            p.update();
        }
        if (count == 200) {
            System.out.println("Infection still present");
        }
        else {
            System.out.println("Infection disappeared after " + count + " iterations");
        }*/
        //System.out.println(p);
        
        /*
        Random generator = new Random ();
        double r = generator.nextDouble();

        int count = 0;
        boolean[] data = new boolean[100];

        for (int i = 0; i < 100; i++) {
            if (r < 0.25) {
                count ++;
                data[i] = true;
            }
            else{
                data[i] = false;
            }
            r = generator.nextDouble();
        }
        System.out.println("There were " + count + " successes");
        System.out.println(data);
        
        for (int i = 0; i < 100; i++) {
            if (i < 99){
            System.out.print(data[i] + ", ");
            }
            else {
                System.out.println(data[i]);
            }
        }
        
        
        Random generator = new Random ();
        double r = generator.nextDouble();
if (r < 0.25)
                {
                    count ++;
                }
                r = generator.nextDouble();
        int count = 0;

        for (int i = 0; i < 100; i++)
            {
                
            }
        System.out.println(count);

        
        
        Random generator = new Random ();
        double r = generator.nextDouble();

        int count = 0;

        while (r >= 0.25) {
            count ++;
            System.out.println("failure");
            r = generator.nextDouble();
        }
        System.out.println(count);
        
        
        Random generator = new Random ();
        double r = generator.nextDouble();

        if (r < 0.25){
            System.out.println("success");
        }
        else {
            System.out.println("failure");
        }

        
        
        Random generator = new Random();

        double r = generator.nextDouble();
        System.out.println(r); */
    }
}