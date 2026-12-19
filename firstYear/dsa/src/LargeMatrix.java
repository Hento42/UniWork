import java.util.Random;

public class LargeMatrix {
    static int m = 65536 / 6; // elements per array
    // static int m = 1; // elements per array
    static int n = 65536 / 6;// Number of arrays

    public static int[][] generate() {
        // Creating the instance of Random class
        Random r = new Random();

        int[][] matrix = new int[n][m];
        int[] pointers = new int[n];

        int a = r.nextInt(n);
        for (int i = 0; i < m * n; i++) {
            while (pointers[a] >= m) {
                a = r.nextInt(n);
            }
            matrix[a][pointers[a]] = i;
            pointers[a]++;
        }
        return matrix;
    }

    public static int[] sorted() {
        int[] sortedArray = new int[n * m];
        for (int i = 0; i < m * n; i++) {
            sortedArray[i] = i;
        }
        return sortedArray;
    }

    public static void main(String[] args) {
        int[] solved = sorted();
        int[][] matrix = generate();

    }
}