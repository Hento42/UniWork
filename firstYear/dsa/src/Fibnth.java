public class Fibnth {
    public static void main (String[] args) {
        class localClass {
            static int findn(int n) {
                int x = 0;
                int y = 1;
                int next = 0;

                for (int i = 0; i < n-1; i++) {

                    next = x + y;
                    x = y;
                    y = next;
                }
                System.out.println(y);
                return String.valueOf(y).length();
            }
        }
        System.out.println(localClass.findn(16));
    }
}
