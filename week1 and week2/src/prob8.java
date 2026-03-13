import java.util.*;

class Vehicle {
    String licensePlate;
    long entryTime;

    public Vehicle(String licensePlate) {
        this.licensePlate = licensePlate;
        this.entryTime = System.currentTimeMillis();
    }
}

class ParkingSpot {
    Vehicle vehicle;
    boolean deleted;

    public ParkingSpot() {
        vehicle = null;
        deleted = false;
    }

    public boolean isEmpty() {
        return vehicle == null;
    }
}

public class prob8 {

    private ParkingSpot[] spots;
    private final int CAPACITY = 500;

    private int totalProbes = 0;
    private int totalParked = 0;
    private Map<Integer, Integer> hourlyOccupancy;

    public prob8() {
        spots = new ParkingSpot[CAPACITY];
        for (int i = 0; i < CAPACITY; i++) spots[i] = new ParkingSpot();
        hourlyOccupancy = new HashMap<>();
    }

    private int hash(String licensePlate) {
        int sum = 0;
        for (char c : licensePlate.toCharArray()) sum += c;
        return sum % CAPACITY;
    }

    public String parkVehicle(String licensePlate) {
        Vehicle vehicle = new Vehicle(licensePlate);
        int preferredSpot = hash(licensePlate);
        int probes = 0;
        int spotIndex = preferredSpot;

        while (!spots[spotIndex].isEmpty()) {
            probes++;
            spotIndex = (spotIndex + 1) % CAPACITY;
            if (probes >= CAPACITY) return "Parking Full!";
        }

        spots[spotIndex].vehicle = vehicle;
        totalProbes += probes;
        totalParked++;

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        hourlyOccupancy.put(hour, hourlyOccupancy.getOrDefault(hour, 0) + 1);

        return "Assigned spot #" + spotIndex + " (" + probes + " probes)";
    }

    public String exitVehicle(String licensePlate) {
        int preferredSpot = hash(licensePlate);
        int probes = 0;
        int spotIndex = preferredSpot;

        while (!spots[spotIndex].isEmpty()) {
            if (spots[spotIndex].vehicle.licensePlate.equals(licensePlate)) {
                Vehicle v = spots[spotIndex].vehicle;
                long durationMs = System.currentTimeMillis() - v.entryTime;
                double durationHours = durationMs / (1000.0 * 60 * 60);
                double fee = Math.round(durationHours * 5 * 100.0) / 100.0; // $5 per hour
                spots[spotIndex].vehicle = null;
                totalParked--;
                return "Spot #" + spotIndex + " freed, Duration: " +
                        String.format("%.2f h, Fee: $%.2f", durationHours, fee);
            }
            probes++;
            spotIndex = (spotIndex + 1) % CAPACITY;
            if (probes >= CAPACITY) return "Vehicle not found!";
        }
        return "Vehicle not found!";
    }

    public void getStatistics() {
        double occupancy = (totalParked * 100.0) / CAPACITY;
        double avgProbes = totalParked == 0 ? 0 : (totalProbes * 1.0) / totalParked;

        int peakHour = hourlyOccupancy.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse(-1);

        System.out.printf("Occupancy: %.1f%%, Avg Probes: %.2f, Peak Hour: %d:00-%d:00\n",
                occupancy, avgProbes, peakHour, peakHour + 1);
    }

    public static void main(String[] args) {
        prob8 lot = new prob8();

        System.out.println(lot.parkVehicle("ABC-1234"));
        System.out.println(lot.parkVehicle("ABC-1235"));
        System.out.println(lot.parkVehicle("XYZ-9999"));

        System.out.println(lot.exitVehicle("ABC-1234"));

        lot.getStatistics();
    }
}