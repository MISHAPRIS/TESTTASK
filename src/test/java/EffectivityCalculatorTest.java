import org.junit.jupiter.api.Test;
import test_task.Effectivity;
import test_task.EffectivityCalculator;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EffectivityCalculatorTest {

    @Test
    void EffectivityCalculator() {
        Effectivity e = new Effectivity("1-5", "MC-21");
        assertEquals("1-5(MC-21)", e.toString());
        assertEquals("MC-21", e.getProductName());




    }
    @Test
    void unionAll() {
        Effectivity[] arr = {
                new Effectivity("1-3", "MC-21"),
                new Effectivity("5-7", "MC-21"),
                new Effectivity("10-15", "MC-21")
        };

        Effectivity[] arr1 = {
                new Effectivity("1-3", "MC-21"),
                new Effectivity("5-7", "MC-21"),
                new Effectivity("2-4", "SSJ-100"),
                new Effectivity("8-12", "SSJ-100")
        };

        Effectivity[] arr3 = {};

        Effectivity[] arr4 = {
                new Effectivity("1-5", "MC-21"),
                new Effectivity("3-10", "MC-21")
        };

        Effectivity[] arr5 = {
                new Effectivity("1-5", "MC-21"),
                new Effectivity("10-UP", "MC-21")
        };

        Map<String, String> result = EffectivityCalculator.unionAll(arr);

        assertEquals(1, result.size());
        assertEquals("1-3,5-7,10-15", result.get("MC-21"));

        result = EffectivityCalculator.unionAll(arr1);
        assertEquals(2, result.size());
        assertEquals("1-3,5-7", result.get("MC-21"));
        assertEquals("2-4,8-12", result.get("SSJ-100"));

        result = EffectivityCalculator.unionAll(arr3);
        assertTrue(result.isEmpty());

        result = EffectivityCalculator.unionAll(arr4);
        assertEquals("1-10", result.get("MC-21"));

        result = EffectivityCalculator.unionAll(arr5);
        assertEquals("1-5,10-UP", result.get("MC-21"));
    }

    @Test
    void subtractAll() {
        Effectivity[] base = {
                new Effectivity("1-20", "MC-21")
        };
        Effectivity[] toSubtract = {
                new Effectivity("5-10", "MC-21"),
                new Effectivity("12-15", "MC-21")
        };

        Map<String, String> result = EffectivityCalculator.subtractAll(base, toSubtract);

        assertEquals("1-4,11,16-20", result.get("MC-21"));

        Effectivity[] base1 = {
                new Effectivity("1-20", "MC-21"),
                new Effectivity("1-15", "SSJ-100")
        };
        Effectivity[] toSubtract1 = {
                new Effectivity("5-10", "MC-21"),
                new Effectivity("12-15", "MC-21"),
                new Effectivity("3-7", "SSJ-100")
        };

        result = EffectivityCalculator.subtractAll(base1, toSubtract1);

        assertEquals("1-4,11,16-20", result.get("MC-21"));
        assertEquals("1-2,8-15", result.get("SSJ-100"));

        Effectivity[] base2 = {
                new Effectivity("1-10", "MC-21")
        };
        Effectivity[] toSubtract2 = {};

        result = EffectivityCalculator.subtractAll(base2, toSubtract2);

        assertEquals("1-10", result.get("MC-21"));
    }

    @Test
    void intersectAll() {
        Effectivity[] arr = {
                new Effectivity("1-15", "MC-21"),
                new Effectivity("5-20", "MC-21"),
                new Effectivity("10-25", "MC-21")
        };

        Map<String, String> result = EffectivityCalculator.intersectAll(arr);

        assertEquals("10-15", result.get("MC-21"));

        Effectivity[] arr1 = {
                new Effectivity("1-15", "MC-21"),
                new Effectivity("5-20", "MC-21"),
                new Effectivity("10-25", "MC-21"),
                new Effectivity("1-10", "SSJ-100"),
                new Effectivity("5-15", "SSJ-100")
        };

        result = EffectivityCalculator.intersectAll(arr1);

        assertEquals("10-15", result.get("MC-21"));
        assertEquals("5-10", result.get("SSJ-100"));

        Effectivity[] arr2 = {
                new Effectivity("1-5", "MC-21"),
                new Effectivity("10-15", "MC-21")
        };

        result = EffectivityCalculator.intersectAll(arr2);

        assertTrue(result.isEmpty());

        Effectivity[] arr3 = {};

        result = EffectivityCalculator.intersectAll(arr3);

        assertTrue(result.isEmpty());
    }

    @Test
    void isFullyContainedIn() {
        Effectivity[] base = {
                new Effectivity("1-5", "MC-21"),
                new Effectivity("10-15", "MC-21")
        };
        Effectivity[] container = {
                new Effectivity("1-20", "MC-21")
        };

        assertTrue(EffectivityCalculator.isFullyContainedIn(base, container));

        Effectivity[] base1 = {
                new Effectivity("1-10", "MC-21")
        };
        Effectivity[] container1 = {
                new Effectivity("5-15", "MC-21")
        };

        assertFalse(EffectivityCalculator.isFullyContainedIn(base1, container1));

        Effectivity[] base2 = {
                new Effectivity("1-5", "MC-21"),
                new Effectivity("3-7", "SSJ-100")
        };
        Effectivity[] container2 = {
                new Effectivity("1-10", "MC-21")
        };

        assertFalse(EffectivityCalculator.isFullyContainedIn(base2, container2));

        Effectivity[] base3 = {};
        Effectivity[] container3 = {
                new Effectivity("1-10", "MC-21")
        };

        assertTrue(EffectivityCalculator.isFullyContainedIn(base3, container3));

        Effectivity[] base4 = {
                new Effectivity("1-5", "MC-21"),
                new Effectivity("10-15", "MC-21")
        };
        Effectivity[] container4 = {
                new Effectivity("10-15", "MC-21"),
                new Effectivity("1-5", "MC-21")
        };

        assertTrue(EffectivityCalculator.isFullyContainedIn(base4, container4));

        Effectivity[] base5 = {
                new Effectivity("1-5", "MC-21"),
                new Effectivity("10-15", "MC-21"),
                new Effectivity("3-7", "SSJ-100")
        };
        Effectivity[] container5 = {
                new Effectivity("1-20", "MC-21"),
                new Effectivity("1-10", "SSJ-100")
        };

        assertTrue(EffectivityCalculator.isFullyContainedIn(base5, container5));

        Effectivity[] base6 = {
                new Effectivity("1-10", "MC-21"),
                new Effectivity("5-15", "SSJ-100")
        };
        Effectivity[] container6 = {
                new Effectivity("5-15", "MC-21"),
                new Effectivity("1-10", "SSJ-100")
        };

        assertFalse(EffectivityCalculator.isFullyContainedIn(base6, container6));
    }


    @Test
    void isPartiallyOverlapping() {
        Effectivity[] arrA = {
                new Effectivity("1-10", "MC-21")
        };
        Effectivity[] arrB = {
                new Effectivity("5-15", "MC-21")
        };

        assertTrue(EffectivityCalculator.isPartiallyOverlapping(arrA, arrB));

        Effectivity[] arrA1 = {
                new Effectivity("3-5", "MC-21")
        };
        Effectivity[] arrB1 = {
                new Effectivity("1-10", "MC-21")
        };

        assertFalse(EffectivityCalculator.isPartiallyOverlapping(arrA1, arrB1));

        Effectivity[] arrA2 = {
                new Effectivity("1-5", "MC-21")
        };
        Effectivity[] arrB2 = {
                new Effectivity("10-15", "MC-21")
        };

        assertFalse(EffectivityCalculator.isPartiallyOverlapping(arrA2, arrB2));
        Effectivity[] arrA3 = {
                new Effectivity("1-5", "MC-21")
        };
        Effectivity[] arrB3 = {
                new Effectivity("1-5", "MC-21")
        };

        assertFalse(EffectivityCalculator.isPartiallyOverlapping(arrA3, arrB3));

        Effectivity[] arrA4 = {
                new Effectivity("1-10", "MC-21"),
                new Effectivity("1-5", "SSJ-100")
        };
        Effectivity[] arrB4 = {
                new Effectivity("5-15", "MC-21"),
                new Effectivity("1-5", "SSJ-100")
        };

        assertTrue(EffectivityCalculator.isPartiallyOverlapping(arrA4, arrB4));
    }

}