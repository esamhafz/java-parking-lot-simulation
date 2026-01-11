import java.util.Random;

public class Car extends Thread {
    
    private final int carId;
    private final ParkingLot parkingLot; 
    private final int parkingDuration;

    public Car(int id, ParkingLot lot) {
        this.carId = id;
        this.parkingLot = lot;
        this.parkingDuration = new Random().nextInt(4000) + 1000; 
    }

    @Override
    public void run() {
        try {
            // 1. Attempt to park
            // We now get a spot ID back (0-9) instead of just boolean
            int spotId = parkingLot.tryToPark(carId);

            if (spotId != -1) {
                // SUCCESS
                Thread.sleep(parkingDuration);
                
                // LEAVE (Pass the spot ID back so we know which one to turn green)
                parkingLot.leave(carId, spotId, parkingDuration);
            } else {
                // FAILED (Should not happen with semaphore wait)
                System.out.println("Car " + carId + " gave up.");
            }

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}