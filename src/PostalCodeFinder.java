import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class PostalCodeFinder {
    private Map<String, String[]> postalCodeMap;

    public PostalCodeFinder(String filePath) {
        this.postalCodeMap = new HashMap<>();
        loadPostalCodeData(filePath);
    }

    private void loadPostalCodeData(String filePath) {
        String line = "";
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine(); // Skip header line
            while ((line = br.readLine()) != null) {
                String[] values = line.split(";"); // Use semicolon as delimiter
                if (values.length >= 3) {
                    // Convert latitude and longitude to use dot as decimal separator
                    String lat = values[1].replace(",", ".");
                    String lon = values[2].replace(",", ".");
                    postalCodeMap.put(values[0], new String[]{lat, lon});
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String[] findLatLngByPostalCode(String postalCode) {
        return postalCodeMap.getOrDefault(postalCode, new String[]{"Latitude not found", "Longitude not found"});
    }

    public static void main(String[] args) {
        PostalCodeFinder finder = new PostalCodeFinder("resources/MassZipLatLon.csv");
        String postalCode = "6211AL"; // Example postal code
        String[] latLng = finder.findLatLngByPostalCode(postalCode);
        if (latLng.length == 2) {
            System.out.println("Latitude: " + latLng[0] + ", Longitude: " + latLng[1]);
        }
    }
}
