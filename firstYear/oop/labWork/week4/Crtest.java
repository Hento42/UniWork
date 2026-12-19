public class Crtest {
    public static void main (String[] args) {
        Crypto c = new Crypto("a", 100);

            c.mine(10);
            c.mine(-1);
            System.out.println(c.checkBalance());
            c.sell(10);
            c.sell(200);
            System.out.println(c.checkBalance());
            c.stake(50);
            System.out.println(c.checkBalance());
    }
}