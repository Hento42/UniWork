public class Moderator extends User {

    public Moderator(String name, MessageBoard board) {
        super(name, board);
    }

    public void delete() {
        board.setNews("no news");
    }

    public void remove(Subscriber m) {
        board.remove(m);
    }

    public void post(String news) {
        super.post(news);
        System.out.println("Moderator has just posted news");
    }

}