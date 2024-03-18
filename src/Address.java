import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.IOException;

public class Address {
    public String postcode;
    public String latitude;
    public String longitude;

    public Address(String postcode) {
        try {
            getPosition(postcode);
        } catch (Exception e) {
            System.out.println("Error: " + e);
        }
    }

    public void getPosition(String postcode) throws IOException {
        String result;

        // URL and JSON payload
        String url = "https://computerscience.dacs.unimaas.nl/get_coordinates";
        String jsonInputString = "{\"postcode\":" + "\"" + postcode + "\"}";

        // Create URL object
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

        // Get the response code
        int responseCode = connection.getResponseCode();
        // System.out.println("Response Code: " + responseCode);

        // Read the response
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), "utf-8"))) {
            StringBuilder response = new StringBuilder();
            String responseLine = null;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
            result = response.toString();
        }

        if (!result.isEmpty()) {
            // The response is in JSON format:
            // {"latitude": "50.8393419","longitude": "5.71426144","postcode": "6229EN"}
            String[] parts = result.split(",");
            for (String part : parts) {
                if (part.contains("latitude")) {
                    latitude = part.split(":")[1].trim().replace("\"", "");
                } else if (part.contains("longitude")) {
                    longitude = part.split(":")[1].trim().replace("\"", "");
                }
            }
        }

        connection.disconnect();
    }

    public static void main(String[] args) {
        Address address = new Address("6229EN");
        System.out.println(address.latitude);
        System.out.println(address.longitude);
    }
}
