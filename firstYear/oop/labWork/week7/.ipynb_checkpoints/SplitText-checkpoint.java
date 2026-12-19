public class SplitText {
    public static void main (String[] args) {
        String s = "543,Woolf,C";

        String[] array;
        array = s.split(",");

        for (int i = 0; i < 3; i++) {
            System.out.println(array[i]);
        }
    }
}