import java.util.*;

public class Main {
    public static void main(String[] args) {

        System.out.println("Входные(одинаковое название)");
        Effectivity e1 = new Effectivity("1,2,4-UP", "MC-21");
        System.out.println("e1: " + e1);

        System.out.println("\nНормализация");
        Effectivity k = new Effectivity("1,7,232,232,431,5-9,10,25-UP", "MC-21");
        System.out.println("1,7,232,232,431,5-9,10,25-UP → " + k);

        System.out.println("\nОбъединение (одинаковое название) ");
        Effectivity a = new Effectivity("178,213,213,232, 12321-UP", "MC-21");
        Effectivity b = new Effectivity("2-13", "MC-21");
        String union = a.union(b);
        System.out.println(a.getProductName() + ": " + a + " + " + b + " = " + union);

        System.out.println("\nВычитание (одинаковое название)");
        Effectivity c = new Effectivity("1-10,2321-UP", "MC-21");
        Effectivity d = new Effectivity("3-7,23431", "MC-21");
        String diff = c.subtract(d);
        System.out.println(c.getProductName() + ": " + c + " - " + d + " = " + diff);

        System.out.println("\nПересечение (одинаковое название)");
        Effectivity e = new Effectivity("232,1-10", "MC-21");
        Effectivity f = new Effectivity("1,7,232,431,5-9,10,25-UP", "MC-21");
        String inter = e.intersect(f);
        System.out.println(e.getProductName() + ": " + e + " & " + f + " = " + inter);

        System.out.println("\nПолное вхождение (одинаковое название)");
        Effectivity g = new Effectivity("3-5", "MC-21");
        Effectivity h = new Effectivity("1-10", "MC-21");
        System.out.println(g + " полностью в " + h + "? " + g.isFullyContainedIn(h));
        System.out.println(h + " полностью в " + g + "? " + h.isFullyContainedIn(g));

        System.out.println("\nЧастичное вхождение (одинаковое название)");
        Effectivity i = new Effectivity("1-5", "MC-21");
        Effectivity j = new Effectivity("5-8", "MC-21");
        System.out.println(i + " частично в " + j + "? " + i.isPartiallyOverlapping(j));



        System.out.println("\nОбъединения разные имена изделия ");
        Effectivity m1 = new Effectivity("1-5", "MC-21");
        Effectivity m2 = new Effectivity("3-8", "SSJ-100");
        System.out.println(m1.union(m2));
        System.out.println("\nВычитание разные имена изделия ");
        System.out.println(m1.subtract(m2));
        System.out.println("\nПересечение разные имена изделия ");
        System.out.println(m1.intersect(m2));
        System.out.println("\nПолное вхождение разные имена изделия ");
        System.out.println(m1.isFullyContainedIn(m2));
        System.out.println("\nЧастичное вхождение разные имена изделия ");
        System.out.println(m1.isPartiallyOverlapping(m2));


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
                  new  Effectivity("4", "SSJ-120")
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