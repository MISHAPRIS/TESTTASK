package test_task;

import java.util.*;


public class EffectivityCalculator {

    public static Map<String, String> unionAll(Effectivity[] effectivities) {
        Map<String, List<Effectivity>> grouped = groupByProduct(effectivities);
        Map<String, String> result = new HashMap<>();

        for (Map.Entry<String, List<Effectivity>> entry : grouped.entrySet()) {
            Effectivity merged = mergeGroup(entry.getValue());
            result.put(entry.getKey(), merged.getRangeString());
        }
        return result;
    }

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

    public static boolean isFullyContainedIn(Effectivity[] base, Effectivity[] container) {
        Map<String, Effectivity> mergedBase = mergeAll(base);
        Map<String, Effectivity> mergedContainer = mergeAll(container);

        for (Map.Entry<String, Effectivity> entry : mergedBase.entrySet()) {
            String productName = entry.getKey();
            Effectivity baseEff = entry.getValue();
            Effectivity containerEff = mergedContainer.get(productName);
            if (containerEff == null || !baseEff.isFullyContainedIn(containerEff)) {
                return false;
            }
        }
        return true;
    }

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

    private static Map<String, List<Effectivity>> groupByProduct(Effectivity[] effectivities) {
        Map<String, List<Effectivity>> grouped = new HashMap<>();
        for (Effectivity eff : effectivities) {
            String key = eff.getProductName().toUpperCase();
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(eff);
        }
        return grouped;
    }

    private static Effectivity mergeGroup(List<Effectivity> group) {

        Effectivity current = group.get(0);
        for (int i = 1; i < group.size(); i++) {
            Effectivity next = group.get(i);
            String mergedRangeString = current.union(next);
            current = new Effectivity(mergedRangeString, current.getProductName());
        }

        return current;
    }

    public static Map<String, Effectivity> mergeAll(Effectivity[] effectivities) {
        Map<String, List<Effectivity>> grouped = groupByProduct(effectivities);
        Map<String, Effectivity> result = new HashMap<>();

        for (Map.Entry<String, List<Effectivity>> entry : grouped.entrySet()) {
            result.put(entry.getKey(), mergeGroup(entry.getValue()));
        }

        return result;
    }

    private static Effectivity createEffectivityFromString(String rangeStr, String productName) {
        rangeStr = rangeStr.replaceAll("^\\[|\\]$", "").replaceAll("\\s", "");
        return new Effectivity(rangeStr, productName);
    }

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