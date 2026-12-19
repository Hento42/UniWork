public class User implements Subscriber {
    protected String name;
    protected MessageBoard board;

    public User(String name, MessageBoard board) {
        this.name = name;
        this.board = board;
    }

    public void post (String message) {
        this.board.setNews(message);
    }

    public void alert () {
        System.out.println("Alert for " + name);
    }

    public String getName() {
        return this.name;
    }
}