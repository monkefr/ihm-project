package swingView;

import dao.CoworkerDao;
import dao.DepartmentDao;
import db.DBConnection;
import model.CoworkerModel;
import model.DepartmentModel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.util.List;

public class AdminView extends JFrame {
    
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JTable workersTable;
    private JTable departmentsTable;
    private DefaultTableModel workersTableModel;
    private DefaultTableModel departmentsTableModel;
    
    private JComboBox<String> departmentFilterBox;
    
    // Sidebar buttons
    private AppTheme.SidebarButton workersBtn;
    private AppTheme.SidebarButton departmentsBtn;
    
    public AdminView() {
        setTitle("Admin Panel");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Main layout
        setLayout(new BorderLayout());
        
        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(AppTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(250, getHeight()));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        
        // Sidebar Title
        JLabel brandLabel = new JLabel("Admin Panel");
        brandLabel.setFont(AppTheme.FONT_TITLE);
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brandLabel);
        sidebar.add(Box.createVerticalStrut(40));
        
        // Navigation Buttons
        workersBtn = AppTheme.createSidebarButton("Workers", true);
        departmentsBtn = AppTheme.createSidebarButton("Departments", false);
        
        workersBtn.addActionListener(e -> switchView("workers"));
        departmentsBtn.addActionListener(e -> switchView("departments"));
        
        sidebar.add(workersBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(departmentsBtn);
        
        // Spacer to push logout to bottom
        sidebar.add(Box.createVerticalGlue());
        
        JButton logoutBtn = AppTheme.createSidebarButton("Logout", false);
        logoutBtn.addActionListener(e -> {
            dispose();
            new MainAuthFrame();
        });
        sidebar.add(logoutBtn);
        
        add(sidebar, BorderLayout.WEST);
        
        // Content Area
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(AppTheme.BACKGROUND);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        contentPanel.add(createWorkersPanel(), "workers");
        contentPanel.add(createDepartmentsPanel(), "departments");
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Load initial data
        loadWorkers();
        loadDepartments();
        
        setVisible(true);
    }
    
    private void switchView(String viewName) {
        cardLayout.show(contentPanel, viewName);
        
        // Update button states
        workersBtn.setActive(viewName.equals("workers"));
        departmentsBtn.setActive(viewName.equals("departments"));
    }
    
    private void updateSidebarButtonState(JButton btn, boolean isActive) {
        // Deprecated, using SidebarButton.setActive()
    }
    
    // ==================== WORKERS TAB ====================
    private JPanel createWorkersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(AppTheme.SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Top filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(AppTheme.SURFACE);
        filterPanel.add(AppTheme.createHeadingLabel("Filter by Department:"));
        departmentFilterBox = new JComboBox<>();
        AppTheme.styleComboBox(departmentFilterBox);
        departmentFilterBox.setPreferredSize(new Dimension(200, 32));
        departmentFilterBox.addItem("All Departments");
        loadDepartmentFilter();
        departmentFilterBox.addActionListener(e -> filterWorkers());
        filterPanel.add(departmentFilterBox);
        
        JButton refreshBtn = AppTheme.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadWorkers());
        filterPanel.add(refreshBtn);
        
        panel.add(filterPanel, BorderLayout.NORTH);
        
        // Workers table
        String[] columnNames = {"ID", "First Name", "Last Name", "Email", "Department", "Role"};
        workersTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        workersTable = new JTable(workersTableModel);
        workersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        workersTable.setRowHeight(36);
        workersTable.setFont(AppTheme.FONT_BODY);
        workersTable.getTableHeader().setFont(AppTheme.FONT_HEADING);
        workersTable.getTableHeader().setBackground(AppTheme.TABLE_HEADER);
        workersTable.setGridColor(AppTheme.BORDER_COLOR);
        workersTable.setSelectionBackground(AppTheme.PRIMARY_LIGHT);
        
        JScrollPane scrollPane = new JScrollPane(workersTable);
        scrollPane.setBorder(new AppTheme.RoundedBorder(AppTheme.BORDER_COLOR, AppTheme.BORDER_RADIUS));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Bottom button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(AppTheme.SURFACE);
        
        JButton deleteWorkerBtn = AppTheme.createDangerButton("Delete Worker");
        deleteWorkerBtn.addActionListener(e -> deleteSelectedWorker());
        buttonPanel.add(deleteWorkerBtn);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadDepartmentFilter() {
        // Clear existing items except "All Departments"
        departmentFilterBox.removeAllItems();
        departmentFilterBox.addItem("All Departments");
        
        try (Connection conn = DBConnection.getConnection()) {
            DepartmentDao dao = new DepartmentDao(conn);
            List<DepartmentModel> departments = dao.getAllDepartments();
            
            for (DepartmentModel dept : departments) {
                departmentFilterBox.addItem(dept.getName());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error loading departments: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadWorkers() {
        workersTableModel.setRowCount(0);
        
        try (Connection conn = DBConnection.getConnection()) {
            CoworkerDao coworkerDao = new CoworkerDao(conn);
            DepartmentDao deptDao = new DepartmentDao(conn);
            
            List<CoworkerModel> workers = coworkerDao.getAllCoworkers();
            
            for (CoworkerModel worker : workers) {
                String deptName = "N/A";
                if (worker.getDepartmentId() > 0) {
                    DepartmentModel dept = deptDao.getDepartmentById(worker.getDepartmentId());
                    if (dept != null) {
                        deptName = dept.getName();
                    }
                }
                
                workersTableModel.addRow(new Object[]{
                    worker.getCoworkerId(),
                    worker.getName(),
                    worker.getLastName(),
                    worker.getEmail(),
                    deptName,
                    worker.getRole()
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error loading workers: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void filterWorkers() {
        String selectedDept = (String) departmentFilterBox.getSelectedItem();
        
        if (selectedDept == null || selectedDept.equals("All Departments")) {
            loadWorkers();
            return;
        }
        
        workersTableModel.setRowCount(0);
        
        try (Connection conn = DBConnection.getConnection()) {
            CoworkerDao coworkerDao = new CoworkerDao(conn);
            DepartmentDao deptDao = new DepartmentDao(conn);
            
            List<CoworkerModel> workers = coworkerDao.getAllCoworkers();
            
            for (CoworkerModel worker : workers) {
                if (worker.getDepartmentId() > 0) {
                    DepartmentModel dept = deptDao.getDepartmentById(worker.getDepartmentId());
                    if (dept != null && dept.getName().equals(selectedDept)) {
                        workersTableModel.addRow(new Object[]{
                            worker.getCoworkerId(),
                            worker.getName(),
                            worker.getLastName(),
                            worker.getEmail(),
                            dept.getName(),
                            worker.getRole()
                        });
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error filtering workers: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteSelectedWorker() {
        int selectedRow = workersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a worker to delete",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int workerId = (int) workersTableModel.getValueAt(selectedRow, 0);
        String workerName = workersTableModel.getValueAt(selectedRow, 1) + " " + 
                           workersTableModel.getValueAt(selectedRow, 2);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete " + workerName + "?",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection()) {
                CoworkerDao dao = new CoworkerDao(conn);
                dao.deleteCoworker(workerId);
                JOptionPane.showMessageDialog(this, "Worker deleted successfully!");
                loadWorkers();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error deleting worker: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // ==================== DEPARTMENTS TAB ====================
    private JPanel createDepartmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(AppTheme.SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Departments table
        String[] columnNames = {"ID", "Department Name"};
        departmentsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        departmentsTable = new JTable(departmentsTableModel);
        departmentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        departmentsTable.setRowHeight(36);
        departmentsTable.setFont(AppTheme.FONT_BODY);
        departmentsTable.getTableHeader().setFont(AppTheme.FONT_HEADING);
        departmentsTable.getTableHeader().setBackground(AppTheme.TABLE_HEADER);
        departmentsTable.setGridColor(AppTheme.BORDER_COLOR);
        departmentsTable.setSelectionBackground(AppTheme.PRIMARY_LIGHT);
        
        JScrollPane scrollPane = new JScrollPane(departmentsTable);
        scrollPane.setBorder(new AppTheme.RoundedBorder(AppTheme.BORDER_COLOR, AppTheme.BORDER_RADIUS));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(AppTheme.SURFACE);
        
        JButton addBtn = AppTheme.createSuccessButton("+ Add");
        addBtn.addActionListener(e -> addDepartment());
        buttonPanel.add(addBtn);
        
        JButton editBtn = AppTheme.createPrimaryButton("Edit");
        editBtn.addActionListener(e -> editSelectedDepartment());
        buttonPanel.add(editBtn);
        
        JButton deleteBtn = AppTheme.createDangerButton("Delete");
        deleteBtn.addActionListener(e -> deleteSelectedDepartment());
        buttonPanel.add(deleteBtn);
        
        JButton refreshBtn = AppTheme.createSecondaryButton("⟳ Refresh");
        refreshBtn.addActionListener(e -> loadDepartments());
        buttonPanel.add(refreshBtn);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadDepartments() {
        departmentsTableModel.setRowCount(0);
        
        try (Connection conn = DBConnection.getConnection()) {
            DepartmentDao dao = new DepartmentDao(conn);
            List<DepartmentModel> departments = dao.getAllDepartments();
            
            for (DepartmentModel dept : departments) {
                departmentsTableModel.addRow(new Object[]{
                    dept.getDepartmentId(),
                    dept.getName()
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error loading departments: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void addDepartment() {
        JTextField nameField = new JTextField(20);
        
        JPanel inputPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        inputPanel.add(new JLabel("Department Name:"));
        inputPanel.add(nameField);
        
        int result = JOptionPane.showConfirmDialog(this, inputPanel, 
            "Add New Department", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Department name is required",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            try (Connection conn = DBConnection.getConnection()) {
                DepartmentDao departmentDao = new DepartmentDao(conn);
                DepartmentModel dept = new DepartmentModel();
                dept.setName(name);
                
                departmentDao.createDepartment(dept);

                JOptionPane.showMessageDialog(this, "Department added successfully!");
                loadDepartments();
                loadDepartmentFilter();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error adding department: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void editSelectedDepartment() {
        int selectedRow = departmentsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a department to edit",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int deptId = (int) departmentsTableModel.getValueAt(selectedRow, 0);
        String currentName = (String) departmentsTableModel.getValueAt(selectedRow, 1);
        
        JTextField nameField = new JTextField(currentName, 20);
        
        JPanel inputPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        inputPanel.add(new JLabel("Department Name:"));
        inputPanel.add(nameField);
        
        int result = JOptionPane.showConfirmDialog(this, inputPanel, 
            "Edit Department", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Department name is required",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            try (Connection conn = DBConnection.getConnection()) {
                DepartmentDao dao = new DepartmentDao(conn);
                DepartmentModel dept = new DepartmentModel();
                dept.setDepartmentId(deptId);
                dept.setName(name);
                
                dao.updateDepartment(dept);
                JOptionPane.showMessageDialog(this, "Department updated successfully!");
                loadDepartments();
                loadDepartmentFilter();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error updating department: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void deleteSelectedDepartment() {
        int selectedRow = departmentsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a department to delete",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int deptId = (int) departmentsTableModel.getValueAt(selectedRow, 0);
        String deptName = (String) departmentsTableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete " + deptName + "?\nThis may affect workers in this department.",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection()) {
                DepartmentDao dao = new DepartmentDao(conn);
                dao.deleteDepartment(deptId);
                JOptionPane.showMessageDialog(this, "Department deleted successfully!");
                loadDepartments();
                loadDepartmentFilter();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error deleting department: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}