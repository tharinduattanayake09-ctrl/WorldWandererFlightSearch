package main.java.flight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class FlightSearch {
   private String  departureDate;
   private String  departureAirportCode;
   private boolean emergencyRowSeating;
   private String  returnDate;
   private String  destinationAirportCode; 
   private String  seatingClass;
   private int     adultPassengerCount;
   private int     childPassengerCount;
   private int     infantPassengerCount;

       // Allowed seat classes and airports
    private static final Set<String> ALLOWED_SEAT_CLASSES = new HashSet<>(
            Arrays.asList("economy", "premium economy", "business", "first"));
    private static final Set<String> ALLOWED_AIRPORTS = new HashSet<>(
            Arrays.asList("syd", "mel", "lax", "cdg", "del", "pvg", "doh"));

    // Strict date formatter for DD/MM/YYYY with strict validation (leap years validated)
    private static final DateTimeFormatter STRICT_DDMMYYYY = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    public FlightSearch() {
        // default constructor
    }

    /**
     * Validates search parameters according to assignment rules.
     *
     * Parameter order:
     * runFlightSearch(String departureDate,
     *                 String departureAirportCode,
     *                 boolean emergencyRowSeating,
     *                 String returnDate,
     *                 String destinationAirportCode,
     *                 String seatingClass,
     *                 int adultPassengerCount,
     *                 int childPassengerCount,
     *                 int infantPassengerCount)
     *
     * All string inputs are expected to be lowercase (assignment requirement).
     *
     * @return true if valid and attributes are initialised, false otherwise.
     */
    public boolean runFlightSearch(String departureDate,
                                   String departureAirportCode,
                                   boolean emergencyRowSeating,
                                   String returnDate,
                                   String destinationAirportCode,
                                   String seatingClass,
                                   int adultPassengerCount,
                                   int childPassengerCount,
                                   int infantPassengerCount) {

        // We'll store parsed dates here if valid
        LocalDate depDate;
        LocalDate retDate;

        // 1) Validate seating class is one of allowed
        if (seatingClass == null || !ALLOWED_SEAT_CLASSES.contains(seatingClass)) {
            return false;
        }

        // 2) Emergency row seating allowed only for economy
        if (emergencyRowSeating && !"economy".equals(seatingClass)) {
            return false;
        }

        // 3) Validate airports exist and are not the same
        if (departureAirportCode == null || destinationAirportCode == null) return false;
        if (!ALLOWED_AIRPORTS.contains(departureAirportCode) || !ALLOWED_AIRPORTS.contains(destinationAirportCode)) {
            return false;
        }
        if (departureAirportCode.equals(destinationAirportCode)) {
            return false;
        }

        // 4) Validate passenger counts: total between 1 and 9
        int totalPassengers = adultPassengerCount + childPassengerCount + infantPassengerCount;
        if (totalPassengers < 1 || totalPassengers > 9) {
            return false;
        }
        if (adultPassengerCount < 0 || childPassengerCount < 0 || infantPassengerCount < 0) {
            return false;
        }

        // 5) Children cannot be seated in emergency row seating or first class.
        if (childPassengerCount > 0) {
            if (emergencyRowSeating) return false;
            if ("first".equals(seatingClass)) return false;
        }

        // 6) Infants cannot be seated in emergency row seating or business class.
        if (infantPassengerCount > 0) {
            if (emergencyRowSeating) return false;
            if ("business".equals(seatingClass)) return false;
        }

        // 7) Child-to-adult ratio: up to 2 children per adult
        if (adultPassengerCount == 0 && childPassengerCount > 0) {
            // No adults but children exist -> invalid
            return false;
        }
        if (childPassengerCount > 2 * adultPassengerCount) {
            return false;
        }

        // 8) Infant-to-adult ratio: up to 1 infant per adult
        if (adultPassengerCount == 0 && infantPassengerCount > 0) {
            // No adults but infants exist -> invalid
            return false;
        }
        if (infantPassengerCount > adultPassengerCount) {
            return false;
        }

        // 9) Validate date formats and logical ordering
        try {
            depDate = LocalDate.parse(departureDate, STRICT_DDMMYYYY);
        } catch (DateTimeParseException e) {
            return false;
        }
        try {
            retDate = LocalDate.parse(returnDate, STRICT_DDMMYYYY);
        } catch (DateTimeParseException e) {
            return false;
        }

        LocalDate today = LocalDate.now();

        // Condition 6: departure date cannot be in the past
        if (depDate.isBefore(today)) {
            return false;
        }

        // Condition 8: return date cannot be before departure date
        if (retDate.isBefore(depDate)) {
            return false;
        }

        // All checks passed — initialise attributes and return true
        this.departureDate = departureDate;
        this.departureAirportCode = departureAirportCode;
        this.emergencyRowSeating = emergencyRowSeating;
        this.returnDate = returnDate;
        this.destinationAirportCode = destinationAirportCode;
        this.seatingClass = seatingClass;
        this.adultPassengerCount = adultPassengerCount;
        this.childPassengerCount = childPassengerCount;
        this.infantPassengerCount = infantPassengerCount;

        return true;
    }

    // Getters for potential unit test checks (optional)
    public String getDepartureDate() { return departureDate; }
    public String getDepartureAirportCode() { return departureAirportCode; }
    public boolean isEmergencyRowSeating() { return emergencyRowSeating; }
    public String getReturnDate() { return returnDate; }
    public String getDestinationAirportCode() { return destinationAirportCode; }
    public String getSeatingClass() { return seatingClass; }
    public int getAdultPassengerCount() { return adultPassengerCount; }
    public int getChildPassengerCount() { return childPassengerCount; }
    public int getInfantPassengerCount() { return infantPassengerCount; }

}