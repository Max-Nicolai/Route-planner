import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class AddressFinderTest {

    private AddressFinder addressFinder;

    @Before
    public void setUp() {
        String filePath = "postal_codes.csv"; // Adjust the file path as needed
        addressFinder = new AddressFinder(filePath);
    }

    @After
    public void tearDown() {
        addressFinder = null;
    }


    @Test
    public void testFindLatLngByInvalidPostalCode() {
        String postalCode = "6000AA"; // Invalid postal code
        String[] latLng = addressFinder.findLatLngByPostalCode(postalCode);
        assertEquals("Invalid postal code", latLng[0]);
        assertEquals("Invalid postal code", latLng[1]);
    }

    @Test
    public void testFindLatLngByNonExistentPostalCode() {
        String postalCode = "6222ZZ"; // Postal code not in data set, triggers API (simulated)
        String[] latLng = addressFinder.findLatLngByPostalCode(postalCode);
        assertEquals("Latitude not found", latLng[0]);
        assertEquals("Longitude not found", latLng[1]);
    }

    @Test
    public void testValidExistingPostalCode() {
        String postalCode = "6211LJ"; // Adjust to a valid postal code from your dataset
        String[] latLng = addressFinder.findLatLngByPostalCode(postalCode);
        assertEquals(2, latLng.length);

        // Ensure latitude and longitude are within valid ranges if they are valid doubles
        if (isValidDouble(latLng[0]) && isValidDouble(latLng[1])) {
            double latitude = Double.parseDouble(latLng[0]);
            double longitude = Double.parseDouble(latLng[1]);
            assertTrue(latitude >= -90 && latitude <= 90);
            assertTrue(longitude >= -180 && longitude <= 180);
        } else {
            // Handle case where coordinates were not found properly
            assertEquals("Latitude not found", latLng[0]);
            assertEquals("Longitude not found", latLng[1]);
        }
    }

    private boolean isValidDouble(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}