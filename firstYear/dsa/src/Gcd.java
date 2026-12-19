import java.util.Scanner;

import java.util.Dictionary;
import java.util.Enumeration;
import java.util.Hashtable;

public class Gcd {

    public static void main(String[] args) {
        Scanner inputDevice = new Scanner(System.in);

        Dictionary<Integer, int[]> dict = new Hashtable<>();

        System.out.println("Enter r0");
        int r0 = inputDevice.nextInt();
        inputDevice.nextLine();
        System.out.println("Enter r1");
        int r1 = inputDevice.nextInt();
        inputDevice.nextLine();

        int[] rVals = new int[20];
        rVals[0] = r0;
        rVals[1] = r1;

        /*
        System.out.println(r0);
        System.out.println(r1);
        for (int i = 0; i < rVals.length; i++) {
            System.out.println(rVals[i]);
        } */
        int val;
        int index = -1;
        for (int ind = 2; ind < 20; ind++) {
            // System.out.println(ind);

            val = rVals[ind - 2] % rVals[ind - 1];
            if (val != 0) {
                rVals[ind] = val;

            } else {
                index = ind - 1;
                break;
            }
        }

        if (index == -1) {
            System.out.println("Error, GCD not found in 20 passes");
        } else {
            System.out.println("The GCD of " + r0 + " and " + r1 + " is: " + rVals[index]);

            int valOne = 1;

            for (int ind = index; ind > 1; ind--) {
                int[] vals = new int[4];
                //System.out.println(ind);
                //System.out.println(rVals[ind] + " " + rVals[ind-1] + " " + rVals[ind-2]);

                valOne = (rVals[ind - 2] - rVals[ind]) / rVals[ind - 1];
                //System.out.println(valOne);

                //System.out.println(rVals[ind] + " = " + rVals[ind-2] + " - " + valOne + " x " + rVals[ind-1]);
                vals[0] = rVals[ind - 2];
                vals[1] = 1;
                vals[2] = rVals[ind - 1];
                vals[3] = valOne * -1;

                /* for (int i = 0; i < vals.length; i++) {
                    System.out.println(vals[i]);
                } */
                dict.put(rVals[ind], vals);

            }

            Enumeration<Integer> k = dict.keys();
            //int size = dict.size();
            //System.out.println(size);
            int[] xAndY = new int[2];
            //System.out.println(xAndY[0] + " " + xAndY[1]);

            class LocalClass {

                int[] calcBezout(Dictionary<Integer, int[]> dict, int key, int[] rVals, int[] xAndY, int mult) {

                    if (dict.get(key)[0] == rVals[0]) {
                        xAndY[1] += (dict.get(key)[1] * mult);
                    } else if (dict.get(key)[0] == rVals[1]) {
                        xAndY[0] += (dict.get(key)[1] * mult);
                    } else {
                        //System.out.println(dict.get(key)[0]);
                        xAndY = new LocalClass().calcBezout(dict, dict.get(key)[0], rVals, xAndY, mult * dict.get(key)[1]);
                    }
                    if (dict.get(key)[2] == rVals[0]) {
                        xAndY[1] += (dict.get(key)[3] * mult);
                    } else if (dict.get(key)[2] == rVals[1]) {
                        xAndY[0] += (dict.get(key)[3] * mult);
                    } else {
                        //System.out.println(dict.get(key)[2]);
                        xAndY = new LocalClass().calcBezout(dict, dict.get(key)[2], rVals, xAndY, mult * dict.get(key)[3]);
                    }
                    return xAndY;
                }
            }

            if (dict.size() >= 1) {
                xAndY = new LocalClass().calcBezout(dict, rVals[index], rVals, xAndY, 1);
            } else {
                xAndY[0] = 1;
                xAndY[1] = -1 * valOne;
            }

            System.out.println("x = " + xAndY[0] + ", y = " + xAndY[1]);

        }

    }
}
