package test.java.flight;

/*
 * Author: Tharindu Attanayaka
 * Student ID: s4195067
 * Course: ISYS3413 – Software Engineering Fundamentals
 * Assignment 4: FlightSearch Function Implementation
 *
 * Description:
 * This class validates flight search criteria according to 11 assignment conditions.
 * It checks passenger limits, date logic, seating class rules, and airport validity.
 * Returns true if all criteria are valid and initializes attributes; otherwise false.
 *
 * I developed and tested this code using JUnit 5 in Eclipse.
 */


import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import main.java.flight.FlightSearch;


class FlightSearchTest {

    private FlightSearch fs;
    private DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    @BeforeEach
    void setUp() {
        fs = new FlightSearch();
    }

    // Helper to format dates
    private String fmt(LocalDate d) {
        return d.format(fmt);
    }

    // ---------- Condition 1: total passenger count between 1 and 9 ----------
    @Test
    void testTotalPassengersZeroShouldFail() {
        String dep = fmt(LocalDate.now().plusDays(1));
        String ret = fmt(LocalDate.now().plusDays(2));
        assertFalse(fs.runFlightSearch(dep, "syd", false, ret, "mel", "economy", 0, 0, 0));
    }

    @Test
    void testTotalPassengersNineShouldPass() {
        String dep = fmt(LocalDate.now().plusDays(5));
        String ret = fmt(LocalDate.now().plusDays(6));
        assertTrue(fs.runFlightSearch(dep, "syd", false, ret, "mel", "economy", 4, 4, 1)); // total 9
    }

    // ---------- Condition 2: children cannot be in emergency row or first class ----------
    @Test
    void testChildrenInEmergencyRowShouldFail() {
        String dep = fmt(LocalDate.now().plusDays(3));
        String ret = fmt(LocalDate.now().plusDays(4));
        assertFalse(fs.runFlightSearch(dep, "mel", true, ret, "pvg", "economy", 2, 1, 0));
    }

    @Test
    void testChildrenInFirstClassShouldFail() {
        String dep = fmt(LocalDate.now().plusDays(3));
        String ret = fmt(LocalDate.now().plusDays(5));
        assertFalse(fs.runFlightSearch(dep, "mel", false, ret, "pvg", "first", 2, 1, 0));
    }

    // ---------- Condition 3: infants cannot be in emergency row or business class ----------
    @Test
    void testInfantInEmergencyRowShouldFail() {
        String dep = fmt(LocalDate.now().plusDays(7));
        String ret = fmt(LocalDate.now().plusDays(8));
        assertFalse(fs.runFlightSearch(dep, "syd", true, ret, "lax", "economy", 2, 0, 1));
    }

    @Test
    void testInfantInBusinessShouldFail() {
        String dep = fmt(LocalDate.now().plusDays(7));
        String ret = fmt(LocalDate.now().plusDays(9));
        assertFalse(fs.runFlightSearch(dep, "syd", false, ret, "lax", "business", 2, 0, 1));
    }

    // ---------- Condition 4: child seating adjacency (<= 2 children per adult) ----------
    @Test
    void testTooManyChildrenPerAdultShouldFail() {
        String dep = fmt(LocalDate.now().plusDays(2));
        String ret = fmt(LocalDate.now().plusDays(3));
        assertFalse(fs.runFlightSearch(dep, "cdg", false, ret, "del", "economy", 1, 3, 0)); // 3 children, 1 adult
    }

    @Test
    void testChildrenBoundaryTwoPerAdultShouldPass() {
        String dep = fmt(LocalDate.now().plusDays(2));
        String ret = fmt(LocalDate.now().plusDays(4));
        assertTrue(fs.runFlightSearch(dep, "cdg", false, ret, "del", "economy", 2, 4, 0)); // 4 children, 2 adults
    }

    // ---------- Condition 5: infants on laps (<= 1 infant per adult) ----------
    @Test
    void testTooManyInfantsPerAdultShouldFail() {
        String dep = fmt(LocalDate.now().plusDays(4));
        String ret = fmt(LocalDate.now().plusDays(6));
        assertFalse(fs.runFlightSearch(dep, "doh", false, ret, "pvg", "economy", 1, 0, 2));
    }

    @Test
    void testOneInfantPerAdultBoundaryShouldPass() {
        String dep = fmt(LocalDate.now().plusDays(4));
        String ret = fmt(LocalDate.now().plusDays(5));
        assertTrue(fs.runFlightSearch(dep, "doh", false, ret, "pvg", "economy", 2, 0, 2));
    }

    // ---------- Condition 6: departure date cannot be in the past ----------
    @Test
    void testDepartureDateInPastShouldFail() {
        String dep = fmt(LocalDate.now().minusDays(1));
        String ret = fmt(LocalDate.now().plusDays(1));
        assertFalse(fs.runFlightSearch(dep, "syd", false, ret, "mel", "economy", 1, 0, 0));
    }

    @Test
    void testDepartureTodayShouldPass() {
        String dep = fmt(LocalDate.now());
        String ret = fmt(LocalDate.now().plusDays(1));
        assertTrue(fs.runFlightSearch(dep, "syd", false, ret, "mel", "economy", 1, 0, 0));
    }

    // ---------- Condition 7: strict date validation ----------
    @Test
    void testInvalidDateFormatShouldFail() {
        // Invalid day/month combo (29 Feb on non-leap year)
        assertFalse(fs.runFlightSearch("29/02/2025", "syd", false, "03/03/2025", "mel", "economy", 1, 0, 0));
    }

    @Test
    void testWrongFormatShouldFail() {
        assertFalse(fs.runFlightSearch("2025-03-03", "syd", false, "04/03/2025", "mel", "economy", 1, 0, 0));
    }

    // ---------- Condition 8: return date cannot be before departure date ----------
    @Test
    void testReturnBeforeDepartureShouldFail() {
        String dep = fmt(LocalDate.now().plusDays(5));
        String ret = fmt(LocalDate.now().plusDays(4));
        assertFalse(fs.runFlightSearch(dep, "mel", false, ret, "syd", "economy", 2, 0, 0));
    }

    // ---------- Condition 9: seating class allowed ----------
    @Test
    void testInvalidSeatingClassShouldFail() {
        String dep = fmt(LocalDate.now().plusDays(3));
        String ret = fmt(LocalDate.now().plusDays(4));
        assertFalse(fs.runFlightSearch(dep, "mel", false, ret, "syd", "ultra", 1, 0, 0));
    }

    // ---------- Condition 10: only economy has emergency row ----------
    @Test
    void testEmergencyRowNotAllowedForNonEconomyShouldFail() {
        String dep = fmt(LocalDate.now().plusDays(6));
        String ret = fmt(LocalDate.now().plusDays(7));
        assertFalse(fs.runFlightSearch(dep, "lax", true, ret, "cdg", "premium economy", 2, 0, 0));
    }

    // ---------- Condition 11: airports must be from allowed set and not same ----------
    @Test
    void testInvalidAirportShouldFail() {
        String dep = fmt(LocalDate.now().plusDays(3));
        String ret = fmt(LocalDate.now().plusDays(5));
        assertFalse(fs.runFlightSearch(dep, "xxx", false, ret, "syd", "economy", 1, 0, 0));
    }

    @Test
    void testSameDepartureAndDestinationShouldFail() {
        String dep = fmt(LocalDate.now().plusDays(3));
        String ret = fmt(LocalDate.now().plusDays(6));
        assertFalse(fs.runFlightSearch(dep, "del", false, ret, "del", "economy", 1, 0, 0));
    }

    // ---------- All valid case (provide multiple valid combinations) ----------
    @Test
    void testAllValidCombination1ShouldPass() {
        String dep = fmt(LocalDate.now().plusDays(2));
        String ret = fmt(LocalDate.now().plusDays(6));
        assertTrue(fs.runFlightSearch(dep, "syd", false, ret, "mel", "economy", 2, 2, 1));
    }

    @Test
    void testAllValidCombination2ShouldPass() {
        String dep = fmt(LocalDate.now().plusDays(10));
        String ret = fmt(LocalDate.now().plusDays(12));
        assertTrue(fs.runFlightSearch(dep, "lax", false, ret, "cdg", "premium economy", 1, 0, 0));
    }

    @Test
    void testAllValidCombination3ShouldPass() {
        String dep = fmt(LocalDate.now().plusDays(1));
        String ret = fmt(LocalDate.now().plusDays(2));
        assertTrue(fs.runFlightSearch(dep, "pvg", false, ret, "doh", "first", 1, 0, 0)); // first, no children/infants
    }

    @Test
    void testAllValidCombination4ShouldPass() {
        String dep = fmt(LocalDate.now().plusDays(3));
        String ret = fmt(LocalDate.now().plusDays(7));
        assertTrue(fs.runFlightSearch(dep, "mel", false, ret, "pvg", "economy", 3, 2, 1));
    }
}
