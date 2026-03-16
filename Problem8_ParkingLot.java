import java.util.HashMap;
import java.util.Map;

public class Problem8_ParkingLot {

    // Spot status for open addressing
    static final int EMPTY = 0;
    static final int OCCUPIED = 1;
    static final int DELETED = 2;

    // Array-based hash table with open addressing
    static int TOTAL_SPOTS = 500;
    static int[] spotStatus;
    static String[] licensePlates;
    static long[] entryTimes;
    static HashMap<String, Integer> plateToSpot = new HashMap<>();
    static int totalProbes = 0;
    static int totalParkings = 0;
    static int totalExits = 0;
    static HashMap<Integer, Integer> hourlyOccupancy = new HashMap<>();
    static double hourlyRate = 5.50;

    static void initParkingLot() {
        spotStatus = new int[TOTAL_SPOTS];
        licensePlates = new String[TOTAL_SPOTS];
        entryTimes = new long[TOTAL_SPOTS];
        for (int i = 0; i < TOTAL_SPOTS; i++) {
            spotStatus[i] = EMPTY;
            licensePlates[i] = null;
            entryTimes[i] = 0;
        }
    }

    // Hash function: licensePlate → preferred spot number
    static int hashFunction(String licensePlate) {
        int hash = 0;
        for (int i = 0; i < licensePlate.length(); i++) {
            hash = (hash * 31 + licensePlate.charAt(i)) % TOTAL_SPOTS;
        }
        if (hash < 0) hash += TOTAL_SPOTS;
        return hash;
    }

    // Linear probing: spot, spot+1, spot+2, ...
    static int parkVehicle(String licensePlate) {
        if (plateToSpot.containsKey(licensePlate)) {
            System.out.println("parkVehicle(\"" + licensePlate + "\") → Already parked at spot #" + plateToSpot.get(licensePlate));
            return -1;
        }

        int preferredSpot = hashFunction(licensePlate);
        int currentSpot = preferredSpot;
        int probes = 0;
        StringBuilder probeDetail = new StringBuilder();

        while (spotStatus[currentSpot] == OCCUPIED) {
            if (probes == 0) probeDetail.append("Spot #" + currentSpot + "... occupied");
            else probeDetail.append("... occupied");
            currentSpot = (currentSpot + 1) % TOTAL_SPOTS;
            probes++;
            if (probes >= TOTAL_SPOTS) {
                System.out.println("parkVehicle(\"" + licensePlate + "\") → Parking lot is FULL!");
                return -1;
            }
        }

        spotStatus[currentSpot] = OCCUPIED;
        licensePlates[currentSpot] = licensePlate;
        entryTimes[currentSpot] = System.currentTimeMillis();
        plateToSpot.put(licensePlate, currentSpot);
        totalParkings++;
        totalProbes += probes;

        int hour = (int) ((System.currentTimeMillis() / 3600000) % 24);
        hourlyOccupancy.put(hour, hourlyOccupancy.getOrDefault(hour, 0) + 1);

        if (probes == 0) System.out.println("parkVehicle(\"" + licensePlate + "\") → Assigned spot #" + currentSpot + " (" + probes + " probes)");
        else System.out.println("parkVehicle(\"" + licensePlate + "\") → " + probeDetail + "... Spot #" + currentSpot + " (" + probes + " probes)");
        return currentSpot;
    }

    static void exitVehicle(String licensePlate) {
        Integer spot = plateToSpot.get(licensePlate);
        if (spot == null) {
            System.out.println("exitVehicle(\"" + licensePlate + "\") → Vehicle not found!");
            return;
        }

        long durationMs = System.currentTimeMillis() - entryTimes[spot];
        spotStatus[spot] = DELETED;
        licensePlates[spot] = null;
        entryTimes[spot] = 0;
        plateToSpot.remove(licensePlate);
        totalExits++;

        long durationMinutes = Math.max(durationMs / 60000, 1);
        long hours = durationMinutes / 60;
        long minutes = durationMinutes % 60;
        double fee = Math.max(Math.ceil(durationMinutes / 60.0) * hourlyRate, hourlyRate);

        System.out.println("exitVehicle(\"" + licensePlate + "\") → Spot #" + spot + " freed, Duration: " + hours + "h " + minutes + "m, Fee: $" + String.format("%.2f", fee));
    }

    static int findNearestSpot() {
        for (int i = 0; i < TOTAL_SPOTS; i++) {
            if (spotStatus[i] != OCCUPIED) return i;
        }
        return -1;
    }

    static int getCurrentOccupancy() {
        int count = 0;
        for (int i = 0; i < TOTAL_SPOTS; i++) {
            if (spotStatus[i] == OCCUPIED) count++;
        }
        return count;
    }

    static void getStatistics() {
        int occupancy = getCurrentOccupancy();
        double avgProbes = totalParkings > 0 ? (double) totalProbes / totalParkings : 0;
        int peakHour = -1;
        int peakCount = 0;
        for (Map.Entry<Integer, Integer> entry : hourlyOccupancy.entrySet()) {
            if (entry.getValue() > peakCount) { peakCount = entry.getValue(); peakHour = entry.getKey(); }
        }

        System.out.println("\ngetStatistics() →");
        System.out.println("  Occupancy: " + String.format("%.0f", (occupancy * 100.0) / TOTAL_SPOTS) + "% (" + occupancy + "/" + TOTAL_SPOTS + " spots)");
        System.out.println("  Avg Probes: " + String.format("%.1f", avgProbes));
        if (peakHour >= 0) System.out.println("  Peak Hour: " + peakHour + ":00 - " + (peakHour + 1) + ":00");
        System.out.println("  Total Vehicles Parked: " + totalParkings);
        System.out.println("  Total Vehicles Exited: " + totalExits);
        System.out.println("  Load Factor: " + String.format("%.2f", (double) occupancy / TOTAL_SPOTS));
        System.out.println("  Nearest Available Spot: #" + findNearestSpot());
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Parking Lot Management with Open Addressing ===\n");
        initParkingLot();

        parkVehicle("ABC-1234");
        parkVehicle("ABC-1235");
        parkVehicle("XYZ-9999");
        parkVehicle("DEF-5678");
        parkVehicle("GHI-9012");
        System.out.println();

        Thread.sleep(100);
        exitVehicle("ABC-1234");
        System.out.println();

        parkVehicle("NEW-0001");
        System.out.println();

        System.out.println("--- Parking 200 more vehicles ---");
        for (int i = 0; i < 200; i++) {
            String plate = String.format("CAR-%04d", i);
            int currentSpot = hashFunction(plate);
            int probes = 0;
            while (spotStatus[currentSpot] == OCCUPIED) {
                currentSpot = (currentSpot + 1) % TOTAL_SPOTS;
                probes++;
                if (probes >= TOTAL_SPOTS) break;
            }
            if (probes < TOTAL_SPOTS) {
                spotStatus[currentSpot] = OCCUPIED;
                licensePlates[currentSpot] = plate;
                entryTimes[currentSpot] = System.currentTimeMillis();
                plateToSpot.put(plate, currentSpot);
                totalParkings++;
                totalProbes += probes;
            }
        }
        System.out.println("200 vehicles parked successfully.");
        getStatistics();

        System.out.println("\n--- Demonstrating Probe Count vs Load Factor ---");
        for (int i = 0; i < 50; i++) {
            String plate = "TEST-" + String.format("%04d", i);
            if (!plateToSpot.containsKey(plate)) {
                if (parkVehicle(plate) == -1) break;
            }
        }
        getStatistics();
    }
}
