import java.awt.*;
import javax.swing.*;

public class ParkingInterface extends JFrame {

    // 10 panels representing the 10 parking spots
    private static JPanel[] spots = new JPanel[10];
    private static JLabel[] carLabels = new JLabel[10];
    private static JLabel statusLabel;

    public ParkingInterface() {
        setTitle("Real-Time Parking Lot Map");
        setSize(800, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 1. Top Status Bar
        statusLabel = new JLabel("System Ready - Click Start", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(statusLabel, BorderLayout.NORTH);

        // 2. The Parking Grid (2 rows, 5 columns)
        JPanel gridPanel = new JPanel(new GridLayout(2, 5, 10, 10)); // 10px gaps
        gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        gridPanel.setBackground(Color.DARK_GRAY);

        for (int i = 0; i < 10; i++) {
            spots[i] = new JPanel();
            spots[i].setBackground(new Color(34, 139, 34)); // Start Green (Empty)
            spots[i].setLayout(new BorderLayout());
            spots[i].setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            
            // Label inside the spot
            JLabel idLabel = new JLabel("Spot " + (i + 1), SwingConstants.CENTER);
            idLabel.setForeground(Color.WHITE);
            idLabel.setFont(new Font("Arial", Font.BOLD, 14));
            
            // Car ID placeholder
            carLabels[i] = new JLabel("", SwingConstants.CENTER);
            carLabels[i].setFont(new Font("Arial", Font.BOLD, 20));
            carLabels[i].setForeground(Color.WHITE);

            spots[i].add(idLabel, BorderLayout.NORTH);
            spots[i].add(carLabels[i], BorderLayout.CENTER);
            
            gridPanel.add(spots[i]);
        }
        add(gridPanel, BorderLayout.CENTER);

        // 3. Start Button with DATABASE RESET
        JButton startBtn = new JButton("START SIMULATION");
        startBtn.setFont(new Font("Arial", Font.BOLD, 16));
        startBtn.setBackground(new Color(70, 130, 180));
        startBtn.setForeground(Color.WHITE);
        startBtn.addActionListener(e -> {
            startBtn.setEnabled(false);
            statusLabel.setText("Resetting Database & Starting...");

            // --- CRITICAL FIX: Force Database to 10 spots ---
            DatabaseManager.updateSpots(10); 
            // -----------------------------------------------

            // Run Simulation in background
            new Thread(() -> Main.main(null)).start();
        });
        add(startBtn, BorderLayout.SOUTH);

        setVisible(true);
    }

    // --- STATIC METHODS FOR THE LOGIC TO CALL ---

    public static void parkCar(int spotIndex, int carId) {
        SwingUtilities.invokeLater(() -> {
            if (spotIndex >= 0 && spotIndex < 10) {
                spots[spotIndex].setBackground(new Color(178, 34, 34)); // Turn RED
                carLabels[spotIndex].setText("Car " + carId);
                statusLabel.setText("Car " + carId + " entered Spot " + (spotIndex + 1));
            }
        });
    }

    public static void removeCar(int spotIndex) {
        SwingUtilities.invokeLater(() -> {
            if (spotIndex >= 0 && spotIndex < 10) {
                spots[spotIndex].setBackground(new Color(34, 139, 34)); // Turn GREEN
                carLabels[spotIndex].setText("");
                statusLabel.setText("Spot " + (spotIndex + 1) + " is now free.");
            }
        });
    }

    public static void main(String[] args) {
        // Use invokeLater to ensure GUI is created on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new ParkingInterface());
    }
}