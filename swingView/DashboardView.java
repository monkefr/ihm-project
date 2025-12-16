package swingView;

import dao.TaskDao;
import db.DBConnection;
import java.awt.*;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.CoworkerModel;
import model.TaskModel;

public class DashboardView extends JFrame {
    
    private CoworkerModel currentUser;
    
    // Calendar components
    private JTable calendarTable;
    private DefaultTableModel calendarModel;
    private JLabel monthYearLabel;
    private YearMonth currentMonth;
    
    // View toggle
    private JComboBox<String> viewModeBox;
    private String currentViewMode = "Month"; // Month, Week, Day
    
    // Task list panel
    private JList<String> taskList;
    private DefaultListModel<String> taskListModel;
    private List<TaskModel> currentTasks;
    
    // Buttons
    private JButton addTaskBtn;
    private JButton editTaskBtn;
    private JButton deleteTaskBtn;
    private JButton askHelpBtn;
    private JButton refreshBtn;
    
    public DashboardView(CoworkerModel user) {
        this.currentUser = user;
        this.currentMonth = YearMonth.now();
        this.currentTasks = new ArrayList<>();
        
        setTitle("Agenda Dashboard - " + user.getName() + " " + user.getLastName() + " (" + user.getRole() + ")");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
        loadTasks();
        updateCalendar();
        
        setVisible(true);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // Top panel - navigation and controls
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);
        
        // Center - Calendar view
        JPanel calendarPanel = createCalendarPanel();
        
        // Right - Task list and actions
        JPanel taskPanel = createTaskPanel();
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, calendarPanel, taskPanel);
        splitPane.setDividerLocation(750);
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Left - user info
        JLabel userInfoLabel = new JLabel("Welcome, " + currentUser.getName() + " | Role: " + currentUser.getRole() + 
                                           " | Dept ID: " + currentUser.getDepartmentId());
        userInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(userInfoLabel, BorderLayout.WEST);
        
        // Center - Month navigation
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton prevBtn = new JButton("◄ Previous");
        monthYearLabel = new JLabel();
        updateMonthYearLabel();
        monthYearLabel.setFont(new Font("Arial", Font.BOLD, 16));
        JButton nextBtn = new JButton("Next ►");
        
        prevBtn.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            updateCalendar();
        });
        
        nextBtn.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            updateCalendar();
        });
        
        navPanel.add(prevBtn);
        navPanel.add(Box.createHorizontalStrut(20));
        navPanel.add(monthYearLabel);
        navPanel.add(Box.createHorizontalStrut(20));
        navPanel.add(nextBtn);
        panel.add(navPanel, BorderLayout.CENTER);
        
        // Right - view mode selector
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.add(new JLabel("View:"));
        viewModeBox = new JComboBox<>(new String[]{"Month", "Week", "Day"});
        viewModeBox.addActionListener(e -> {
            currentViewMode = (String) viewModeBox.getSelectedItem();
            updateCalendar();
        });
        rightPanel.add(viewModeBox);
        
        refreshBtn = new JButton("⟳ Refresh");
        refreshBtn.addActionListener(e -> {
            loadTasks();
            updateCalendar();
        });
        rightPanel.add(refreshBtn);
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            new MainAuthFrame();
        });
        rightPanel.add(logoutBtn);
        
        panel.add(rightPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createCalendarPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Calendar View"));
        
        // Calendar table
        String[] columnNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        calendarModel = new DefaultTableModel(columnNames, 6) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        calendarTable = new JTable(calendarModel);
        calendarTable.setRowHeight(80);
        calendarTable.setFont(new Font("Arial", Font.PLAIN, 12));
        calendarTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Custom renderer to show day numbers and task counts
        calendarTable.setDefaultRenderer(Object.class, new CalendarCellRenderer());
        
        calendarTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = calendarTable.getSelectedRow();
                int col = calendarTable.getSelectedColumn();
                if (row >= 0 && col >= 0) {
                    Object value = calendarModel.getValueAt(row, col);
                    if (value != null && !value.toString().isEmpty()) {
                        showDayTasks(value.toString());
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(calendarTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createTaskPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Tasks"));
        
        // Task list
        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        // Add mouse listener to enable click-to-edit functionality
        taskList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 1) { // Single click
                    int index = taskList.locationToIndex(e.getPoint());
                    if (index >= 0) {
                        taskList.setSelectedIndex(index);
                        // Trigger edit dialog like clicking the edit button
                        if (currentUser.getRole() != null && currentUser.getRole().equalsIgnoreCase("manager")) {
                            showEditTaskDialog();
                        }
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(taskList);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Action buttons
        JPanel buttonPanel = new JPanel(new GridLayout(5, 1, 5, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        addTaskBtn = new JButton("➕ Add Task");
        editTaskBtn = new JButton("✏️ Edit Task");
        deleteTaskBtn = new JButton("🗑️ Delete Task");
        askHelpBtn = new JButton("🤝 Ask for Help");
        JButton viewDetailsBtn = new JButton("📋 View Details");
        
        // Enable buttons based on role
        boolean isManager = currentUser.getRole() != null && currentUser.getRole().equalsIgnoreCase("manager");
        addTaskBtn.setEnabled(isManager);
        editTaskBtn.setEnabled(isManager);
        deleteTaskBtn.setEnabled(isManager);
        
        addTaskBtn.addActionListener(e -> showAddTaskDialog());
        editTaskBtn.addActionListener(e -> showEditTaskDialog());
        deleteTaskBtn.addActionListener(e -> deleteSelectedTask());
        askHelpBtn.addActionListener(e -> showAskHelpDialog());
        viewDetailsBtn.addActionListener(e -> showTaskDetails());
        
        buttonPanel.add(addTaskBtn);
        buttonPanel.add(editTaskBtn);
        buttonPanel.add(deleteTaskBtn);
        buttonPanel.add(askHelpBtn);
        buttonPanel.add(viewDetailsBtn);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void updateMonthYearLabel() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
        monthYearLabel.setText(currentMonth.format(formatter));
    }
    
    private void updateCalendar() {
        updateMonthYearLabel();
        
        // Clear table
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 7; j++) {
                calendarModel.setValueAt("", i, j);
            }
        }
        
        LocalDate firstDay = currentMonth.atDay(1);
        int startDayOfWeek = firstDay.getDayOfWeek().getValue() % 7; // 0=Sun, 1=Mon, ...
        int daysInMonth = currentMonth.lengthOfMonth();
        
        int day = 1;
        for (int row = 0; row < 6 && day <= daysInMonth; row++) {
            for (int col = 0; col < 7 && day <= daysInMonth; col++) {
                if (row == 0 && col < startDayOfWeek) {
                    continue;
                }
                
                LocalDate date = currentMonth.atDay(day);
                long taskCount = countTasksForDate(date);
                
                String cellValue = day + (taskCount > 0 ? "\n[" + taskCount + " task" + (taskCount > 1 ? "s" : "") + "]" : "");
                calendarModel.setValueAt(cellValue, row, col);
                day++;
            }
        }
        
        calendarTable.repaint();
    }
    
    private long countTasksForDate(LocalDate date) {
        return currentTasks.stream()
            .filter(task -> task.getDueTime() != null && task.getDueTime().toLocalDate().equals(date))
            .count();
    }
    
    private void showDayTasks(String cellValue) {
        try {
            String[] lines = cellValue.split("\n");
            int day = Integer.parseInt(lines[0].trim());
            LocalDate selectedDate = currentMonth.atDay(day);
            
            taskListModel.clear();
            List<TaskModel> dayTasks = currentTasks.stream()
                .filter(task -> task.getDueTime() != null && task.getDueTime().toLocalDate().equals(selectedDate))
                .collect(Collectors.toList());
            
            if (dayTasks.isEmpty()) {
                taskListModel.addElement("No tasks for " + selectedDate);
            } else {
                for (TaskModel task : dayTasks) {
                    String taskStr = String.format("[%d] %s - Due: %s",
                        task.getTaskId(),
                        task.getTitle(),
                        task.getDueTime().format(DateTimeFormatter.ofPattern("HH:mm")));
                    taskListModel.addElement(taskStr);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    private void loadTasks() {
        currentTasks.clear();
        taskListModel.clear();
        
        try (Connection conn = DBConnection.getConnection()) {
            TaskDao taskDao = new TaskDao(conn);
            
            // Load tasks for current user's desk
            List<TaskModel> tasks = taskDao.getTasksByDeskId(currentUser.getCoworkerId());
            currentTasks.addAll(tasks);
            
            // Display all tasks in the list
            if (currentTasks.isEmpty()) {
                taskListModel.addElement("No tasks assigned");
            } else {
                for (TaskModel task : currentTasks) {
                    String taskStr = String.format("[%d] %s - %s",
                        task.getTaskId(),
                        task.getTitle(),
                        task.getDueTime().format(DateTimeFormatter.ofPattern("MMM dd, HH:mm")));
                    taskListModel.addElement(taskStr);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error loading tasks: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAddTaskDialog() {
        JDialog dialog = new JDialog(this, "Add New Task", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Task ID
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Task ID:"), gbc);
        JTextField taskIdField = new JTextField(10);
        gbc.gridx = 1;
        panel.add(taskIdField, gbc);
        
        // Title
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Title:"), gbc);
        JTextField titleField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(titleField, gbc);
        
        // Description
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Description:"), gbc);
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setLineWrap(true);
        gbc.gridx = 1;
        panel.add(new JScrollPane(descArea), gbc);
        
        // Due Date
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Due Date (yyyy-MM-dd):"), gbc);
        JTextField dueDateField = new JTextField(LocalDate.now().plusDays(7).toString(), 15);
        gbc.gridx = 1;
        panel.add(dueDateField, gbc);
        
        // Due Time
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Due Time (HH:mm):"), gbc);
        JTextField dueTimeField = new JTextField("17:00", 10);
        gbc.gridx = 1;
        panel.add(dueTimeField, gbc);
        
        // Assign to Desk ID
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Assign to Desk ID:"), gbc);
        JTextField deskIdField = new JTextField(String.valueOf(currentUser.getCoworkerId()), 10);
        gbc.gridx = 1;
        panel.add(deskIdField, gbc);
        
        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            try {
                int taskId = Integer.parseInt(taskIdField.getText().trim());
                String title = titleField.getText().trim();
                String description = descArea.getText().trim();
                LocalDate dueDate = LocalDate.parse(dueDateField.getText().trim());
                String timeStr = dueTimeField.getText().trim();
                LocalDateTime dueTime = LocalDateTime.parse(dueDate + "T" + timeStr + ":00");
                int deskId = Integer.parseInt(deskIdField.getText().trim());
                
                if (title.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Title is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                try (Connection conn = DBConnection.getConnection()) {
                    TaskDao taskDao = new TaskDao(conn);
                    TaskModel newTask = new TaskModel();
                    newTask.setTaskId(taskId);
                    newTask.setTitle(title);
                    newTask.setDescription(description);
                    newTask.setDueTime(dueTime);
                    newTask.setDeskId(deskId);
                    
                    taskDao.createNewTask(newTask);
                    JOptionPane.showMessageDialog(dialog, "Task created successfully!");
                    loadTasks();
                    updateCalendar();
                    dialog.dispose();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(dialog, "Error creating task: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input: " + ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);
        
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showEditTaskDialog() {
        String selected = taskList.getSelectedValue();
        if (selected == null || selected.equals("No tasks assigned")) {
            JOptionPane.showMessageDialog(this, "Please select a task to edit", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int taskId = Integer.parseInt(selected.substring(selected.indexOf("[") + 1, selected.indexOf("]")));
            TaskModel task = currentTasks.stream()
                .filter(t -> t.getTaskId() == taskId)
                .findFirst()
                .orElse(null);
            
            if (task == null) {
                JOptionPane.showMessageDialog(this, "Task not found", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Check if more than half time has passed
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime created = task.getCreatedAt();
            LocalDateTime due = task.getDueTime();
            
            long totalMinutes = java.time.Duration.between(created, due).toMinutes();
            long elapsedMinutes = java.time.Duration.between(created, now).toMinutes();
            
            if (elapsedMinutes > totalMinutes / 2) {
                JOptionPane.showMessageDialog(this,
                    "Cannot edit task: More than half of the due time has passed",
                    "Permission Denied",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Create full edit dialog
            JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
            
            panel.add(new JLabel("Title:"));
            JTextField titleField = new JTextField(task.getTitle());
            panel.add(titleField);
            
            panel.add(new JLabel("Description:"));
            JTextArea descArea = new JTextArea(task.getDescription(), 3, 20);
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);
            panel.add(new JScrollPane(descArea));
            
            panel.add(new JLabel("Due Date:"));
            JTextField dateField = new JTextField(task.getDueTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            panel.add(dateField);
            
            panel.add(new JLabel("Due Time:"));
            JTextField timeField = new JTextField(task.getDueTime().format(DateTimeFormatter.ofPattern("HH:mm")));
            panel.add(timeField);
            
            int result = JOptionPane.showConfirmDialog(this, panel, "Edit Task", JOptionPane.OK_CANCEL_OPTION);
            
            if (result == JOptionPane.OK_OPTION) {
                try {
                    String newTitle = titleField.getText().trim();
                    String newDesc = descArea.getText().trim();
                    String newDate = dateField.getText().trim();
                    String newTime = timeField.getText().trim();
                    
                    if (newTitle.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Title cannot be empty", "Validation Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    LocalDateTime newDueTime = LocalDateTime.parse(newDate + "T" + newTime + ":00");
                    
                    // Update task
                    task.setTitle(newTitle);
                    task.setDescription(newDesc);
                    task.setDueTime(newDueTime);
                    
                    try (Connection conn = DBConnection.getConnection()) {
                        TaskDao taskDao = new TaskDao(conn);
                        if (taskDao.updateTask(task)) {
                            JOptionPane.showMessageDialog(this, "Task updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            loadTasks();
                            updateCalendar();
                        } else {
                            JOptionPane.showMessageDialog(this, "Failed to update task", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } catch (Exception updateEx) {
                    JOptionPane.showMessageDialog(this, "Error updating task: " + updateEx.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteSelectedTask() {
        String selected = taskList.getSelectedValue();
        if (selected == null || selected.equals("No tasks assigned")) {
            JOptionPane.showMessageDialog(this, "Please select a task to delete", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this task?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, "Delete functionality to be implemented", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void showAskHelpDialog() {
        JOptionPane.showMessageDialog(this,
            "Ask for Help feature:\n" +
            "- Request help from coworkers in same department and grade\n" +
            "- Implementation pending",
            "Ask for Help",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showTaskDetails() {
        String selected = taskList.getSelectedValue();
        if (selected == null || selected.equals("No tasks assigned")) {
            JOptionPane.showMessageDialog(this, "Please select a task to view details", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int taskId = Integer.parseInt(selected.substring(selected.indexOf("[") + 1, selected.indexOf("]")));
            TaskModel task = currentTasks.stream()
                .filter(t -> t.getTaskId() == taskId)
                .findFirst()
                .orElse(null);
            
            if (task != null) {
                String details = String.format(
                    "Task ID: %d\n" +
                    "Title: %s\n" +
                    "Description: %s\n" +
                    "Due Time: %s\n" +
                    "Assigned to Desk: %d\n" +
                    "Helper Desk: %s\n" +
                    "Created At: %s",
                    task.getTaskId(),
                    task.getTitle(),
                    task.getDescription(),
                    task.getDueTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    task.getDeskId(),
                    task.getHelperDeskId() != null ? task.getHelperDeskId().toString() : "None",
                    task.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                );
                
                JOptionPane.showMessageDialog(this, details, "Task Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    // Custom cell renderer for calendar
    private class CalendarCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null && !value.toString().isEmpty()) {
                setVerticalAlignment(TOP);
                setHorizontalAlignment(LEFT);
                
                // Highlight today
                try {
                    String[] lines = value.toString().split("\n");
                    int day = Integer.parseInt(lines[0].trim());
                    LocalDate cellDate = currentMonth.atDay(day);
                    
                    if (cellDate.equals(LocalDate.now())) {
                        c.setBackground(new Color(173, 216, 230)); // Light blue
                    } else if (isSelected) {
                        c.setBackground(new Color(255, 255, 200)); // Light yellow
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                } catch (Exception ignored) {
                    c.setBackground(Color.WHITE);
                }
            } else {
                c.setBackground(Color.LIGHT_GRAY);
            }
            
            return c;
        }
    }
}
