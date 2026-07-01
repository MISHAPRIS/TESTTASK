package test_task;

import java.util.*;

public class Effectivity{

    private String productName;
    private List<int[]> intervals;

    public Effectivity(String rangeStr, String productName) {
        this.productName = productName.trim();
        this.intervals = normalize(parseRange(rangeStr.trim().toUpperCase()));
        if (!isValid()) {
            throw new IllegalArgumentException("Неправильный диапазон: " + rangeStr);
        }
    }

    private List<int[]> parseRange(String str) {
        List<int[]> result = new ArrayList<>();
        if (str.isEmpty()) return result;

        String[] parts = str.split(",");
        for (String part : parts) {
            part = part.trim();
            if (part.isEmpty()) continue;

            if (part.contains("-UP")) {
                int start = Integer.parseInt(part.replace("-UP", "").trim());
                result.add(new int[]{start, Integer.MAX_VALUE});
            } else if (part.contains("-")) {
                String[] bounds = part.split("-");
                int start = Integer.parseInt(bounds[0].trim());
                int end = Integer.parseInt(bounds[1].trim());
                if (start > end) throw new IllegalArgumentException("Неправильный диапазон: " + part);
                result.add(new int[]{start, end});
            } else {
                int val = Integer.parseInt(part.trim());
                result.add(new int[]{val, val});
            }
        }
        return result;
    }

    private List<int[]> normalize(List<int[]> intervalsList) {
        if (intervalsList == null || intervalsList.isEmpty()) {
            return new ArrayList<>();
        }

        intervalsList.sort((a, b) -> Integer.compare(a[0], b[0]));

        List<int[]> merged = new ArrayList<>();
        int[] current = intervalsList.get(0).clone();

        for (int i = 1; i < intervalsList.size(); i++) {
            int[] next = intervalsList.get(i);

            boolean overlaps;
            if (current[1] == Integer.MAX_VALUE) {
                overlaps = true;
            } else {
                overlaps = (next[0] <= current[1] + 1);
            }

            if (overlaps) {
                if (next[1] == Integer.MAX_VALUE) {
                    current[1] = Integer.MAX_VALUE;
                } else {
                    current[1] = Math.max(current[1], next[1]);
                }
            } else {
                merged.add(current.clone());
                current = next.clone();
            }
        }

        merged.add(current);
        return merged;
    }

    private String intervalsToString(List<int[]> intervalsList) {
        if (intervalsList.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < intervalsList.size(); i++) {
            int[] interval = intervalsList.get(i);
            if (i > 0) sb.append(",");
            if (interval[0] == interval[1]) {
                sb.append(interval[0]);
            } else if (interval[1] == Integer.MAX_VALUE) {
                sb.append(interval[0]).append("-UP");
            } else {
                sb.append(interval[0]).append("-").append(interval[1]);
            }
        }
        return sb.toString();
    }

    public String getProductName() {
        return productName;
    }

    public boolean isValid() {
        for (int[] interval : intervals) {
            if (interval[0] < 1) return false;
            if (interval[0] > interval[1]) return false;
        }
        return true;
    }

    @Override
    public String toString() {
        if (intervals.isEmpty()) return "(" + productName+ ")";
        return intervalsToString(this.intervals) + "(" + productName + ")";
    }
    public String union(Effectivity other) {
        if (!this.productName.equalsIgnoreCase(other.productName)) {
            throw new IllegalArgumentException(" Ошибка: Нельзя объединить применяемости разных изделий: " +
                    this.productName + " и " + other.productName);
        }
        List<int[]> combined = new ArrayList<>(this.intervals);
        combined.addAll(other.intervals);
        List<int[]> merged = normalize(combined);
        return intervalsToString(merged);
    }


    public String subtract(Effectivity other) {
        if (!this.productName.equalsIgnoreCase(other.productName)) {
            throw new IllegalArgumentException(" Ошибка: Нельзя вычитать применяемости разных изделий: " +
                    this.productName + " и " + other.productName);
        }
        List<int[]> result = new ArrayList<>();
        for (int[] a : this.intervals) {
            List<int[]> remaining = new ArrayList<>();
            remaining.add(a.clone());

            for (int[] b : other.intervals) {
                List<int[]> newRemaining = new ArrayList<>();
                for (int[] r : remaining) {
                    if (b[1] < r[0] || b[0] > r[1]) {
                        newRemaining.add(r.clone());
                    } else {
                        if (r[0] < b[0]) {
                            newRemaining.add(new int[]{r[0], b[0] - 1});
                        }
                        if (r[1] > b[1]) {
                            newRemaining.add(new int[]{b[1] + 1, r[1]});
                        }
                    }
                }
                remaining = newRemaining;
            }
            result.addAll(remaining);
        }

        List<int[]> merged = normalize(result);

        return intervalsToString(merged);
    }


    public String intersect(Effectivity other) {
        if (!this.productName.equalsIgnoreCase(other.productName)) {
            throw  new IllegalArgumentException(" Ошибка: Нельзя найти пересечение применяемости разных изделий: " +
                    this.productName + " и " + other.productName);
        }
        List<int[]> result = new ArrayList<>();
        for (int[] a : this.intervals) {
            for (int[] b : other.intervals) {
                int start = Math.max(a[0], b[0]);
                int end = Math.min(a[1], b[1]);
                if (start <= end) {
                    result.add(new int[]{start, end});
                }
            }
        }

        List<int[]> merged = normalize(result);

        return intervalsToString(merged);
    }


    public boolean isFullyContainedIn(Effectivity other) {
        if (!this.productName.equalsIgnoreCase(other.productName)) {
            throw new IllegalArgumentException(" Ошибка: Нельзя найти полное вхождение применяемости разных изделий: " +
                    this.productName + " и " + other.productName);
        }
        for (int[] a : this.intervals) {
            boolean found = false;
            for (int[] b : other.intervals) {
                if (a[0] >= b[0] && a[1] <= b[1]) {
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
    }


    public String getRangeString() {
        return intervalsToString(this.intervals);
    }


    public boolean isPartiallyOverlapping(Effectivity other) {
        if (!this.productName.equalsIgnoreCase(other.productName)){
            throw new IllegalArgumentException(" Ошибка: Нельзя найти пересечение применяемости разных изделий: " +
                    this.productName + " и " + other.productName);
        }
        String intersection = this.intersect(other);
        if (intersection.isEmpty()) return false;
        return !this.isFullyContainedIn(other) && !other.isFullyContainedIn(this);
    }

}