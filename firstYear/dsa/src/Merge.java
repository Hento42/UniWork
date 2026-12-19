public class Merge {
    public static void main(String[] args) {
        int[] arOne = {1,3,4,5,6,8,9};
        int pOne = 0;
        int[] arTwo = {1,2,3,4};
        int pTwo = 0;
        int len = arOne.length+arTwo.length;
        int[] sorted = new int[len];
        int pSorted = 0;

        while (sorted[len-1] == (0)) {

            if (arOne[pOne] < arTwo[pTwo]) {
                sorted[pSorted] = arOne[pOne];
                pOne++;
            } else {
                sorted[pSorted] = arTwo[pTwo];
                pTwo++;
            }
            pSorted++;
        }
        for (int i = 0; i < sorted.length; i++) {
            System.out.print(sorted[i] + " ");
        }
    }
}
