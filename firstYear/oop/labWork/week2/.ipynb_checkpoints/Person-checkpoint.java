public class Person {
    private String name;
    private Location location;

    public Person(String name, Location location) {
        this.name = name;
        this.location = location;        
    }

    public String toString() {

        return this.name + ":" + location.toString();
        
    }

    public String getName () {
        return this.name;
    }

    public void setName (String name) {
        this.name = name;
    }

     public Location getLocation () {
        return this.location;
    }

    public void setLocation (Location location) {
        this.location = location;
    }

    public double distanceTo (Person other) {

        double dist = this.location.distance(other.getLocation());
        return dist;

    }

}
