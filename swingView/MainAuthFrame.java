package swingView;

import javax.swing.*;
import java.awt.*;

public class MainAuthFrame extends JFrame {
    
    private final CardLayout cardLayout;
    private final JPanel mainPanel;
    
    private final LoginView loginView;
    private final SignupView signupView;
    
    public MainAuthFrame() {
        setTitle("Task Management System");
        setSize(520, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Apply theme styling
        getContentPane().setBackground(AppTheme.BACKGROUND);
        
        // Initialize CardLayout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(AppTheme.BACKGROUND);
        
        // Create views
        loginView = new LoginView(this);
        signupView = new SignupView(this);
        
        // Add views to card layout
        mainPanel.add(loginView, "login");
        mainPanel.add(signupView, "signup");
        
        // Add main panel to frame
        add(mainPanel);
        
        // Show login page by default
        showPage("login");
        
        setVisible(true);
    }
    
    /**
     * Switches the visible page in the CardLayout.
     * 
     * @param pageName The name of the page to display.
     */
    public void showPage(String pageName) {
        // Check if the page exists before switching
        if (pageName.equals("login") || pageName.equals("signup")) {
            // Refresh departments when showing signup page
            if (pageName.equals("signup")) {
                signupView.refreshDepartments();
            }
            cardLayout.show(mainPanel, pageName);
        } else {
            System.err.println("Error: Page '" + pageName + "' does not exist.");
        }
    }
}
           