package swingView;

import javax.swing.*;
import java.awt.*;
import dao.CoworkerDao;
import db.DBConnection;
import model.CoworkerModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

public class SignupView extends JPanel {

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JPasswordField passwordField;

    private JComboBox<String> departmentBox;
    private JComboBox<String> roleBox;

    private JButton signupButton;
    private JButton backButton;

    private MainAuthFrame parent;
    
    // Map to store department name -> department ID
    private Map<String, Integer> departmentMap = new HashMap<>();

    public SignupView(MainAuthFrame parent) {
        this.parent = parent;

        setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());

        // Create main card panel
        JPanel cardPanel = new JPanel();
        cardPanel.setBackground(AppTheme.SURFACE);
        cardPanel.setLayout(new GridBagLayout());
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            new AppTheme.RoundedBorder(AppTheme.BORDER_COLOR, AppTheme.BORDER_RADIUS),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = AppTheme.createTitleLabel("Create Account");
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        cardPanel.add(titleLabel, gbc);
        
        // Subtitle
        JLabel subtitleLabel = AppTheme.createMutedLabel("Fill in your information to get started");
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        cardPanel.add(subtitleLabel, gbc);

        // First Name
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(4, 0, 2, 0);
        cardPanel.add(AppTheme.createHeadingLabel("First Name"), gbc);
        
        firstNameField = AppTheme.createTextField(15);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 8, 0);
        cardPanel.add(firstNameField, gbc);

        // Last Name
        gbc.gridy = 4;
        gbc.insets = new Insets(4, 0, 2, 0);
        cardPanel.add(AppTheme.createHeadingLabel("Last Name"), gbc);
        
        lastNameField = AppTheme.createTextField(15);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 8, 0);
        cardPanel.add(lastNameField, gbc);

        // Email
        gbc.gridy = 6;
        gbc.insets = new Insets(4, 0, 2, 0);
        cardPanel.add(AppTheme.createHeadingLabel("Email"), gbc);
        
        emailField = AppTheme.createTextField(15);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 8, 0);
        cardPanel.add(emailField, gbc);

        // Password
        gbc.gridy = 8;
        gbc.insets = new Insets(4, 0, 2, 0);
        cardPanel.add(AppTheme.createHeadingLabel("Password"), gbc);
        
        passwordField = AppTheme.createPasswordField(15);
        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 8, 0);
        cardPanel.add(passwordField, gbc);

        // Department and Role row
        JPanel selectionPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        selectionPanel.setOpaque(false);
        
        JPanel deptPanel = new JPanel(new BorderLayout(0, 4));
        deptPanel.setOpaque(false);
        deptPanel.add(AppTheme.createHeadingLabel("Department"), BorderLayout.NORTH);
        departmentBox = new JComboBox<>();
        AppTheme.styleComboBox(departmentBox);
        deptPanel.add(departmentBox, BorderLayout.CENTER);
        
        JPanel rolePanel = new JPanel(new BorderLayout(0, 4));
        rolePanel.setOpaque(false);
        rolePanel.add(AppTheme.createHeadingLabel("Role"), BorderLayout.NORTH);
        roleBox = new JComboBox<>(new String[]{"worker", "manager"});
        AppTheme.styleComboBox(roleBox);
        rolePanel.add(roleBox, BorderLayout.CENTER);
        
        selectionPanel.add(deptPanel);
        selectionPanel.add(rolePanel);
        
        gbc.gridy = 10;
        gbc.insets = new Insets(8, 0, 16, 0);
        cardPanel.add(selectionPanel, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        buttonPanel.setOpaque(false);
        
        backButton = AppTheme.createSecondaryButton("Back");
        signupButton = AppTheme.createSuccessButton("Sign Up");
        
        buttonPanel.add(backButton);
        buttonPanel.add(signupButton);

        gbc.gridy = 11;
        gbc.insets = new Insets(8, 0, 0, 0);
        cardPanel.add(buttonPanel, gbc);

        // Add card to main panel
        add(cardPanel);

        backButton.addActionListener(e -> parent.showPage("login"));
        signupButton.addActionListener(e -> signup());
        
        // Load departments after components are initialized
        loadDepartments();
    }

    private void loadDepartments() {
        // Guard against null departmentBox
        if (departmentBox == null) {
            return;
        }
        
        // Clear existing items and mappings
        departmentBox.removeAllItems();
        departmentMap.clear();
        
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT department_id, name FROM department ORDER BY name";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("department_id");
                String name = rs.getString("name");
                
                // Add to combobox
                departmentBox.addItem(name);
                
                // Store mapping
                departmentMap.put(name, id);
            }

            // If no departments found, add a default message
            if (departmentBox.getItemCount() == 0) {
                departmentBox.addItem("No departments available");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error loading departments: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            
           
        }
    }

    /**
     * Public method to refresh departments list.
     * Called when switching to signup view to ensure latest data.
     */
    public void refreshDepartments() {
        loadDepartments();
    }

    private void signup() {
        try (Connection conn = DBConnection.getConnection()) {
            CoworkerDao dao = new CoworkerDao(conn);

            CoworkerModel coworker = new CoworkerModel();
            coworker.setName(firstNameField.getText());
            coworker.setLastName(lastNameField.getText());
            coworker.setEmail(emailField.getText());
            coworker.setPassword(new String(passwordField.getPassword()));
            
            String selectedRole = (String) roleBox.getSelectedItem();
            coworker.setRole(selectedRole);
            
            // Get the department ID from the map
            String selectedDepartment = (String) departmentBox.getSelectedItem();
            Integer departmentId = departmentMap.get(selectedDepartment);
            
            if (departmentId != null) {
                coworker.setDepartmentId(departmentId);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Please select a valid department",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Debug output
            System.out.println("=== Signup Debug ===");
            System.out.println("Name: " + coworker.getName());
            System.out.println("Email: " + coworker.getEmail());
            System.out.println("Role: " + coworker.getRole());
            System.out.println("Role from dropdown: " + selectedRole);
            System.out.println("Department ID: " + coworker.getDepartmentId());
            System.out.println("===================");

            dao.register(coworker);

            JOptionPane.showMessageDialog(this, "Signup successful!");
            parent.showPage("login");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error during signup: " + ex.getMessage(),
                "Signup Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}