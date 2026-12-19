public class Assignment2{

    static int[] merge(int[] a1, int[] a2) {
        if (a2 != null) {
            int l1 = a1.length;
            int l2 = a2.length;
            int[] merged = new int[l1 + l2];
            int i = 0, j = 0;

            while (i < l1 && j < l2) {
                merged[i + j] = (a1[i] <= a2[j]) ? a1[i++] : a2[j++];
            }

            while (i < l1) {
                merged[i + j] = a1[i++];
            }
            while (j < l2) {
                merged[i + j] = a2[j++];
            }
            return merged;
        }
        else {
            return a1;
        }
    }

    public static int[] sortMatrix(int[][] matrix) {
        //System.out.println(matrix.length);
        int[][] newMatrix;
        if (matrix.length % 2 == 0) {
            newMatrix = new int[matrix.length / 2][];
        }
        else {
            newMatrix = new int[matrix.length / 2 + 1][];
        }


        if (matrix.length == 1) {
            return matrix[0];
        }
        else {
            int count = 0;

            for (int i = 0; i < matrix.length; i+=2) {

                if (i + 1 < matrix.length) {
                    newMatrix[count] = Assignment2.merge(matrix[i], matrix[i + 1]);
                    /*
                    for (int j : newMatrix[count]) {
                        System.out.print(j + ", ");
                    }
                    System.out.println();*/
                }

                else {
                    newMatrix[count] = matrix[i];
                }

                /*for (int j : newMatrix[count]) {
                    System.out.print(j + ", ");
                }
                System.out.println();*/

                count ++;
            }
        }

        return sortMatrix(newMatrix);
    }

}
