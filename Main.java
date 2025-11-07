import javax.swing.JFrame;

public class Main {
    public static void main(String[] args) {
        // Create the main game window (the frame)
        JFrame frame = new JFrame("Run and Chase Game");
        
        // Add our game panel to the window
        frame.add(new GamePanel());
        
        // Standard window setup
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack(); // Sizes the window to fit the preferred size of GamePanel
        frame.setLocationRelativeTo(null); // Centers the window on the screen
        frame.setVisible(true);
    }
}