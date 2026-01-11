import java.io.*;
import java.nio.file.*;
import java.util.regex.*;

public class DatabaseManager {
    
    private static final String FILE_PATH = "database.json";

    // The correct default structure
    private static final String DEFAULT_JSON = "{\n" +
            "  \"current_state\": {\n" +
            "    \"available_spots\": 10\n" +
            "  },\n" +
            "  \"revenue\": {\n" +
            "    \"total_earnings\": 0.0\n" +
            "  }\n" +
            "}";

    // SYNCHRONIZED: Only one thread can read/write at a time
    public synchronized static int getAvailableSpots() {
        String content = readJsonFile();
        
        Pattern pattern = Pattern.compile("\"available_spots\"\\s*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(content);
        
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        } else {
            // FAILSAFE: If not found, reset DB and return 10
            System.out.println(" Database corrupt. Resetting to defaults.");
            initializeDB();
            return 10; 
        }
    }

    public synchronized static void updateSpots(int newSpotCount) {
        String content = readJsonFile();
        // If file is empty, initialize it first
        if (!content.contains("available_spots")) {
            initializeDB();
            content = DEFAULT_JSON;
        }

        String newContent = content.replaceAll(
            "(\"available_spots\"\\s*:\\s*)(\\d+)", 
            "$1" + newSpotCount
        );
        writeJsonFile(newContent);
    }

    public synchronized static void addRevenue(double amount) {
        String content = readJsonFile();
        Pattern pattern = Pattern.compile("\"total_earnings\"\\s*:\\s*([\\d.]+)");
        Matcher matcher = pattern.matcher(content);
        
        if (matcher.find()) {
            double current = Double.parseDouble(matcher.group(1));
            String newContent = content.replaceAll(
                "(\"total_earnings\"\\s*:\\s*)([\\d.]+)", 
                "$1" + String.format("%.2f", current + amount).replace(",", ".")
            );
            writeJsonFile(newContent);
        }
    }

    // Helper: Reset file to default
    private static void initializeDB() {
        writeJsonFile(DEFAULT_JSON);
    }

    private static String readJsonFile() {
        try {
            File file = new File(FILE_PATH);
            if (!file.exists()) { return ""; }
            return new String(Files.readAllBytes(Paths.get(FILE_PATH)));
        } catch (IOException e) {
            return "";
        }
    }

    private static void writeJsonFile(String content) {
        try {
            Files.write(Paths.get(FILE_PATH), content.getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}