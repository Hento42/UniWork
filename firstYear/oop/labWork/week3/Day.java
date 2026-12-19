public class Day {
    private int year;
    private int month;
    private int day;

    public Day(int year, int month, int day) {
        this.year = year;
        this.month = month;
        this.day = day;
    }

    public String toString() {
        return this.day + "/" + this.month + "/" + this.year;
        
    }

    public int getYear () {
        return this.year;
    }

    public void setYear (int year) {
        this.year = year;
    }

    public int getMonth () {
        return this.month;
    }

    public void setMonth (int month) {
        this.month = month;
    }

    public int getDay () {
        return this.day;
    }

    public void setDay (int day) {
        this.day = day;
    }

    public boolean newYear() {
        return (month == 1) && (day == 1);
    }

    public boolean isCentury() {
        return (year % 100 == 0);
    }

    public boolean isLeapYear() {
        return ((this.isCentury() && (year % 400 == 0)) || (!this.isCentury() && year % 4 == 0));
    }

    public String dayOfWeek() {
        String result = "unknown";
        int century = year / 100;
        int rem = century % 4;
        int centuryItem = (3 - rem) * 2;

        
        int yearPart = year % 100;
        int x = yearPart / 12;
        int y = yearPart % 12;
        int z = y / 4;
        int yearItem = x + y + z;
        System.out.println(yearItem);

        int[] monthScore = {0, 3, 3, 6 , 1, 4, 6, 2, 5, 0, 4, 5};
        int monthItem = monthScore[month-1];
        System.out.println(monthItem);

        int dayItem = day;
        if(this.isLeapYear() && (month == 1 || month == 2)) {
            dayItem = day + 6;
        }
        System.out.println(dayItem);

        int total = (centuryItem + yearItem + monthItem + dayItem) % 7;
        System.out.println(total);

        switch (total) {
          case 0:
            System.out.println("Sunday");
                result = "Sunday";
            break;
          case 1:
            System.out.println("Monday");
            result = "Monday";
            break;
          case 2:
            System.out.println("Tuesday");
                result = "Tuesday";
            break;
          case 3:
            System.out.println("Wednesday");
                result = "Wednesday";
            break;
          case 4:
            System.out.println("Thursday");
                result = "Thursday";
            break;
          case 5:
            System.out.println("Friday");
                result = "Friday";
            break;
          case 6:
            System.out.println("Saturday");
                result = "Saturday";
            break;
        }
        
        return result;


    }
}
