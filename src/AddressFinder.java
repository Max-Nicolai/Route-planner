import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import javax.swing.JOptionPane;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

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
            JOptionPane.showMessageDialog(null, "Invalid postal code. Postal code must be between 6211AA and 6299ZZ.",
                    "Invalid Postal Code", JOptionPane.WARNING_MESSAGE);
            return new String[] { "Invalid postal code", "Invalid postal code" };
        }

        String[] latLng = postalCodeMap.get(postalCode);

        if (latLng == null) {
            try {
                latLng = getPositionFromAPI(postalCode);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        if(latLng == null){
            JOptionPane.showMessageDialog(null, "Latitude and longitude not found, try different postal code",
                        "Coordinates not found", JOptionPane.WARNING_MESSAGE);
        } 

        return latLng != null ? latLng : new String[] { "Latitude not found", "Longitude not found" };
    }

    // Method to validate postal code range
    private boolean isValidPostalCode(String postalCode) {
        return postalCode.matches("62[1-9][0-9][A-Z][A-Z]");
    }

    private String[] getPositionFromAPI(String postcode) throws IOException {
        String result;

        System.out.println("Using API to fetch coordinates for postcode: " + postcode);

        // URL and JSON payload
        String url = "http://project12.ashish.nl/get_coordinates";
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
            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(result, JsonObject.class);

            if (jsonObject.has("latitude")) {
                latLng[0] = jsonObject.get("latitude").getAsString();
            }
            if (jsonObject.has("longitude")) {
                latLng[1] = jsonObject.get("longitude").getAsString();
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

    static public void main(String... args) throws InterruptedException
    {
//        AddressFinder finder = new AddressFinder("resources/MassZipLatLon.csv");
//        String[] x = finder.findLatLngByPostalCode("6211AD");
//        System.out.println(Arrays.toString(x));
        String prefix = "62";
        Vector<String[]> coords = new Vector<>();
        for (int k = 1; k < 2; k++)
        {
            for (int l = 1; l < 2; l++)
            {
                for (int i = 0; i < 1; i++)
                {
                    char firstChar = (char) ('A' + i);

                    for (int j = 0; j < 3; j++)
                    {
                        char secondChar = (char) ('A' + j);
                        String postCode = prefix + k + l + firstChar + secondChar;
                        //System.out.println(postCode);

                        AddressFinder finder = new AddressFinder("resources/MassZipLatLon.csv");
                        String[] x = finder.findLatLngByPostalCode(postCode);
                        if (!Objects.equals(x[0], "Latitude not found"))
                        {
                            String[] res = new String[]{postCode, x[0], x[1]};
                            coords.add(res);
                        }
                    }
                }
            }
        }
        for (int i = 0; i < coords.size(); i++)
        {
            System.out.println(Arrays.toString(coords.get(i)));
        }
    }
}
