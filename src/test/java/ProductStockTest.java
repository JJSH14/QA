package test.java;

import main.java.ProductStock;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Disabled;

import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.TimeUnit;

@DisplayName("ProductStock QA Test Suite (~90% Coverage)")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)


public class ProductStockTest {

    static ProductStock shared;

    @BeforeAll
    static void setupAll() {
        shared = new ProductStock("P1", "L1", 50, 10, 100);
    }

    @BeforeEach
    void setup() {
        shared = new ProductStock("P1", "L1", 50, 10, 100);
    }

    @AfterEach
    void teardown() {}

    @AfterAll
    static void teardownAll() {}

    // ------------------------------------------
    // Constructor Tests
    // ------------------------------------------
    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @Tag("sanity")
        @DisplayName("Valid constructor")
        void validConstructor() {
            ProductStock ps = new ProductStock("A1", "WH-1", 10, 5, 20);

            assertAll(
                    () -> assertEquals("A1", ps.getProductId()),
                    () -> assertEquals("WH-1", ps.getLocation()),
                    () -> assertEquals(10, ps.getOnHand()),
                    () -> assertEquals(0, ps.getReserved()),
                    () -> assertEquals(5, ps.getReorderThreshold()),
                    () -> assertEquals(20, ps.getMaxCapacity())
            );
        }

        @Test
        @DisplayName("Invalid Constructor Inputs")
        void invalidConstructor() {

            assertThrows(IllegalArgumentException.class,
                    () -> new ProductStock(null, "L1", 10, 5, 20));

            assertThrows(IllegalArgumentException.class,
                    () -> new ProductStock("A", "", 10, 5, 20));

            assertThrows(IllegalArgumentException.class,
                    () -> new ProductStock("A", "L1", -5, 5, 20));

            assertThrows(IllegalArgumentException.class,
                    () -> new ProductStock("A", "L1", 10, -1, 20));

            assertThrows(IllegalArgumentException.class,
                    () -> new ProductStock("A", "L1", 10, 5, 0));
        }
    }

    // addStock Tests
    @Nested
    @DisplayName("addStock Tests")
    class AddStockTests {

        @Test
        @Tag("regression")
        void addStockValid() {
            shared.addStock(20);
            assertEquals(70, shared.getOnHand());
        }

        @Test
        void addStockBeyondCapacity() {
            assertThrows(IllegalStateException.class, () -> shared.addStock(500));
        }

        @Test
        void addStockInvalid() {
            assertThrows(IllegalArgumentException.class, () -> shared.addStock(0));
            assertThrows(IllegalArgumentException.class, () -> shared.addStock(-5));
        }
    }

    // reserve / release

    @Nested
    class ReservationTests {

        @Test
        void reserveValid() {
            shared.reserve(15);
            assertEquals(15, shared.getReserved());
        }

        @Test
        void reserveTooMuch() {
            assertThrows(IllegalStateException.class, () -> shared.reserve(1000));
        }

        @Test
        void releaseValid() {
            shared.reserve(20);
            shared.releaseReservation(10);
            assertEquals(10, shared.getReserved());
        }

        @Test
        void releaseTooMuch() {
            shared.reserve(10);
            assertThrows(IllegalStateException.class, () -> shared.releaseReservation(20));
        }
    }

    // shipReserved
    @Test
    void shipReservedValid() {
        shared.reserve(20);
        shared.shipReserved(10);

        assertAll(
                () -> assertEquals(10, shared.getReserved()),
                () -> assertEquals(40, shared.getOnHand())
        );
    }

    @Test
    void shipReservedTooMuch() {
        shared.reserve(5);
        assertThrows(IllegalStateException.class, () -> shared.shipReserved(10));
    }

    // removeDamaged

    @Test
    void removeDamagedValid() {
        shared.removeDamaged(10);
        assertEquals(40, shared.getOnHand());
    }

    @Test
    void removeDamagedInvalid() {
        assertThrows(IllegalArgumentException.class, () -> shared.removeDamaged(0));
        assertThrows(IllegalStateException.class, () -> shared.removeDamaged(999));
    }

    // reorder logic

    @Test
    void reorderNeeded() {
        shared.removeDamaged(45); // onHand = 5
        assertTrue(shared.isReorderNeeded());
    }

    @Test
    void reorderNotNeeded() {
        assertFalse(shared.isReorderNeeded());
    }

    // update thresholds & capacity
    @Test
    void updateReorderThresholdTest() {
        shared.updateReorderThreshold(8);
        assertEquals(8, shared.getReorderThreshold());

        assertThrows(IllegalArgumentException.class,
                () -> shared.updateReorderThreshold(-1));
    }

    @Test
    void updateMaxCapacityTest() {
        shared.updateMaxCapacity(150);
        assertEquals(150, shared.getMaxCapacity());

        assertThrows(IllegalArgumentException.class,
                () -> shared.updateMaxCapacity(0));
    }

    // Timeout + Disabled
    @Test
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    void timeoutTest() { assertTrue(true); }

    @Test
    @Disabled("Future Feature")
    void futureFeatureTest() { fail("Disabled test"); }
}
