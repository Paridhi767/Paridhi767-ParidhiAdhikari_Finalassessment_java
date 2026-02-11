import gui.LoginFrame;
import javax.swing.*;

/**
 * Main entry point for the Quiz Competition Application.
 * Launches the GUI directly.
 * 
 * For console-based competitor lookup, run Manager class instead.
 * 
 * @author PA
 * @version 1.0
 */
public class Main {
    
    public static void main(String[] args) {
        System.out.println("Launching GUI Application...");
        System.out.println();
        
        // Set Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Use default
        }
        
        // Launch GUI directly
        SwingUtilities.invokeLater(() -> {
            new LoginFrame();
        });
    }
}
