import org.junit.jupiter.api.Test;
import test_task.Effectivity;

import static org.junit.jupiter.api.Assertions.*;


class EffectivityTest {

    @Test
    void effectivityConstructTest() {
        Effectivity e = new Effectivity("1-5", "MC-21");
        assertEquals("1-5(MC-21)", e.toString());
        assertEquals("MC-21", e.getProductName());

        e = new Effectivity("10-15, 1-5", "MC-21");
        assertEquals("1-5,10-15(MC-21)", e.toString());

        e = new Effectivity("1-5, 3-8", "MC-21");
        assertEquals("1-8(MC-21)", e.toString());

        e = new Effectivity("1-5, 6-10", "MC-21");
        assertEquals("1-10(MC-21)", e.toString());

        e = new Effectivity("5-UP", "MC-21");
        assertEquals("5-UP(MC-21)", e.toString());

        e = new Effectivity(" 1-5 ", " MC-21 ");
        assertEquals("1-5(MC-21)", e.toString());
        assertEquals("MC-21", e.getProductName());

        assertThrows(IllegalArgumentException.class, () -> {
            new Effectivity("10-5", "MC-21");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Effectivity("0-5", "MC-21");
        });

        e = new Effectivity("1, 3-5, 2, 8-UP", "MC-21");

        assertEquals("1-5,8-UP(MC-21)", e.toString());
    }

    @Test
    void getProductName() {
        Effectivity e = new Effectivity("1-5", "MC-21");
        assertEquals("MC-21", e.getProductName());
    }

    @Test
    void testToString() {
        Effectivity e= new Effectivity("1,3,5-7,9-UP", "MC-21");
        assertEquals("1,3,5-7,9-UP(MC-21)", e.toString());

        e = new Effectivity("1,7,3,4-UP", "MC-21");
        assertEquals("1,3-UP(MC-21)", e.toString());

        e = new Effectivity("1,2,3,4-UP", "MC-21");
        assertEquals("1-UP(MC-21)", e.toString());

        e = new Effectivity("1,7,3,4-UP", "MC-21");
        assertEquals("1,3-UP(MC-21)", e.toString());
    }


    @Test
    void union() {
        Effectivity a = new Effectivity("1,17-UP", "MC-21");
        Effectivity b = new Effectivity("2-13", "MC-21");
        assertEquals("1-13,17-UP", a.union(b));
    }

    @Test
    void subtract() {
        Effectivity c = new Effectivity("1-10", "MC-21");
        Effectivity d = new Effectivity("3-7", "MC-21");
        assertEquals("1-2,8-10", c.subtract(d));
    }

    @Test
    void intersect() {
        Effectivity e1 = new Effectivity("1-5", "mc-21");
        Effectivity e2 = new Effectivity("3-8", "MC-21");
        assertEquals("3-5", e1.intersect(e2));
    }

    @Test
    void isFullyContainedIn1() {
        Effectivity g = new Effectivity("3-5", "MC-21");
        Effectivity h = new Effectivity("1-10", "MC-21");
        assertTrue(g.isFullyContainedIn(h));

        g = new Effectivity("1-10", "MC-21");
        h = new Effectivity("3-5", "MC-21");
        assertFalse(g.isFullyContainedIn(h));
    }


    @Test
    void getRangeString() {
        Effectivity e = new Effectivity("1-5", "MC-21");
        assertEquals("1-5", e.getRangeString());
    }

    @Test
    void isPartiallyOverlapping() {
        Effectivity g = new Effectivity("1-10", "MC-21");
        Effectivity h = new Effectivity("10-15", "MC-21");
        assertTrue(g.isPartiallyOverlapping(h));

        g = new Effectivity("3-5", "MC-21");
        h = new Effectivity("1-10", "MC-21");
        assertFalse(g.isPartiallyOverlapping(h));

        g = new Effectivity("1-5", "MC-21");
        h = new Effectivity("10-15", "MC-21");
        assertFalse(g.isPartiallyOverlapping(h));
    }

    @Test
    void isPartiallyOverlapping4() {
        Effectivity g = new Effectivity("1-5", "MC-21");
        Effectivity h = new Effectivity("1-5", "MC-21");
        assertFalse(g.isPartiallyOverlapping(h));
    }
}