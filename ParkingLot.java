import java.util.*;
public class ParkingLot {
    static class ParkingSpot {
        String licensePlate;
        long entryTime;
        boolean occupied;
        ParkingSpot() {
            this.occupied = false;
        }
    }
    private static final int SIZE = 500;
    private ParkingSpot[] table = new ParkingSpot[SIZE];
    private int occupiedSpots = 0;
    private int totalProbes = 0;
    private int totalParks = 0;
    public ParkingLot() {
        for (int i = 0; i < SIZE; i++)
            table[i] = new ParkingSpot();
    }
    private int hash(String plate) {
        int hash = 0;
        for (char c : plate.toCharArray())
            hash += c;
        return hash % SIZE;
    }
    public void parkVehicle(String plate) {
        int index = hash(plate);
        int probes = 0;
        while (table[index].occupied) {
            index = (index + 1) % SIZE;
            probes++;
        }
        table[index].licensePlate = plate;
        table[index].entryTime = System.currentTimeMillis();
        table[index].occupied = true;
        occupiedSpots++;
        totalProbes += probes;
        totalParks++;
        System.out.println("Vehicle " + plate + " parked at spot #" + index + " (" + probes + " probes)");
    }
    public void exitVehicle(String plate) {
        int index = hash(plate);
        while (table[index].occupied) {
            if (plate.equals(table[index].licensePlate)) {
                long duration = (System.currentTimeMillis() - table[index].entryTime) / 1000;
                double fee = duration * 0.01;
                table[index].occupied = false;
                table[index].licensePlate = null;
                occupiedSpots--;
                System.out.println("Vehicle " + plate + " exited from spot #" + index + ", Duration: " + duration + "s, Fee: $" + String.format("%.2f", fee));
                return;
            }
            index = (index + 1) % SIZE;
        }
        System.out.println("Vehicle not found.");
    }
    public void getStatistics() {
        double occupancy = (occupiedSpots * 100.0) / SIZE;
        double avgProbes = totalParks == 0 ? 0 :
                (double) totalProbes / totalParks;
        System.out.println("Occupancy: " + String.format("%.2f", occupancy) + "%");
        System.out.println("Average Probes: " + String.format("%.2f", avgProbes));
    }
    public static void main(String[] args) {
        ParkingLot lot = new ParkingLot();
        lot.parkVehicle("ABC-1234");
        lot.parkVehicle("ABC-1235");
        lot.parkVehicle("XYZ-9999");
        lot.exitVehicle("ABC-1234");
        lot.getStatistics();
    }
}