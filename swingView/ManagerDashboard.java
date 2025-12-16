package swingView;

import dao.CoworkerDao;
import dao.DepartmentDao;
import dao.TaskDao;
import db.DBConnection;
import java.awt.*;
import java.awt.datatransfer.*;
import java.sql.Connection;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.CoworkerModel;
import model.TaskModel;

/**
 * Manager Dashboard - Full task management with worker selection
 */
public class ManagerDashboard extends JFrame {
    
    private enum CalendarViewMode {
        DAY,
        WEEK,
        MONTH
    }

    private CoworkerModel currentManager;
    private CoworkerModel selectedWorker; // Worker whose tasks are being viewed
    private CalendarViewMode currentViewMode = CalendarViewMode.MONTH;
    private LocalDate currentFocusDate = LocalDate.now();
    private LocalDate currentWeekStart;
    
    // Calendar components
    private JPanel dashboardContainer; // Main container for the dashboard
    private JPanel topPanel; // Top panel containing navigation
    private JPanel navPanel; // Navigation panel containing view selector
    private JPanel navInner; // Inner navigation panel with controls
    private JPanel calendarMainPanel; // Main panel containing worker selection and calendar
    private JPanel workerPanel; // Panel for worker selection
    private JTable calendarTable;
    private DefaultTableModel calendarModel;
    private JLabel monthYearLabel;
    private YearMonth currentMonth;
    
    // Worker selection
    private JComboBox<String> workerComboBox;
    private JComboBox<String> viewModeComboBox;
    private List<CoworkerModel> departmentWorkers;
    
    // Task list
    private JList<String> taskList;
    private DefaultListModel<String> taskListModel;
    private List<TaskModel> currentTasks;
    private LocalDate selectedCalendarDate; // Track clicked calendar date
    
    public ManagerDashboard(CoworkerModel manager) {
        this.currentManager = manager;
        this.selectedWorker = manager; // Start with viewing own tasks
        this.currentFocusDate = LocalDate.now();
        this.currentMonth = YearMonth.from(currentFocusDate);
        this.currentTasks = new ArrayList<>();
        this.departmentWorkers = new ArrayList<>();
        this.selectedCalendarDate = currentFocusDate;
        this.currentViewMode = CalendarViewMode.MONTH;
        
        // Load workers before creating UI
        loadDepartmentWorkers();
        
        setTitle("Manager Dashboard - " + manager.getName() + " " + manager.getLastName());
        setSize(1300, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Main layout
        setLayout(new BorderLayout());
        
        // Content Area
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(AppTheme.BACKGROUND);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        contentPanel.add(createDashboardPanel(), BorderLayout.CENTER);
        
        add(contentPanel, BorderLayout.CENTER);
        
        loadTasks();
        updateCalendar();
        
        setVisible(true);
    }
    
    private JPanel createDashboardPanel() {
        dashboardContainer = new JPanel(new BorderLayout(10, 10));
        dashboardContainer.setBackground(AppTheme.BACKGROUND);
        
        topPanel = createTopPanel();
        dashboardContainer.add(topPanel, BorderLayout.NORTH);
        
        JPanel calendarPanel = createCalendarPanel();
        JPanel taskPanel = createTaskPanel();
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, calendarPanel, taskPanel);
        splitPane.setDividerLocation(850);
        splitPane.setBorder(null);
        dashboardContainer.add(splitPane, BorderLayout.CENTER);
        
        return dashboardContainer;
    }
    
    private void initComponents() {
        // Deprecated, logic moved to constructor and createDashboardPanel
    }
    
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(AppTheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        // Manager info - vertical layout to prevent overlap
        JLabel userInfoLabel = AppTheme.createSubtitleLabel("Manager: " + currentManager.getName() + " " + currentManager.getLastName());
        JLabel deptLabel = AppTheme.createMutedLabel(getDepartmentName(currentManager.getDepartmentId()));
        
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(AppTheme.BACKGROUND);
        userInfoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        deptLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(userInfoLabel);
        leftPanel.add(deptLabel);
        panel.add(leftPanel, BorderLayout.WEST);
        
        // Month navigation
        navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        navPanel.setBackground(AppTheme.BACKGROUND);
        
        navInner = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        navInner.setBackground(AppTheme.BACKGROUND);
        
        JButton prevBtn = AppTheme.createSecondaryButton("<");
        prevBtn.setPreferredSize(new Dimension(50, 36));
        monthYearLabel = AppTheme.createSubtitleLabel("");
        monthYearLabel.setPreferredSize(new Dimension(220, 30));
        monthYearLabel.setHorizontalAlignment(SwingConstants.CENTER);
        monthYearLabel.setFocusable(false);
        updateMonthYearLabel();
        JButton nextBtn = AppTheme.createSecondaryButton(">");
        nextBtn.setPreferredSize(new Dimension(50, 36));
        JButton todayBtn = AppTheme.createPrimaryButton("Today");
        
        prevBtn.addActionListener(e -> {
            switch (currentViewMode) {
                case DAY -> currentFocusDate = currentFocusDate.minusDays(1);
                case WEEK -> currentFocusDate = currentFocusDate.minusWeeks(1);
                case MONTH -> currentFocusDate = currentFocusDate.minusMonths(1);
            }
            currentMonth = YearMonth.from(currentFocusDate);
            selectedCalendarDate = currentFocusDate;
            updateCalendar();
        });
        
        nextBtn.addActionListener(e -> {
            switch (currentViewMode) {
                case DAY -> currentFocusDate = currentFocusDate.plusDays(1);
                case WEEK -> currentFocusDate = currentFocusDate.plusWeeks(1);
                case MONTH -> currentFocusDate = currentFocusDate.plusMonths(1);
            }
            currentMonth = YearMonth.from(currentFocusDate);
            selectedCalendarDate = currentFocusDate;
            updateCalendar();
        });
        
        todayBtn.addActionListener(e -> {
            currentFocusDate = LocalDate.now();
            currentMonth = YearMonth.from(currentFocusDate);
            selectedCalendarDate = currentFocusDate;
            updateCalendar();
        });
        
        JLabel viewLabel = AppTheme.createBodyLabel("View:");
        viewModeComboBox = new JComboBox<>(new String[]{"Month", "Week", "Day"});
        AppTheme.styleComboBox(viewModeComboBox);
        viewModeComboBox.setPreferredSize(new Dimension(100, 32));
        viewModeComboBox.setSelectedItem("Month");
        viewModeComboBox.addActionListener(e -> {
            try {
                String selection = (String) viewModeComboBox.getSelectedItem();
                if ("Day".equals(selection)) {
                    currentViewMode = CalendarViewMode.DAY;
                } else if ("Week".equals(selection)) {
                    currentViewMode = CalendarViewMode.WEEK;
                } else {
                    currentViewMode = CalendarViewMode.MONTH;
                }
                if (selectedCalendarDate != null) {
                    currentFocusDate = selectedCalendarDate;
                }
                currentMonth = YearMonth.from(currentFocusDate);
                updateCalendar();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error changing view: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        navInner.add(prevBtn);
        navInner.add(monthYearLabel);
        navInner.add(nextBtn);
        navInner.add(Box.createHorizontalStrut(10));
        navInner.add(todayBtn);
        navInner.add(Box.createHorizontalStrut(15));
        navInner.add(viewLabel);
        navInner.add(viewModeComboBox);
        navPanel.add(navInner);
        panel.add(navPanel, BorderLayout.CENTER);
        
        // Right buttons
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setBackground(AppTheme.BACKGROUND);
        
        JButton refreshBtn = AppTheme.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> {
            loadTasks();
            updateCalendar();
        });
        rightPanel.add(refreshBtn);
        
        JButton logoutBtn = AppTheme.createDangerButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            new MainAuthFrame();
        });
        rightPanel.add(logoutBtn);
        
        panel.add(rightPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createCalendarPanel() {
        calendarMainPanel = new JPanel(new BorderLayout());
        calendarMainPanel.setBackground(AppTheme.SURFACE);
        calendarMainPanel.setBorder(BorderFactory.createCompoundBorder(
            new AppTheme.RoundedBorder(AppTheme.BORDER_COLOR, AppTheme.BORDER_RADIUS),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Worker selection panel
        workerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        workerPanel.setBackground(AppTheme.SURFACE);
        workerPanel.add(AppTheme.createHeadingLabel("View tasks for:"));
        
        workerComboBox = new JComboBox<>();
        AppTheme.styleComboBox(workerComboBox);
        workerComboBox.setPreferredSize(new Dimension(250, 32));
        workerComboBox.addItem("Myself (" + currentManager.getName() + ")");
        for (CoworkerModel worker : departmentWorkers) {
            if (worker.getCoworkerId() != currentManager.getCoworkerId()) {
                workerComboBox.addItem(worker.getName() + " " + worker.getLastName() + " (ID:" + worker.getCoworkerId() + ")");
            }
        }
        
        workerComboBox.addActionListener(e -> {
            int selectedIndex = workerComboBox.getSelectedIndex();
            if (selectedIndex == 0) {
                selectedWorker = currentManager;
            } else {
                selectedWorker = departmentWorkers.get(selectedIndex);
            }
            loadTasks();
            updateCalendar();
        });
        
        workerPanel.add(workerComboBox);
        calendarMainPanel.add(workerPanel, BorderLayout.NORTH);
        
        // Calendar
        String[] columnNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        calendarModel = new DefaultTableModel(columnNames, 6) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        calendarTable = new JTable(calendarModel);
        calendarTable.setRowHeight(120);
        calendarTable.setFont(AppTheme.FONT_BODY);
        calendarTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        calendarTable.setDefaultRenderer(Object.class, new CalendarCellRenderer());
        calendarTable.getTableHeader().setFont(AppTheme.FONT_HEADING);
        calendarTable.getTableHeader().setBackground(AppTheme.TABLE_HEADER);
        calendarTable.setGridColor(AppTheme.BORDER_COLOR);
        
        // Enable drag and drop
        calendarTable.setDragEnabled(true);
        calendarTable.setDropMode(DropMode.ON);
        calendarTable.setTransferHandler(new TaskTransferHandler());
        
        calendarTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = calendarTable.rowAtPoint(e.getPoint());
                int col = calendarTable.columnAtPoint(e.getPoint());
                if (row < 0 || col < 0) {
                    return;
                }
                boolean rightClick = SwingUtilities.isRightMouseButton(e);
                if (e.getClickCount() == 1) {
                    switch (currentViewMode) {
                        case MONTH -> handleMonthCellClick(row, col, rightClick);
                        case WEEK -> handleWeekCellClick(col, rightClick);
                        case DAY -> handleDayCellClick(row, rightClick);
                    }
                } else if (e.getClickCount() == 2 && !rightClick) {
                    // Double-click: show edit dialog for tasks on this date
                    handleCalendarDoubleClick(row, col);
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(calendarTable);
        scrollPane.setBorder(null);
        calendarMainPanel.add(scrollPane, BorderLayout.CENTER);
        
        return calendarMainPanel;
    }
    
    private JPanel createTaskPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(AppTheme.SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new AppTheme.RoundedBorder(AppTheme.BORDER_COLOR, AppTheme.BORDER_RADIUS),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel taskTitle = AppTheme.createHeadingLabel("Task Management");
        taskTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(taskTitle, BorderLayout.NORTH);
        
        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setFont(new Font("Consolas", Font.PLAIN, 12));
        taskList.setBackground(AppTheme.SURFACE);
        
        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBorder(null);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Action buttons
        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        buttonPanel.setBackground(AppTheme.SURFACE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        JButton addTaskBtn = AppTheme.createSuccessButton("Add");
        JButton editTaskBtn = AppTheme.createPrimaryButton("Edit");
        JButton deleteTaskBtn = AppTheme.createDangerButton("Delete");
        JButton rescheduleBtn = AppTheme.createSecondaryButton("Reschedule");
        JButton viewDetailsBtn = AppTheme.createSecondaryButton("Details");
        JButton markDoneBtn = AppTheme.createSecondaryButton("Toggle");
        
        addTaskBtn.addActionListener(e -> showAddTaskDialog());
        editTaskBtn.addActionListener(e -> showEditTaskDialog());
        deleteTaskBtn.addActionListener(e -> deleteSelectedTask());
        rescheduleBtn.addActionListener(e -> showRescheduleDialog());
        viewDetailsBtn.addActionListener(e -> showTaskDetails());
        markDoneBtn.addActionListener(e -> toggleTaskStatus());
        
        buttonPanel.add(addTaskBtn);
        buttonPanel.add(editTaskBtn);
        buttonPanel.add(deleteTaskBtn);
        buttonPanel.add(rescheduleBtn);
        buttonPanel.add(viewDetailsBtn);
        buttonPanel.add(markDoneBtn);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadDepartmentWorkers() {
        System.out.println("DEBUG: Starting loadDepartmentWorkers");
        try (Connection conn = DBConnection.getConnection()) {
            CoworkerDao dao = new CoworkerDao(conn);
            List<CoworkerModel> allWorkers = dao.getAllCoworkers();
            
            System.out.println("DEBUG: Total workers in DB: " + allWorkers.size());
            System.out.println("DEBUG: Current Manager Dept ID: " + currentManager.getDepartmentId());

            List<CoworkerModel> sameDept = allWorkers.stream()
                .filter(w -> w.getDepartmentId() == currentManager.getDepartmentId())
                .collect(Collectors.toList());
            
            System.out.println("DEBUG: Workers in same dept: " + sameDept.size());

            departmentWorkers = new ArrayList<>();
            departmentWorkers.add(currentManager);
            for (CoworkerModel worker : sameDept) {
                if (worker.getCoworkerId() != currentManager.getCoworkerId()) {
                    departmentWorkers.add(worker);
                    System.out.println("DEBUG: Added worker: " + worker.getName());
                }
            }
            System.out.println("DEBUG: Final departmentWorkers size: " + departmentWorkers.size());
            
            if (departmentWorkers.size() <= 1) {
                System.out.println("WARNING: No other workers found in department " + currentManager.getDepartmentId());
                // Optional: Show a message to the user, but maybe not during constructor
                // SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "No other workers found in your department.", "Info", JOptionPane.INFORMATION_MESSAGE));
            }

        } catch (Exception ex) {
            System.err.println("DEBUG: Error in loadDepartmentWorkers");
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading workers: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateMonthYearLabel() {
        switch (currentViewMode) {
            case DAY -> {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMM dd yyyy");
                monthYearLabel.setText(currentFocusDate.format(formatter));
            }
            case WEEK -> {
                LocalDate weekStart = currentWeekStart != null
                    ? currentWeekStart
                    : currentFocusDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
                LocalDate weekEnd = weekStart.plusDays(6);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd");
                monthYearLabel.setText("Week: " + weekStart.format(formatter) + " - " + weekEnd.format(formatter));
            }
            case MONTH -> {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
                monthYearLabel.setText(currentMonth.format(formatter));
            }
        }
    }
    
    private void updateCalendar() {
        if (calendarTable == null) {
            return;
        }
        try {
            currentMonth = YearMonth.from(currentFocusDate);
            switch (currentViewMode) {
                case MONTH -> renderMonthView();
                case WEEK -> renderWeekView();
                case DAY -> renderDayView();
            }
            updateMonthYearLabel();
            calendarMainPanel.revalidate();
            calendarMainPanel.repaint();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating calendar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renderMonthView() {
        String[] columnNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        calendarModel = new DefaultTableModel(columnNames, 6) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        calendarTable.setModel(calendarModel);
        calendarTable.setRowHeight(120);
        
        LocalDate firstDay = currentMonth.atDay(1);
        int startDayOfWeek = firstDay.getDayOfWeek().getValue() % 7;
        int daysInMonth = currentMonth.lengthOfMonth();
        
        int day = 1;
        for (int row = 0; row < 6 && day <= daysInMonth; row++) {
            for (int col = 0; col < 7 && day <= daysInMonth; col++) {
                if (row == 0 && col < startDayOfWeek) {
                    continue;
                }
                LocalDate date = currentMonth.atDay(day);
                List<TaskModel> dayTasks = getTasksForDate(date);
                StringBuilder cellValue = new StringBuilder("<html><b>").append(day).append("</b>");
                if (!dayTasks.isEmpty()) {
                    cellValue.append("<br>");
                    for (TaskModel task : dayTasks) {
                        if (task.getDueTime() == null) {
                            continue;
                        }
                        String timeStr = task.getDueTime().format(DateTimeFormatter.ofPattern("HH:mm"));
                        cellValue.append("<br>• ").append(timeStr).append(" ").append(task.getTitle());
                    }
                }
                cellValue.append("</html>");
                calendarModel.setValueAt(cellValue.toString(), row, col);
                day++;
            }
        }
    }

    private void renderWeekView() {
        String[] columnNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        calendarModel = new DefaultTableModel(columnNames, 1) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        calendarTable.setModel(calendarModel);
        calendarTable.setRowHeight(160);
        currentWeekStart = currentFocusDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        
        for (int col = 0; col < 7; col++) {
            LocalDate date = currentWeekStart.plusDays(col);
            List<TaskModel> dayTasks = getTasksForDate(date);
            StringBuilder cellValue = new StringBuilder("<html><b>")
                .append(date.format(DateTimeFormatter.ofPattern("EEE dd")))
                .append("</b>");
            if (!dayTasks.isEmpty()) {
                for (TaskModel task : dayTasks) {
                    if (task.getDueTime() == null) {
                        continue;
                    }
                    String timeStr = task.getDueTime().format(DateTimeFormatter.ofPattern("HH:mm"));
                    cellValue.append("<br>• ").append(timeStr).append(" ").append(task.getTitle());
                }
            }
            cellValue.append("</html>");
            calendarModel.setValueAt(cellValue.toString(), 0, col);
        }
    }

    private void renderDayView() {
        String[] columnNames = {currentFocusDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy"))};
        int startHour = 9;
        int endHour = 17; // 5 PM
        int numRows = endHour - startHour + 1; // 9 rows for 9:00 to 17:00
        calendarModel = new DefaultTableModel(columnNames, numRows) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        calendarTable.setModel(calendarModel);
        calendarTable.setRowHeight(50);
        List<TaskModel> dayTasks = getTasksForDate(currentFocusDate);
        
        for (int row = 0; row < numRows; row++) {
            int hour = startHour + row;
            int currentHour = hour;
            List<TaskModel> hourTasks = dayTasks.stream()
                .filter(task -> task.getDueTime() != null && task.getDueTime().getHour() == currentHour)
                .collect(Collectors.toList());
            
            StringBuilder cellValue = new StringBuilder("<html><b>").append(String.format("%02d:00", hour)).append("</b>");
            if (hourTasks.isEmpty()) {
                cellValue.append(" —");
            } else {
                for (TaskModel task : hourTasks) {
                    String timeStr = task.getDueTime().format(DateTimeFormatter.ofPattern("HH:mm"));
                    cellValue.append(" &nbsp; ").append(timeStr).append(" - ").append(task.getTitle());
                }
            }
            cellValue.append("</html>");
            calendarModel.setValueAt(cellValue.toString(), row, 0);
        }
    }

    private void handleMonthCellClick(int row, int col, boolean rightClick) {
        Object value = calendarModel.getValueAt(row, col);
        if (value == null) {
            return;
        }
        String htmlContent = value.toString();
        String text = htmlContent.replaceAll("<[^>]*>", " ").trim();
        if (text.isEmpty()) {
            return;
        }
        String[] parts = text.split("\\s+");
        if (parts.length == 0) {
            return;
        }
        try {
            int day = Integer.parseInt(parts[0].replaceAll("[^0-9]", ""));
            LocalDate date = currentMonth.atDay(day);
            selectedCalendarDate = date;
            currentFocusDate = date;
            if (rightClick) {
                showAddTaskDialog();
                    } else {
                        showDayTasks(date);
                    }
        } catch (NumberFormatException ignored) {
            // Ignore parse issues
        }
    }

    private void handleWeekCellClick(int col, boolean rightClick) {
        if (currentWeekStart == null) {
            currentWeekStart = currentFocusDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        }
        LocalDate date = currentWeekStart.plusDays(col);
        selectedCalendarDate = date;
        currentFocusDate = date;
        if (rightClick) {
            showAddTaskDialog();
        } else {
            showDayTasks(date);
        }
    }

    private void handleDayCellClick(int row, boolean rightClick) {
        selectedCalendarDate = currentFocusDate;
        if (rightClick) {
            showAddTaskDialog();
        } else {
            showDayTasks(currentFocusDate);
        }
    }
    
    private List<TaskModel> getTasksForDate(LocalDate date) {
        return currentTasks.stream()
            .filter(task -> task.getDueTime() != null && task.getDueTime().toLocalDate().equals(date))
            .collect(Collectors.toList());
    }
    
    private void showDayTasks(LocalDate date) {
        taskListModel.clear();
        List<TaskModel> dayTasks = currentTasks.stream()
            .filter(task -> task.getDueTime() != null && task.getDueTime().toLocalDate().equals(date))
            .collect(Collectors.toList());
        if (dayTasks.isEmpty()) {
            taskListModel.addElement(date + " - No tasks");
        } else {
            taskListModel.addElement(date.toString());
            taskListModel.addElement("-----------------");
            for (TaskModel task : dayTasks) {
                String taskStr = String.format("[%d] %s - Due: %s",
                    task.getTaskId(),
                    task.getTitle(),
                    task.getDueTime().format(DateTimeFormatter.ofPattern("HH:mm")));
                taskListModel.addElement(taskStr);
            }
        }
    }
    
    private void handleCalendarDoubleClick(int row, int col) {
        LocalDate clickDate = null;
        Integer clickHour = null;
        
        switch (currentViewMode) {
            case MONTH -> clickDate = resolveMonthCellDate(row, col);
            case WEEK -> clickDate = resolveWeekCellDate(col);
            case DAY -> {
                if (col == 1 && row >= 0 && row <= 23) {
                    clickDate = currentFocusDate;
                    clickHour = row;
                }
            }
        }
        
        if (clickDate == null) {
            return;
        }
        
        List<TaskModel> dayTasks = getTasksForDate(clickDate);
        final Integer finalClickHour = clickHour;
        if (finalClickHour != null) {
            dayTasks = dayTasks.stream()
                .filter(t -> t.getDueTime() != null && t.getDueTime().getHour() == finalClickHour)
                .collect(Collectors.toList());
        }
        
        if (dayTasks.isEmpty()) {
            // No tasks - offer to add one
            selectedCalendarDate = clickDate;
            showAddTaskDialog();
        } else if (dayTasks.size() == 1) {
            // Single task - edit directly
            editSpecificTask(dayTasks.get(0));
        } else {
            // Multiple tasks - let user choose
            String[] taskTitles = dayTasks.stream()
                .map(t -> "[" + t.getTaskId() + "] " + t.getTitle())
                .toArray(String[]::new);
            
            String selected = (String) JOptionPane.showInputDialog(
                this,
                "Select task to edit:",
                "Multiple Tasks",
                JOptionPane.QUESTION_MESSAGE,
                null,
                taskTitles,
                taskTitles[0]
            );
            
            if (selected != null) {
                int taskId = Integer.parseInt(selected.substring(selected.indexOf("[") + 1, selected.indexOf("]")));
                TaskModel task = dayTasks.stream()
                    .filter(t -> t.getTaskId() == taskId)
                    .findFirst()
                    .orElse(null);
                if (task != null) {
                    editSpecificTask(task);
                }
            }
        }
    }
    
    private void editSpecificTask(TaskModel task) {
        // If viewing own tasks, show details dialog with Mark as Done option
        if (selectedWorker.getCoworkerId() == currentManager.getCoworkerId()) {
            showTaskDetailsDialog(task);
        } else {
            // Set the task as selected in the list for the existing edit dialog to work
            for (int i = 0; i < taskListModel.size(); i++) {
                String listItem = taskListModel.getElementAt(i);
                if (listItem.contains("[" + task.getTaskId() + "]")) {
                    taskList.setSelectedIndex(i);
                    break;
                }
            }
            showEditTaskDialog();
        }
    }
    
    private void showTaskDetailsDialog(TaskModel task) {
        LocalDateTime now = LocalDateTime.now();
        boolean isOverdue = now.isAfter(task.getDueTime());
        boolean isDone = task.isStatus();
        
        String statusText = isDone ? "Completed" : getTaskStatusText(task);
        
        String details = String.format(
            "ID: %d\n" +
            "Title: %s\n\n" +
            "Description:\n%s\n\n" +
            "Due: %s\n" +
            "Created: %s\n" +
            "Status: %s",
            task.getTaskId(),
            task.getTitle(),
            task.getDescription() != null && !task.getDescription().isEmpty() ? task.getDescription() : "No description",
            task.getDueTime().format(DateTimeFormatter.ofPattern("EEE, MMM dd, yyyy 'at' HH:mm")),
            task.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")),
            statusText
        );
        
        JTextArea textArea = new JTextArea(details);
        textArea.setEditable(false);
        textArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        textArea.setCaretPosition(0);
        textArea.setBackground(new Color(250, 250, 250));
        textArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(320, 180));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        // Create panel with details and button
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Only show Mark as Done button if task is not overdue
        if (!isOverdue) {
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
            String buttonText = isDone ? "Mark as Not Done" : "Mark as Done";
            
            Color btnColor = isDone ? new Color(255, 152, 0) : new Color(76, 175, 80);
            Color hoverColor = isDone ? new Color(230, 130, 0) : new Color(56, 142, 60);
            
            JButton markDoneBtn = new JButton(buttonText) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            markDoneBtn.setContentAreaFilled(false);
            markDoneBtn.setBackground(btnColor);
            markDoneBtn.setForeground(Color.WHITE);
            markDoneBtn.setFocusPainted(false);
            markDoneBtn.setBorderPainted(false);
            markDoneBtn.setOpaque(false);
            markDoneBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            markDoneBtn.setPreferredSize(new Dimension(140, 30));
            markDoneBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            // Hover effect
            markDoneBtn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    markDoneBtn.setBackground(hoverColor);
                }
                public void mouseExited(java.awt.event.MouseEvent e) {
                    markDoneBtn.setBackground(btnColor);
                }
            });
            
            markDoneBtn.addActionListener(e -> {
                boolean newStatus = !task.isStatus();
                if (updateTaskStatusInDB(task.getTaskId(), newStatus)) {
                    task.setStatus(newStatus);
                    JOptionPane.showMessageDialog(this, 
                        newStatus ? "Task marked as done!" : "Task marked as not done!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    SwingUtilities.getWindowAncestor(markDoneBtn).dispose();
                    loadTasks();
                    updateCalendar();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Failed to update task status", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            
            buttonPanel.add(markDoneBtn);
            panel.add(buttonPanel, BorderLayout.SOUTH);
        }
        
        JOptionPane.showMessageDialog(this, panel, "Task Details", JOptionPane.PLAIN_MESSAGE);
    }
    
    private String getTaskStatusText(TaskModel task) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime created = task.getCreatedAt();
        LocalDateTime due = task.getDueTime();
        
        if (now.isAfter(due)) {
            return "Overdue";
        }
        
        long totalMinutes = java.time.Duration.between(created, due).toMinutes();
        long elapsedMinutes = java.time.Duration.between(created, now).toMinutes();
        double progress = totalMinutes > 0 ? (double) elapsedMinutes / totalMinutes : 0;
        
        if (progress < 0.5) {
            return "On Track";
        } else {
            return "Approaching Deadline";
        }
    }
    
    private boolean updateTaskStatusInDB(int taskId, boolean status) {
        try (Connection conn = DBConnection.getConnection()) {
            TaskDao taskDao = new TaskDao(conn);
            return taskDao.updateTaskStatus(taskId, status);
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }
    
    private void loadTasks() {
        currentTasks.clear();
        taskListModel.clear();
        
        try (Connection conn = DBConnection.getConnection()) {
            TaskDao taskDao = new TaskDao(conn);
            List<TaskModel> workerTasks = taskDao.getTasksByDeskId(selectedWorker.getCoworkerId());
            currentTasks.addAll(workerTasks);
            
            System.out.println("=== LOAD TASKS DEBUG ===");
            System.out.println("Selected Worker ID: " + selectedWorker.getCoworkerId());
            System.out.println("Selected Worker Name: " + selectedWorker.getName());
            System.out.println("Total tasks loaded for worker: " + currentTasks.size());
            for (TaskModel task : currentTasks) {
                System.out.println("  - Task ID: " + task.getTaskId() + ", Title: " + task.getTitle() + 
                                   ", Due: " + task.getDueTime() + ", Assigned to: " + task.getDeskId());
            }
            System.out.println("=======================");
            
            if (currentTasks.isEmpty()) {
                taskListModel.addElement("No tasks for " + selectedWorker.getName());
            } else {
                taskListModel.addElement(">> Tasks for " + selectedWorker.getName() + " (" + currentTasks.size() + ")");
                taskListModel.addElement("-------------------");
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
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Task ID
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Task ID:"), gbc);
        JTextField taskIdField = new JTextField(String.valueOf((int)(Math.random() * 10000)), 10);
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
        
        // Due Date - default to selected calendar date or today
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Due Date (yyyy-MM-dd):"), gbc);
        LocalDate defaultDate = (selectedCalendarDate != null) ? selectedCalendarDate : LocalDate.now();
        JTextField dueDateField = new JTextField(defaultDate.toString(), 15);
        gbc.gridx = 1;
        panel.add(dueDateField, gbc);
        
        // Due Time
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Due Time (HH:mm):"), gbc);
        JTextField dueTimeField = new JTextField("17:00", 10);
        gbc.gridx = 1;
        panel.add(dueTimeField, gbc);
        
        // Assign to - dropdown with all department workers
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Assign to:"), gbc);
        JComboBox<String> assignComboBox = new JComboBox<>();
        for (CoworkerModel worker : departmentWorkers) {
            assignComboBox.addItem(worker.getName() + " " + worker.getLastName() + " (ID:" + worker.getCoworkerId() + ")");
        }
        // Set selected worker as default
        for (int i = 0; i < departmentWorkers.size(); i++) {
            if (departmentWorkers.get(i).getCoworkerId() == selectedWorker.getCoworkerId()) {
                assignComboBox.setSelectedIndex(i);
                break;
            }
        }
        gbc.gridx = 1;
        panel.add(assignComboBox, gbc);
        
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
                // Ensure time is in HH:mm format (add leading zero if needed)
                if (timeStr.matches("^\\d:\\d\\d$")) {
                    timeStr = "0" + timeStr;
                }
                LocalDateTime dueTime = LocalDateTime.parse(dueDate + "T" + timeStr + ":00");
                
                // Get selected worker ID from combo box
                int selectedIndex = assignComboBox.getSelectedIndex();
                int assignedWorkerId = departmentWorkers.get(selectedIndex).getCoworkerId();
                
                System.out.println("=== ADD TASK DEBUG ===");
                System.out.println("Task ID: " + taskId);
                System.out.println("Title: " + title);
                System.out.println("Due Date: " + dueDate);
                System.out.println("Due Time: " + dueTime);
                System.out.println("Assigned to Worker ID: " + assignedWorkerId);
                System.out.println("=====================");
                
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
                    newTask.setCreatedAt(LocalDateTime.now());
                    newTask.setDeskId(assignedWorkerId); // Use selected worker ID
                    
                    taskDao.createNewTask(newTask);
                    JOptionPane.showMessageDialog(dialog, "Task created and assigned successfully!");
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
        if (selected == null || !selected.contains("[")) {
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
            
            // Check time constraint
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime created = task.getCreatedAt();
            LocalDateTime due = task.getDueTime();
            
            long totalMinutes = java.time.Duration.between(created, due).toMinutes();
            long elapsedMinutes = java.time.Duration.between(created, now).toMinutes();
            
            if (elapsedMinutes > totalMinutes / 2) {
                JOptionPane.showMessageDialog(this,
                    "Cannot edit: More than 50% of time has passed\n" +
                    "Use Reschedule instead to change the due date.",
                    "Time Constraint",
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
                    
                    // Ensure time is in HH:mm format
                    if (newTime.matches("^\\d:\\d\\d$")) {
                        newTime = "0" + newTime;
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
        }
    }
    
    private void deleteSelectedTask() {
        String selected = taskList.getSelectedValue();
        if (selected == null || !selected.contains("[")) {
            JOptionPane.showMessageDialog(this, "Please select a task to delete", "No Selection", JOptionPane.WARNING_MESSAGE);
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
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this task?\n\n" +
                "Title: " + task.getTitle() + "\n" +
                "Due: " + task.getDueTime().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")),
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection conn = DBConnection.getConnection()) {
                    TaskDao taskDao = new TaskDao(conn);
                    boolean deleted = taskDao.deleteTask(taskId);
                    
                    if (deleted) {
                        JOptionPane.showMessageDialog(this, "Task deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadTasks();
                        updateCalendar();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to delete task", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error deleting task: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showRescheduleDialog() {
        String selected = taskList.getSelectedValue();
        if (selected == null || !selected.contains("[")) {
            JOptionPane.showMessageDialog(this, "Please select a task to reschedule", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int taskId = Integer.parseInt(selected.substring(selected.indexOf("[") + 1, selected.indexOf("]")));
            System.out.println("DEBUG: Attempting to reschedule task ID: " + taskId);
            
            TaskModel task = currentTasks.stream()
                .filter(t -> t.getTaskId() == taskId)
                .findFirst()
                .orElse(null);
            
            if (task == null) {
                JOptionPane.showMessageDialog(this, "Task not found in current list", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
            panel.add(new JLabel("New Date (yyyy-MM-dd):"));
            JTextField dateField = new JTextField(task.getDueTime().toLocalDate().toString());
            panel.add(dateField);
            
            panel.add(new JLabel("New Time (HH:mm):"));
            JTextField timeField = new JTextField(task.getDueTime().format(DateTimeFormatter.ofPattern("HH:mm")));
            panel.add(timeField);
            
            int result = JOptionPane.showConfirmDialog(this, panel, "Reschedule Task: " + task.getTitle(), JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                try {
                    String newDate = dateField.getText().trim();
                    String newTime = timeField.getText().trim();
                    
                    if (newTime.matches("^\\d:\\d\\d$")) {
                        newTime = "0" + newTime;
                    }
                    
                    LocalDateTime newDueTime = LocalDateTime.parse(newDate + "T" + newTime + ":00");
                    System.out.println("DEBUG: New due time: " + newDueTime);
                    
                    rescheduleTask(task.getTaskId(), newDueTime);
                    
                    JOptionPane.showMessageDialog(this, "Task rescheduled successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadTasks();
                    updateCalendar();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error rescheduling task: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showTaskDetails() {
        String selected = taskList.getSelectedValue();
        if (selected == null || !selected.contains("[")) {
            JOptionPane.showMessageDialog(this, "Please select a task", "No Selection", JOptionPane.WARNING_MESSAGE);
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
                    "═══ Task Details ═══\n\n" +
                    "ID: %d\n" +
                    "Title: %s\n\n" +
                    "Description:\n%s\n\n" +
                    "Assigned to: %s (ID: %d)\n" +
                    "Due: %s\n" +
                    "Created: %s\n" +
                    "Helper: %s",
                    task.getTaskId(),
                    task.getTitle(),
                    task.getDescription() != null ? task.getDescription() : "No description",
                    selectedWorker.getName(),
                    selectedWorker.getCoworkerId(),
                    task.getDueTime().format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy 'at' HH:mm")),
                    task.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")),
                    task.getHelperDeskId() != null ? "ID: " + task.getHelperDeskId() : "None"
                );
                
                JTextArea textArea = new JTextArea(details);
                textArea.setEditable(false);
                textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(450, 350));
                
                JOptionPane.showMessageDialog(this, scrollPane, "Task Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    private void toggleTaskStatus() {
        JOptionPane.showMessageDialog(this, 
            "Mark Done/Undone feature\n" +
            "Requires adding 'status' column to task table",
            "Feature Info",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private class CalendarCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null && !value.toString().isEmpty() && !value.toString().equals("<html></html>")) {
                setVerticalAlignment(TOP);
                setHorizontalAlignment(LEFT);
                
                if (currentViewMode == CalendarViewMode.MONTH) {
                    try {
                        String htmlContent = value.toString();
                        // Extract day number from HTML
                        String dayStr = htmlContent.replaceAll("<[^>]*>", "").trim();
                        if (!dayStr.isEmpty()) {
                            String[] parts = dayStr.split("\\s+");
                            if (parts.length > 0) {
                                String dayPart = parts[0].replaceAll("[^0-9]", "");
                                if (!dayPart.isEmpty()) {
                                    int day = Integer.parseInt(dayPart);
                                    LocalDate cellDate = currentMonth.atDay(day);
                                    
                                    if (cellDate.equals(LocalDate.now())) {
                                        c.setBackground(new Color(173, 216, 230));
                                    } else if (isSelected) {
                                        c.setBackground(new Color(255, 255, 200));
                                    } else {
                                        c.setBackground(Color.WHITE);
                                    }
                                } else {
                                    c.setBackground(Color.WHITE);
                                }
                            }
                        }
                    } catch (Exception ignored) {
                        c.setBackground(Color.WHITE);
                    }
                } else {
                    c.setBackground(isSelected ? new Color(255, 255, 200) : Color.WHITE);
                }
            } else {
                c.setBackground(Color.LIGHT_GRAY);
            }
            
            return c;
        }
    }
    
    // TransferHandler for drag-and-drop task rescheduling
    private LocalDate resolveMonthCellDate(int row, int col) {
        LocalDate firstDay = currentMonth.atDay(1);
        int startDayOfWeek = firstDay.getDayOfWeek().getValue() % 7;
        int cellIndex = row * 7 + col;
        int dayNumber = cellIndex - startDayOfWeek + 1;
        if (dayNumber < 1 || dayNumber > currentMonth.lengthOfMonth()) {
            return null;
        }
        return currentMonth.atDay(dayNumber);
    }

    private LocalDate resolveWeekCellDate(int col) {
        if (currentWeekStart == null) {
            currentWeekStart = currentFocusDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        }
        return currentWeekStart.plusDays(col);
    }

    private class TaskTransferHandler extends TransferHandler {
        private int dragSourceRow = -1;
        private int dragSourceCol = -1;
        private LocalDate dragSourceDate;
        private Integer dragSourceHour;
        
        @Override
        public int getSourceActions(JComponent c) {
            return MOVE;
        }
        
        @Override
        protected Transferable createTransferable(JComponent c) {
            JTable table = (JTable) c;
            dragSourceRow = table.getSelectedRow();
            dragSourceCol = table.getSelectedColumn();
            dragSourceDate = null;
            dragSourceHour = null;
            switch (currentViewMode) {
                case MONTH -> dragSourceDate = resolveMonthCellDate(dragSourceRow, dragSourceCol);
                case WEEK -> dragSourceDate = resolveWeekCellDate(dragSourceCol);
                case DAY -> {
                    if (dragSourceCol != 1 || dragSourceRow < 0 || dragSourceRow > 23) {
                        return null;
                    }
                    dragSourceDate = currentFocusDate;
                    dragSourceHour = dragSourceRow;
                }
            }
            if (dragSourceDate == null) {
                return null;
            }
            
            if (dragSourceRow >= 0 && dragSourceCol >= 0) {
                Object value = calendarModel.getValueAt(dragSourceRow, dragSourceCol);
                if (value != null && !value.toString().isEmpty()) {
                    return new StringSelection(value.toString());
                }
            }
            return null;
        }
        
        @Override
        public boolean canImport(TransferSupport support) {
            return support.isDataFlavorSupported(DataFlavor.stringFlavor);
        }
        
        @Override
        public boolean importData(TransferSupport support) {
            if (!canImport(support)) {
                return false;
            }
            
            try {
                JTable.DropLocation dl = (JTable.DropLocation) support.getDropLocation();
                int dropRow = dl.getRow();
                int dropCol = dl.getColumn();
                LocalDate dropDate = null;
                Integer dropHour = null;
                switch (currentViewMode) {
                    case MONTH -> dropDate = resolveMonthCellDate(dropRow, dropCol);
                    case WEEK -> dropDate = resolveWeekCellDate(dropCol);
                    case DAY -> {
                        if (dropCol != 1 || dropRow < 0 || dropRow > 23) {
                            return false;
                        }
                        dropDate = currentFocusDate;
                        dropHour = dropRow;
                    }
                }
                if (dropDate == null) {
                    return false;
                }
                
                if (dragSourceDate == null) {
                    return false;
                }
                
                // Show task selection dialog if multiple tasks on source date/hour
                List<TaskModel> sourceTasks = getTasksForDate(dragSourceDate);
                if (dragSourceHour != null) {
                    sourceTasks = sourceTasks.stream()
                        .filter(t -> t.getDueTime() != null && t.getDueTime().getHour() == dragSourceHour)
                        .collect(Collectors.toList());
                }
                if (sourceTasks.isEmpty()) {
                    return false;
                }
                
                TaskModel taskToMove;
                if (sourceTasks.size() == 1) {
                    taskToMove = sourceTasks.get(0);
                } else {
                    // Show selection dialog
                    String[] taskTitles = sourceTasks.stream()
                        .map(TaskModel::getTitle)
                        .toArray(String[]::new);
                    
                    String selected = (String) JOptionPane.showInputDialog(
                        ManagerDashboard.this,
                        "Select task to move:",
                        "Multiple Tasks",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        taskTitles,
                        taskTitles[0]
                    );
                    
                    if (selected == null) {
                        return false;
                    }
                    
                    taskToMove = sourceTasks.stream()
                        .filter(t -> t.getTitle().equals(selected))
                        .findFirst()
                        .orElse(null);
                }
                
                if (taskToMove != null) {
                    // Ask for new time
                    String defaultTime = taskToMove.getDueTime().format(DateTimeFormatter.ofPattern("HH:mm"));
                    if (dropHour != null) {
                        defaultTime = String.format("%02d:%02d", dropHour, taskToMove.getDueTime().getMinute());
                    }
                    String timeInput = JOptionPane.showInputDialog(
                        ManagerDashboard.this,
                        "Enter new time (HH:mm):",
                        defaultTime
                    );
                    
                    if (timeInput != null && !timeInput.trim().isEmpty()) {
                        try {
                            String cleanTime = timeInput.trim();
                            if (cleanTime.matches("^\\d:\\d\\d$")) {
                                cleanTime = "0" + cleanTime;
                            }
                            
                            LocalDateTime newDueTime = LocalDateTime.parse(
                                dropDate + "T" + cleanTime + ":00"
                            );
                            
                            // Update task in database
                            rescheduleTask(taskToMove.getTaskId(), newDueTime);
                            
                            // Refresh
                            loadTasks();
                            updateCalendar();
                            
                            JOptionPane.showMessageDialog(ManagerDashboard.this,
                                "Task rescheduled successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                            
                            return true;
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(ManagerDashboard.this,
                                "Invalid time format. Use HH:mm",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
                
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(ManagerDashboard.this,
                    "Error moving task: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
            
            return false;
        }
    }
    
    private void rescheduleTask(int taskId, LocalDateTime newDueTime) {
        System.out.println("DEBUG rescheduleTask: Starting for taskId=" + taskId + ", newDueTime=" + newDueTime);
        
        try (Connection conn = DBConnection.getConnection()) {
            // Use autoCommit=true (default) for simplicity
            System.out.println("DEBUG rescheduleTask: Connection autoCommit=" + conn.getAutoCommit());
            
            TaskDao taskDao = new TaskDao(conn);
            boolean success = taskDao.updateTaskDueTime(taskId, newDueTime);
            
            System.out.println("DEBUG rescheduleTask: updateTaskDueTime returned " + success);
            
            if (!success) {
                throw new RuntimeException("Failed to update task due time - no rows affected");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Failed to reschedule task", ex);
        }
        
        // Verify the change was persisted using a NEW connection
        try (Connection verifyConn = DBConnection.getConnection()) {
            TaskDao verifyDao = new TaskDao(verifyConn);
            TaskModel verifyTask = verifyDao.getTaskById(taskId);
            if (verifyTask != null) {
                System.out.println("DEBUG VERIFY: Task " + taskId + " due_time in DB = " + verifyTask.getDueTime());
                System.out.println("DEBUG VERIFY: Expected = " + newDueTime);
                System.out.println("DEBUG VERIFY: Match = " + verifyTask.getDueTime().equals(newDueTime));
            } else {
                System.err.println("DEBUG VERIFY: Task " + taskId + " NOT FOUND!");
            }
        } catch (Exception ex) {
            System.err.println("DEBUG VERIFY failed: " + ex.getMessage());
        }
    }
    
    private String getDepartmentName(int departmentId) {
        try (Connection conn = DBConnection.getConnection()) {
            DepartmentDao deptDao = new DepartmentDao(conn);
            var dept = deptDao.getDepartmentById(departmentId);
            if (dept != null) {
                return dept.getName();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return "Unknown";
    }
}
