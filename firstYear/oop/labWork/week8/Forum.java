public class Forum {
    public static void main (String[] args) {
        MessageBoard board = new MessageBoard();
        User u1 = new User ("Arthur Dent", board);
        User u2 = new User ("Ford Prefect", board);
        User u3 = new User ("Zaphod Beeblebrox", board);

        Reader r = new Reader(123, board);

        Moderator admin = new Moderator("Douglas Adams", board);

        board.add(u1);
        board.add(u2);
        board.add(u3);
        board.add(r);
        board.add(admin);

        u1.post("Hitchhiker's guide to the galaxy.");
        System.out.println(board.getNews());

        admin.delete();
        admin.remove(u2);
        u3.post("President of the universe");
        admin.post("Mostly Harmless");
        System.out.println(board.getNews());
    }
}