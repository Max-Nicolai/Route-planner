import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class AddressFinder {
    private Map<String, String[]> postalCodeMap;

    public AddressFinder(String filePath) {
        this.postalCodeMap = new HashMap<>();
        loadPostalCodeData(filePath);
    }

    // adds postal code to the hashmap as a key and latitude and longitude as value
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
                    postalCodeMap.put(values[0], new String[] { lat, lon });
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public String[] findLatLngByPostalCode(String postalCode) {
        // Check if the postal code is within the specified range
        if (!isValidPostalCode(postalCode)) {
            System.err.println("Invalid postal code. Postal code must be between 6211AA and 6299ZZ.");
            return new String[]{"Invalid postal code", "Invalid postal code"};
        }
        
        String[] latLng = postalCodeMap.get(postalCode);
        if (latLng == null) {
            try {
                latLng = getPositionFromAPI(postalCode);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return latLng != null ? latLng : new String[]{"Latitude not found", "Longitude not found"};
    }
    
    // Method to validate postal code range
    private boolean isValidPostalCode(String postalCode) {
        return postalCode.matches("62[1-9][0-9][A-Z][A-Z]");
    }
    

    private String[] getPositionFromAPI(String postcode) throws IOException {
        String result;

        System.out.println("Using API to fetch coordinates for postcode: " + postcode);

        // URL and JSON payload
        String url = "https://computerscience.dacs.unimaas.nl/get_coordinates";
        String jsonInputString = "{\"postcode\":" + "\"" + postcode + "\"}";

        URL urlObj = new URL(url);

        // Open connection
        HttpURLConnection connection = (HttpURLConnection) urlObj.openConnection();

        // Set the appropriate HTTP method and headers
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");
        connection.setDoOutput(true);

        // Write the JSON payload to the request body
        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = jsonInputString.getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        // Read the response
        result = readResponse(connection);

        connection.disconnect();

        String[] latLng = new String[] { "Latitude not found", "Longitude not found" };

        if (!result.isEmpty()) {
            // The response is in JSON format:
            // {"latitude": "50.8393419","longitude": "5.71426144","postcode": "6229EN"}
            String[] parts = result.split(",");
            for (String part : parts) {
                if (part.contains("latitude")) {
                    latLng[0] = part.split(":")[1].trim().replace("\"", "");
                } else if (part.contains("longitude")) {
                    latLng[1] = part.split(":")[1].trim().replace("\"", "");
                }
            }
        }

        return latLng;
    }

    private String readResponse(HttpURLConnection connection) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), "utf-8"))) {
            StringBuilder response = new StringBuilder();
            String responseLine = null;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
            return response.toString();
        }
    }
}
