package swingView;

import javax.swing.*;
import java.awt.*;
import db.DBConnection;
import dao.CoworkerDao;
import model.CoworkerModel;
import java.sql.Connection;

public class LoginView extends JPanel {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton goToSignupButton;

    private MainAuthFrame parent;

    public LoginView(MainAuthFrame parent) {
        this.parent = parent;

        setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());
        
        // Create main card panel
        JPanel cardPanel = new JPanel();
        cardPanel.setBackground(AppTheme.SURFACE);
        cardPanel.setLayout(new GridBagLayout());
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            new AppTheme.RoundedBorder(AppTheme.BORDER_COLOR, AppTheme.BORDER_RADIUS),
            BorderFactory.createEmptyBorder(40, 40, 40, 40)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Title
        JLabel titleLabel = AppTheme.createTitleLabel("Welcome Back");
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        cardPanel.add(titleLabel, gbc);
        
        // Subtitle
        JLabel subtitleLabel = AppTheme.createMutedLabel("Sign in to your account");
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 30, 0);
        cardPanel.add(subtitleLabel, gbc);

        // Email label
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 0;
        gbc.insets = new Insets(8, 0, 4, 0);
        JLabel emailLabel = AppTheme.createHeadingLabel("Email");
        cardPanel.add(emailLabel, gbc);

        // Email field
        emailField = AppTheme.createTextField(20);
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 16, 0);
        cardPanel.add(emailField, gbc);

        // Password label
        gbc.gridy = 4;
        gbc.weightx = 0;
        gbc.insets = new Insets(8, 0, 4, 0);
        JLabel passwordLabel = AppTheme.createHeadingLabel("Password");
        cardPanel.add(passwordLabel, gbc);

        // Password field
        passwordField = AppTheme.createPasswordField(20);
        gbc.gridy = 5;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 24, 0);
        cardPanel.add(passwordField, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        buttonPanel.setOpaque(false);
        
        loginButton = AppTheme.createPrimaryButton("Sign In");
        goToSignupButton = AppTheme.createSecondaryButton("Sign Up");
        
        buttonPanel.add(loginButton);
        buttonPanel.add(goToSignupButton);

        gbc.gridy = 6;
        gbc.insets = new Insets(8, 0, 0, 0);
        cardPanel.add(buttonPanel, gbc);

        // Add card to main panel
        add(cardPanel);

        loginButton.addActionListener(e -> login());
        goToSignupButton.addActionListener(e -> parent.showPage("signup"));
    }

    private void login() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        if (email.equals("admin") && password.equals("admin")) {
            JOptionPane.showMessageDialog(this, "Welcome Admin!");
            
            // Open admin panel
            AdminView adminView = new AdminView();
            adminView.setVisible(true);
            
            // Clear fields
            emailField.setText("");
            passwordField.setText("");
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            CoworkerDao dao = new CoworkerDao(conn);

            CoworkerModel coworker = new CoworkerModel();
            coworker.setEmail(email);
            coworker.setPassword(password);

            if (dao.login(coworker)) {
                // Fetch full user details
                CoworkerModel loggedInUser = dao.getCoworkerBy("email", email);
                if (loggedInUser != null) {
                    JOptionPane.showMessageDialog(this, "Login successful!");
                    
                    // Close auth frame
                    SwingUtilities.getWindowAncestor(this).dispose();
                    
                    // Route to appropriate dashboard based on role
                    String role = loggedInUser.getRole();
                    if (role == null) role = "worker"; // default to worker if null
                    
                    switch (role.toLowerCase()) {
                        case "admin":
                            new AdminView(); // Admin goes to AdminView
                            break;
                        case "manager":
                            new ManagerDashboard(loggedInUser); // Manager gets full control
                            break;
                        case "worker":
                        default:
                            new CoworkerDashboard(loggedInUser); // Worker gets read-only calendar
                            break;
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Error fetching user details");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email or password");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}