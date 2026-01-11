import java.util.concurrent.Semaphore;

public class ParkingLot {
    
    private final Semaphore semaphore;
    private final double hourlyRate = 5.0;
    
    // Track which spots are taken (true = occupied)
    private final boolean[] spotStates = new boolean[10];

    public ParkingLot() {
        int spots = DatabaseManager.getAvailableSpots();
        this.semaphore = new Semaphore(spots, true); 
    }

    public int tryToPark(int carId) {
        try {
            System.out.println("Car " + carId + " is waiting...");
            semaphore.acquire(); // Blocks here if full
            
            // Find the first empty spot to assign to this car
            int assignedSpot = findAndOccupySpot(); 
            
            // VISUAL UPDATE: Turn the spot RED
            ParkingInterface.parkCar(assignedSpot, carId);
            
            updateDatabase(-1);
            return assignedSpot; // Return the spot ID so the car remembers it

        } catch (InterruptedException e) {
            return -1;
        }
    }

    public void leave(int carId, int spotId, long durationInMillis) {
        
        // VISUAL UPDATE: Turn the spot GREEN
        ParkingInterface.removeCar(spotId);
        releaseSpot(spotId);

        semaphore.release();
        updateDatabase(1);

        double cost = (durationInMillis / 1000.0) * hourlyRate;
        System.out.println("Car " + carId + " paid $" + String.format("%.2f", cost));
        DatabaseManager.addRevenue(cost);
    }

    // Helper to find a free index (Synchronized to prevent double booking)
    private synchronized int findAndOccupySpot() {
        for (int i = 0; i < spotStates.length; i++) {
            if (!spotStates[i]) { // If false (empty)
                spotStates[i] = true;
                return i;
            }
        }
        return -1; // Should never happen if semaphore works
    }

    private synchronized void releaseSpot(int i) {
        if (i >= 0 && i < spotStates.length) {
            spotStates[i] = false;
        }
    }

    private void updateDatabase(int change) {
        int current = DatabaseManager.getAvailableSpots();
        DatabaseManager.updateSpots(current + change);
    }
}