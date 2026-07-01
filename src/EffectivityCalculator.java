import java.util.*;

//класс для работы с массивы вынес отдельно тчоб не запутаться
public class EffectivityCalculator {

    //объяденяет массив но только по имени (разные имена не объединяет)
    public static Map<String, String> unionAll(Effectivity[] effectivities) {
        Map<String, List<Effectivity>> grouped = new HashMap<>();

        for (Effectivity eff : effectivities) {
            String key = eff.getProductName().toUpperCase();
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(eff);
        }

        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, List<Effectivity>> entry : grouped.entrySet()) {
            Effectivity merged = entry.getValue().get(0);
            for (int i = 1; i < entry.getValue().size(); i++) {
                merged = createEffectivityFromString(merged.getRangeString() + "," +
                                entry.getValue().get(i).getRangeString(),
                        entry.getKey());
            }
            result.put(entry.getKey(), merged.getRangeString());
        }
        return result;
    }

    //вычитает массив но только по имени (разные имена не объединяет)
    public static Map<String, String> subtractAll(Effectivity[] base, Effectivity[] toSubtract) {
        Map<String, List<Effectivity>> baseGrouped = groupByProduct(base);
        Map<String, List<Effectivity>> subGrouped = groupByProduct(toSubtract);

        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, List<Effectivity>> entry : baseGrouped.entrySet()) {
            Effectivity mergedBase = mergeGroup(entry.getValue());
            List<Effectivity> subList = subGrouped.get(entry.getKey());

            if (subList != null) {
                Effectivity mergedSub = mergeGroup(subList);
                String diff = mergedBase.subtract(mergedSub);
                if (!diff.isEmpty()) {
                    result.put(entry.getKey(), diff);
                }
            } else {
                result.put(entry.getKey(), mergedBase.getRangeString());
            }
        }
        return result;
    }
    //пересечение массива по имени
    public static Map<String, String> intersectAll(Effectivity[] effectivities) {
        Map<String, List<Effectivity>> grouped = groupByProduct(effectivities);

        Map<String, String> result = new HashMap<>();
        for (List<Effectivity> group : grouped.values()) {
            Effectivity merged = group.get(0);
            for (int i = 1; i < group.size(); i++) {
                String intersection = merged.intersect(group.get(i));
                merged = createEffectivityFromString(intersection, group.get(0).getProductName());
            }
            if (!merged.getRangeString().isEmpty()) {
                result.put(group.get(0).getProductName().toUpperCase(), merged.getRangeString());
            }
        }
        return result;
    }

    //входит полностью
    public static boolean isFullyContainedIn(Effectivity[] base, Effectivity[] container) {
        Map<String, List<Effectivity>> baseGrouped = groupByProduct(base);
        Map<String, List<Effectivity>> containerGrouped = groupByProduct(container);

        for (Map.Entry<String, List<Effectivity>> entry : baseGrouped.entrySet()) {
            String productName = entry.getKey();
            Effectivity mergedBase = mergeGroup(entry.getValue());

            List<Effectivity> containerList = containerGrouped.get(productName);

            if (containerList == null || containerList.isEmpty()) {
                return false;
            }

            Effectivity mergedContainer = mergeGroup(containerList);

            if (!mergedBase.isFullyContainedIn(mergedContainer)) {
                return false;
            }
        }

        return true;
    }

    // вывод полного въождения
    public static void printIsFullyContainedIn(String title, Effectivity[] base, Effectivity[] container) {
        System.out.println("\n" + title);

        if (base.length == 0) System.out.println("  (пустой массив)");
        if (container.length == 0) System.out.println("  (пустой массив)");

        boolean actualResult = EffectivityCalculator.isFullyContainedIn(base, container);
        if (actualResult) {
            System.out.println("true");
        } else {
            System.out.println("false");
        }
    }
// Частично входит
public static boolean isPartiallyOverlapping(Effectivity[] base, Effectivity[] other) {
    Map<String, List<Effectivity>> baseGrouped = groupByProduct(base);
    Map<String, List<Effectivity>> otherGrouped = groupByProduct(other);

    Set<String> allProducts = new HashSet<>();
    allProducts.addAll(baseGrouped.keySet());
    allProducts.addAll(otherGrouped.keySet());

    boolean hasIntersection = false;
    boolean baseFullyInOther = true;
    boolean otherFullyInBase = true;

    for (String product : allProducts) {
        List<Effectivity> baseList = baseGrouped.get(product);
        List<Effectivity> otherList = otherGrouped.get(product);

        if (baseList == null || otherList == null) {
            baseFullyInOther = false;
            otherFullyInBase = false;
            continue;
        }
        Effectivity mergedBase = mergeGroup(baseList);
        Effectivity mergedOther = mergeGroup(otherList);
        String intersection = mergedBase.intersect(mergedOther);

        if (!intersection.isEmpty()) {
            hasIntersection = true;
        }

        if (!mergedBase.isFullyContainedIn(mergedOther)) {
            baseFullyInOther = false;
        }
        if (!mergedOther.isFullyContainedIn(mergedBase)) {
            otherFullyInBase = false;
        }
    }
    return hasIntersection && !baseFullyInOther && !otherFullyInBase;
}
    //вывод для частичного вхождения
    public static void printIsPartiallyOverlapping(String title, Effectivity[] base, Effectivity[] other) {
        System.out.println("\n" + title );

        if (base.length == 0) System.out.println("  (пустой массив)");
        if (other.length == 0) System.out.println("  (пустой массив)");

        boolean actualResult = EffectivityCalculator.isPartiallyOverlapping(base, other);

        if (actualResult) {
            System.out.println("true");
        } else {
            System.out.println("false");
        }
    }

    // групирует массивы по имени (мапа с мапами)
    //ПРИМЕР
//    Effectivity[] arr = {
//            new Effectivity("1-3", "MC-21"),    <- эт тип e1 и т.д
//            new Effectivity("5-7", "MC-21"),
//            new Effectivity("2-4", "SSJ-100")
//    };
//    groupByProduct(arr)
//     Возвращает: {"MC-21": [e1, e2], "SSJ-100": [e3]}
    private static Map<String, List<Effectivity>> groupByProduct(Effectivity[] effectivities) {
        Map<String, List<Effectivity>> grouped = new HashMap<>();
        for (Effectivity eff : effectivities) {
            String key = eff.getProductName().toUpperCase();
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(eff);
        }
        return grouped;
    }

    //Объединяет все применяемости в одном списке в один объект
    //ПРИМЕР
//    ist<Effectivity> group = [
//            new Effectivity("1-3", "MC-21"),
//    new Effectivity("5-7", "MC-21")
//];
//    mergeGroup(group)
//    Возвращает: Effectivity("1-7", "MC-21")
    private static Effectivity mergeGroup(List<Effectivity> group) {
        Effectivity merged = group.get(0);
        for (int i = 1; i < group.size(); i++) {
            String combinedRange = merged.getRangeString() + "," + group.get(i).getRangeString();
            merged = createEffectivityFromString(combinedRange, group.get(0).getProductName());
        }
        return merged;
    }

    // Создаёт Effectivity из строки диапазона(Нейронка сделала нужно объяснение)
    private static Effectivity createEffectivityFromString(String rangeStr, String productName) {
        rangeStr = rangeStr.replaceAll("^\\[|\\]$", "").replaceAll("\\s", "");
        return new Effectivity(rangeStr, productName);
    }

    //Вывод методов для массивов
    public static void printResult(String title, Map<String, String> result) {
        System.out.println("\n"+title);
        if (result.isEmpty()) {
            System.out.println("  (пустой результат)");
        } else {
            for (Map.Entry<String, String> entry : result.entrySet()) {
                System.out.println("  " + entry.getKey() + ": " + entry.getValue());
            }
        }
    }
}