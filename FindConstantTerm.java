import java.io.*;
import java.net.*;
import java.math.BigInteger;
import javax.json.*;

public class FindConstantTerm {
    public static void main(String[] args) {
        try {
            // ✅ URL of JSON data
            String urlString = "https://honorable-marimba-e75.notion.site/Hashira-Placements-Assignment-Online-16c880a946cf805f9ab6c3aacd180f8d";

            // ⚠️ Notion pages don’t return raw JSON, so the program expects a direct JSON link.
            // For demonstration, we’ll extract JSON content if the URL points to a raw JSON file.
            System.out.println("Fetching JSON from URL...");
            String jsonText = readFromUrl(urlString);

            // Try parsing JSON
            try (JsonReader reader = Json.createReader(new StringReader(jsonText))) {
                JsonObject data = reader.readObject();
                JsonObject keys = data.getJsonObject("keys");
                int n = keys.getInt("n");

                BigInteger[][] matrix = new BigInteger[n][n + 1];

                for (int i = 1; i <= n; i++) {
                    JsonObject point = data.getJsonObject(String.valueOf(i));
                    int base = Integer.parseInt(point.getString("base"));
                    String value = point.getString("value");

                    // Convert y from given base to BigInteger
                    BigInteger y = new BigInteger(value, base);

                    BigInteger x = BigInteger.valueOf(i);
                    for (int j = 0; j < n; j++) {
                        matrix[i - 1][j] = x.pow(n - j - 1);
                    }
                    matrix[i - 1][n] = y;
                }

                BigInteger[] coefficients = gaussianElimination(matrix);
                System.out.println("✅ Constant term (c) = " + coefficients[n - 1]);

            } catch (Exception e) {
                System.err.println("Error parsing JSON. Make sure the URL returns raw JSON data.");
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🧮 Gaussian Elimination (BigInteger version)
    static BigInteger[] gaussianElimination(BigInteger[][] a) {
        int n = a.length;

        for (int i = 0; i < n; i++) {
            BigInteger pivot = a[i][i];
            for (int j = i; j <= n; j++) {
                a[i][j] = a[i][j].divide(pivot);
            }
            for (int k = i + 1; k < n; k++) {
                BigInteger factor = a[k][i];
                for (int j = i; j <= n; j++) {
                    a[k][j] = a[k][j].subtract(factor.multiply(a[i][j]));
                }
            }
        }

        BigInteger[] x = new BigInteger[n];
        for (int i = n - 1; i >= 0; i--) {
            x[i] = a[i][n];
            for (int j = i + 1; j < n; j++) {
                x[i] = x[i].subtract(a[i][j].multiply(x[j]));
            }
        }
        return x;
    }

    // 🌐 Read JSON text from URL
    private static String readFromUrl(String urlString) throws IOException {
        StringBuilder sb = new StringBuilder();
        URL url = new URL(urlString);
        URLConnection conn = url.openConnection();
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line.trim());
            }
        }
        return sb.toString();
    }
}
