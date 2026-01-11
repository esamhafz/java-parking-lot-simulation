public class Main {
    
    public static void main(String[] args) {
        System.out.println("=== 🅿  PARKING LOT SYSTEM STARTED ===");
        
        ParkingLot parkingLot = new ParkingLot();
        
        int numberOfCars = 15; 
        

        for (int i = 1; i <= numberOfCars; i++) {
            Car car = new Car(i, parkingLot);
            car.start(); 
            
            try {
                Thread.sleep(200); 
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}