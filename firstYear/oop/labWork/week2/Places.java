public class Places {
    public static void main (String[] args) {

        Location uni = new Location ("University", 2.45, 100.3);

        System.out.println(uni);

        System.out.println(uni.getName());
        
        uni.setName("University of Birmingham");

        System.out.println(uni.getName());

        uni.setXCoord(42.42);
        System.out.println(uni.getYCoord());

        System.out.println(uni);

        Location accom = new Location ("Accomodation", 3.0, 4.0);

        uni.setXCoord(0.0);
        uni.setYCoord(0.0);

        double d = uni.distance(accom);

        System.out.println(d);


        Person one = new Person("Zaphod", uni);
        Person two = new Person("Bowerick", accom);

        double e = one.distanceTo(two);
        System.out.println(e);

    }
}
