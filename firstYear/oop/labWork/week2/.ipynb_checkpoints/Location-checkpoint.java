public class Location {
    private String name;
    private double xcoord;
    private double ycoord;

    /* Constructor */
    public Location(String name, double xcoord, double ycoord) {
        this.name = name;
        this.xcoord = xcoord;
        this.ycoord = ycoord;
        
    }

    public String toString() {

        return this.name + "(" + this.xcoord + ", " + this.ycoord + ")";
        
    }

    public String getName () {
        return this.name;
    }

    public void setName (String name) {
        this.name = name;
    }

     public double getXCoord () {
        return this.xcoord;
    }

    public void setXCoord (double xcoord) {
        this.xcoord = xcoord;
    }

    public double getYCoord () {
        return this.ycoord;
    }

    public void setYCoord (double ycoord) {
        this.ycoord = ycoord;
    }

    public void moveTo(double xcoord, double ycoord) {
        /*this.xcoord = xcoord;
        this.ycoord = ycoord;*/

        this.setXCoord(xcoord);
        this.setYCoord(ycoord);
    }

    public double distance (Location other) {

        double xVal = this.xcoord - other.getXCoord();
        double yVal = this.ycoord - other.getYCoord();

        double dist = Math.sqrt((xVal * xVal) + (yVal * yVal));

        return dist;
        
    }
}

// Need void for all methods that don't return anything, except constructors