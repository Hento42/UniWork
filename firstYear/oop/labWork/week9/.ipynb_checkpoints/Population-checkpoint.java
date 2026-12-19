import java.util.HashSet;
import java.util.ArrayList;
import java.util.Random;

public class Population {
    private int size;
    private ArrayList<HashSet<Integer>> descend; // for "descendants"
    private Random generator;

    public Population (int size, Random generator) {
        this.size = size;
        this.descend = new ArrayList<HashSet<Integer>> ();
        this.generator = generator;

        for (int i = 0; i < size; i++) {
            HashSet<Integer> s = new HashSet<Integer> ();
            descend.add(s);
        }

        this.generator = generator;
    }

    public void initial() {
        for (int i = 0; i < size; i++) {
            int mother = generator.nextInt(size);
            int father = generator.nextInt(size);

            descend.get(mother).add(i);
            descend.get(father).add(i);
        }
    }

    public Population generation() {
        Population previous = new Population(size, generator);
        for (int i = 0; i < size; i++) {
            int mother = generator.nextInt(size);
            int father = generator.nextInt(size);

            previous.descend.get(mother).addAll(descend.get(i));
            previous.descend.get(father).addAll(descend.get(i));
        }
        return previous;
    }

    public void display() {
        for (HashSet<Integer> s: descend) {
            System.out.println(s);
        }
    }

    public int max() {
        int result = 0;

        for (int i = 0; i < size; i++) {
            int s = descend.get(i).size();
            if (s > result) {
                result = s;
            }
        }
        return result;
    }

    public Population mostRecent() {
        if (this.max() == size) {
            return this;
        }
        else {
            return this.generation().mostRecent();
        }
    }

    public int mostRecent(int count) {
        if (this.max() == size) {
            return count;
        }
        else {
            return this.generation().mostRecent(count+1);
        }
    }

    public boolean identicalAncestors() {
        boolean check = true;

        for (HashSet<Integer> s: descend) {
            if (s.size() > 0 && s.size() < this.size) {
                check = false;
            }
        }
        return check;
    }

    public int identicalAncestors(int count) {
        if (this.identicalAncestors()) {
            return count;
        }
        else {
            return this.generation().identicalAncestors(count+1);
        }
    }
}