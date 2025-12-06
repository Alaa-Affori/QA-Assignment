package main.test;

import main.java.ProductStock;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("ProductStock Tests - High Coverage")
class ProductStockTest {

    private ProductStock stock;

    // --------------------------- Lifecycle ---------------------------
    @BeforeAll
    static void beforeAllTests() {
        System.out.println("Starting ProductStock tests...");
    }

    @BeforeEach
    void setup() {
        stock = new ProductStock("P100", "WH-1", 10, 5, 50);
    }

    @AfterEach
    void tearDown() {
        System.out.println("Finished a test.");
    }

    @AfterAll
    static void afterAllTests() {
        System.out.println("All ProductStock tests finished.");
    }

    // --------------------------- Constructor ---------------------------
    @Nested
    @DisplayName("Constructor Tests")
    @Tag("sanity")
    class ConstructorTests {

        @Test
        @DisplayName("Valid constructor")
        void validConstructor() {
            assertAll("Check all constructor fields",
                () -> assertEquals("P100", stock.getProductId()),
                () -> assertEquals("WH-1", stock.getLocation()),
                () -> assertEquals(10, stock.getOnHand()),
                () -> assertEquals(0, stock.getReserved())
            );
        }

        @Test
        @DisplayName("Invalid initialOnHand > maxCapacity")
        @Tag("regression")
        void invalidInitialOnHand() {
            assertThrows(IllegalArgumentException.class, () ->
                new ProductStock("P200", "L2", 100, 5, 50)
            );
        }
    }

    // --------------------------- Change Location ---------------------------
    @Nested
    @DisplayName("Change Location")
    class ChangeLocationTests {

        @Test
        @DisplayName("Valid location change")
        void changeLocationValid() {
            stock.changeLocation("WH-2");
            assertEquals("WH-2", stock.getLocation());
        }

        @Test
        @DisplayName("Invalid location change")
        void changeLocationInvalid() {
            assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> stock.changeLocation("")),
                () -> assertThrows(IllegalArgumentException.class, () -> stock.changeLocation(null))
            );
        }
    }

    // --------------------------- Add Stock ---------------------------
    @Nested
    @DisplayName("Add Stock Tests")
    class AddStockTests {

        @ParameterizedTest(name = "Add {0} units")
        @ValueSource(ints = {1, 5, 40})
        @DisplayName("Valid stock addition")
        void addStockValid(int amount) {
            if (stock.getOnHand() + amount <= stock.getMaxCapacity()) {
                stock.addStock(amount);
                assertEquals(10 + amount, stock.getOnHand());
            } else {
                assertThrows(IllegalStateException.class, () -> stock.addStock(amount));
            }
        }

        @Test
        @DisplayName("Add stock invalid amount")
        void addStockInvalid() {
            assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> stock.addStock(0)),
                () -> assertThrows(IllegalArgumentException.class, () -> stock.addStock(-5)),
                () -> assertThrows(IllegalStateException.class, () -> stock.addStock(100))
            );
        }
    }

    // --------------------------- Reserve & Release ---------------------------
    @Nested
    @DisplayName("Reserve & Release")
    class ReserveReleaseTests {

        @Test
        @DisplayName("Reserve exact available")
        void reserveExactAvailable() {
            stock.reserve(10);
            assertEquals(10, stock.getReserved());
        }

        @Test
        @DisplayName("Release exact reserved")
        void releaseExactReserved() {
            stock.reserve(5);
            stock.releaseReservation(5);
            assertEquals(0, stock.getReserved());
        }

        @Test
        @DisplayName("Reserve exceeds available")
        void reserveExceedsAvailable() {
            assertThrows(IllegalStateException.class, () -> stock.reserve(20));
        }

        @Test
        @DisplayName("Release exceeds reserved")
        void releaseExceedsReserved() {
            assertThrows(IllegalStateException.class, () -> stock.releaseReservation(1));
        }
    }

    // --------------------------- Ship Reserved ---------------------------
    @Nested
    @DisplayName("Ship Reserved")
    class ShipTests {

        @Test
        @DisplayName("Ship reserved valid")
        void shipReservedValid() {
            stock.reserve(5);
            stock.shipReserved(5);
            assertAll(
                () -> assertEquals(5, stock.getOnHand()),
                () -> assertEquals(0, stock.getReserved())
            );
        }

        @Test
        @DisplayName("Ship reserved impossible branch")
        void shipReservedImpossibleBranch() {
            stock.addStock(5);      // onHand = 15
            stock.reserve(12);      // reserved = 12
            stock.removeDamaged(10);// onHand = 5, reserved = 5
            assertThrows(IllegalStateException.class, () -> stock.shipReserved(6));
        }
    }

    // --------------------------- Remove Damaged ---------------------------
    @Nested
    @DisplayName("Remove Damaged")
    class RemoveDamagedTests {

        @Test
        @DisplayName("Remove exact onHand")
        void removeExactOnHand() {
            stock.removeDamaged(10);
            assertEquals(0, stock.getOnHand());
        }

        @Test
        @DisplayName("Reserved adjusted if needed")
        void reservedAdjusted() {
            stock.reserve(8);
            stock.removeDamaged(5);
            assertEquals(5, stock.getReserved());
        }

        @Test
        @DisplayName("Remove damaged invalid")
        void removeDamagedInvalid() {
            assertThrows(IllegalStateException.class, () -> stock.removeDamaged(20));
        }
    }

    // --------------------------- Reorder Logic ---------------------------
    @Nested
    @DisplayName("Reorder Logic")
    class ReorderTests {

        @Test
        @DisplayName("Reorder needed")
        void reorderNeeded() {
            stock.reserve(7);
            assertTrue(stock.isReorderNeeded());
        }

        @Test
        @DisplayName("Reorder not needed")
        void reorderNotNeeded() {
            stock.reserve(2);
            assertFalse(stock.isReorderNeeded());
        }
    }

    // --------------------------- Update Threshold & Capacity ---------------------------
    @Nested
    @DisplayName("Update Threshold & Capacity")
    class UpdateTests {

        @Test
        @DisplayName("Update threshold valid")
        void updateThresholdValid() {
            stock.updateReorderThreshold(50);
            assertEquals(50, stock.getReorderThreshold());
        }

        @Test
        @DisplayName("Update threshold invalid")
        void updateThresholdInvalid() {
            assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> stock.updateReorderThreshold(-1)),
                () -> assertThrows(IllegalArgumentException.class, () -> stock.updateReorderThreshold(1000))
            );
        }

        @Test
        @DisplayName("Update max capacity valid")
        void updateMaxCapacityValid() {
            stock.updateMaxCapacity(100);
            assertEquals(100, stock.getMaxCapacity());
        }

        @Test
        @DisplayName("Update max capacity reduces threshold")
        void updateMaxCapacityAdjustThreshold() {
            stock.updateReorderThreshold(45);
            stock.updateMaxCapacity(40);
            assertEquals(40, stock.getReorderThreshold());
        }

        @Test
        @DisplayName("Update max capacity invalid")
        void updateMaxCapacityInvalid() {
            assertAll(
                () -> assertThrows(IllegalStateException.class, () -> stock.updateMaxCapacity(5)),
                () -> assertThrows(IllegalArgumentException.class, () -> stock.updateMaxCapacity(0))
            );
        }
    }

    // --------------------------- Timeout & Disabled ---------------------------
    @Test
    @DisplayName("Timeout example")
    @Timeout(1)
    void timeoutTest() {
        assertEquals(10, stock.getOnHand());
    }

    @Test
    @Disabled("Future feature: audit logging")
    @DisplayName("Disabled test example")
    void disabledTest() {
        fail("This test is intentionally disabled");
    }

    // --------------------------- toString Coverage ---------------------------
    @Test
    @DisplayName("toString coverage")
    void toStringTest() {
        String s = stock.toString();
        assertAll(
            () -> assertTrue(s.contains("P100")),
            () -> assertTrue(s.contains("WH-1")),
            () -> assertTrue(s.contains("onHand=10"))
        );
    }
}
