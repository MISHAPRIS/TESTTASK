import java.util.*;

public class Main {
    public static void main(String[] args) {

        System.out.println("\nОбъединение массива");
        Effectivity[] arr1 = {
                new Effectivity("1-3", "MC-21"),
                new Effectivity("5-7", "MC-22"),
                new Effectivity("6", "MC-22"),
                new Effectivity("10-15", "MC-21"),
                new Effectivity("2-4", "SSJ-100"),
                new Effectivity("8,32,32,32,9643-UP", "SSJ-100"),
                new Effectivity("8-12", "SSJ-120"),
                new Effectivity("8-12", "SSJ-100")
        };

        Effectivity[] arr2 = {
//                new Effectivity("1-3", "MC-21"),
//                new Effectivity("8-12", "SSJ-100"),
//                new Effectivity("1-20", "MC-21"),
//                new Effectivity("1,5,3,2,32,15", "SSJ-100")
                  new  Effectivity("9", "SSJ-120")
        };

        System.out.println("Входные (Массив1)");
        for (Effectivity eff : arr1) {
            System.out.println("  " + eff);
        }
        System.out.println("Входные (Массив2)");
        for (Effectivity eff : arr1) {
            System.out.println("  " + eff);
        }

        EffectivityCalculator.printResult("Результат объединения", EffectivityCalculator.unionAll(arr1));

        EffectivityCalculator.printResult("Результат вычитание", EffectivityCalculator.subtractAll(arr1,arr2));

        EffectivityCalculator.printResult("Пересечение ", EffectivityCalculator.intersectAll(arr1));

        EffectivityCalculator.printIsFullyContainedIn("Полное вхождение arr2 в arr1", arr2, arr1);

        EffectivityCalculator.printIsPartiallyOverlapping("Частичное вхождение arr2 в arr1", arr2, arr1);


    }
}