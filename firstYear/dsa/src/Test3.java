import java.util.Arrays;
import java.io.*;

public class Test3 {
    int testNo;
    int passed;

    Test3() {
        this.testNo = 0;
        this.passed = 0;
    }

    void testMatrix(int[][] matrix, int[] output) {
        this.testNo++;
        System.out.print("Test " + testNo + ": ");

        try {
            int[] out = Assignment2Heap.sortMatrix(matrix);
            if (Arrays.equals(out, output)) {
                System.out.println("Passed!");
                passed++;
            } else {
                System.out.println("Failed!");
                System.out.println(Arrays.toString(output) + " expected, but\n"
                        + Arrays.toString(out) + " given.");
            }
        } catch (Exception e) {
            System.out.println("Failed with Exception:");
            System.out.println(e);
        }
    }

    void conclude() {
        System.out.println();
        System.out.println("Passed "+this.passed+"/"+this.testNo+" tests.");
        if (this.passed == this.testNo) {
            System.out.println("WELL DONE!");
            System.out.println("Note that your code will be tested on more cases. " +
                    "You may want to add\nadditional test cases.");
        }
    }

    public static void main() {

        Test3 t = new Test3();

        int[][] J = LargeMatrix.generate();
        int[] outJ = LargeMatrix.sorted();

        long startTime = System.nanoTime();

        t.testMatrix(J, outJ);

        t.conclude();
        long endTime = System.nanoTime();

        long executionTime
                = (endTime - startTime) / 1000000;

        System.out.println(executionTime + "ms");
    }
}