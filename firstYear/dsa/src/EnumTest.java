import java.util.List;
import java.util.ArrayList;

import java.util.EnumMap;
import java.util.Map;


public class EnumTest {
    public static void main(String[] args) {
        enum Var
        {TEST, ENUM, HELP}
        Map<Var, Integer> inventory = new EnumMap<>(Var.class);
        List<Map<Var, Integer>> resourceHistory = new ArrayList<>();

        inventory.put(Var.TEST, 12);
        inventory.put(Var.ENUM, 10);
        System.out.println(inventory.get(Var.TEST));
        inventory.put(Var.TEST, 100);
        System.out.println(inventory.get(Var.TEST));
        System.out.println(inventory);
        resourceHistory.add(inventory);
        resourceHistory.add(inventory);
        System.out.println(resourceHistory);
        System.out.println(resourceHistory.size());
        System.out.println(inventory.containsKey(Var.TEST));
        System.out.println(resourceHistory.get(1));


        List<String> producers;
        //producers.add("Test");
    }
}
