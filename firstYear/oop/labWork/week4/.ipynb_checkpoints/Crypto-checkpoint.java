public class Crypto {
    private String walletKey;
    private double coins;

    public Crypto (String walletKey, double openingCoins) {
        this.walletKey = walletKey;
        this.coins = openingCoins;
    }

    public void mine(double amount) {
        if (amount > 0) {
            coins += amount;
            System.out.println("Mining successful. New coins: " + coins);
        } else {
            System.out.println("Mining unsuccessful. Please enter a positive value.");
        }
    }

    public void sell(double amount) {
        if (amount > 0 && amount <= coins) {
            coins -= amount;

            System.out.println("Sale successful. New balance: " + coins);
        }
else if
 (amount > coins) {
            System.out.println("Insufficient coins. Current balance: " + coins);
        } else {
            System.out.println("Invalid sale amount. Please enter a positive value.");
        }
    }

    public double
 checkBalance() {
        return coins;
    }

    public void stake(double amount) {
        double reward = amount * 0.15
;
        coins += reward;
    }
}