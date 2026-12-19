import java.util.Random;

public class Chromosome{
    private int size;
    private boolean[] gene;
    private Random generator;


    public Chromosome(int size, Random generator){
        this.size = size;
        this.generator = generator;

        this.gene = new boolean[this.size];
        for (int i = 0; i < this.size; i++){
            //this.gene[i] = (this.generator.nextDouble() < 0.5);
            this.gene[i] = this.generator.nextBoolean();
        }
    }

    public String toString() {
        String theString = "";
        for (int i = 0; i < this.size; i++){
            if (this.gene[i]){
                theString += "1";
            }
            else{
                theString += "0";
            }
        }
        return theString;
    }

    public void mutate() {
        int index = generator.nextInt(size);
        gene[index] = !gene[index];
    }

    public Chromosome copy(){
        Chromosome geneCopy = new Chromosome(this.size, this.generator);
        for (int i = 0; i < this.size; i++){
            geneCopy.gene[i] = (this.gene[i]) ? true : false ;
        }
        return geneCopy;
    }

    public int fitness(){
        int count = 0;
        for (int i = 0; i < this.size; i++){
            if (this.gene[i]){
                count += 1;
            }
        }
        return count;
    }

    public int leadingOnes(){
        int count = 0;
        while (count < this.size && this.gene[count]){
                count ++;
            }
        return count;
    }

    public void mutate(double p) {
        for (int i = 0; i < this.size; i++){
            if (generator.nextDouble() < p){
                this.gene[i] = !this.gene[i];
            }
        }
    }

    public int gap(){
        int count = 0;
        for(int i = 0; i < size; i++){
            if(gene[i]) {count++;}
        }

        if (count == size - 1) {
            count = 0;
        }
        return count;
    }
}