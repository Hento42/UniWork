import java.util.Random;

public class Population {        
    private int size;
    private boolean[] popList;
    private double infected;
    private double recovery;
    private double transmits;
    private Random generator;


    public Population(int size, double infected, double recovery, double transmits){
        this.size = size;
        this.infected = infected;
        this.recovery = recovery;
        this.transmits = transmits;
        this.popList = new boolean[this.size];
        this.generator = new Random();

        for (int i = 0; i < size; i++){
            double r = generator.nextDouble();
            popList[i] = (generator.nextDouble() < this.infected);
        }
    }

    public int getInfections(){
        int count = 0;
        for (int i = 0; i < size; i++){
            if (popList[i]){
                count ++;
            }
        }
        return count;
    }

    public String toString() {
        return this.getInfections() + " people infected";
    }

    public void update(){
        boolean[] newPop = new boolean[size];
        
        for (int i = 0; i < size; i++){
        if (popList[i]){
            newPop[i] = (generator.nextDouble() >= this.recovery);
            }
        else {
            newPop[i] = popList[i];
            }
        }
        popList = newPop;
    }
}