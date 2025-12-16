package swingView;

import dao.DepartmentDao;
import dao.TaskDao;
import db.DBConnection;
import java.awt.*;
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
 * Coworker Dashboard - Read-only calendar view showing only assigned tasks
 */
public class CoworkerDashboard extends JFrame {
    
    private enum CalendarViewMode {
        DAY,
        WEEK,
        MONTH
    }
    
    private CoworkerModel currentUser;
    private CalendarViewMode currentViewMode = CalendarViewMode.MONTH;
    private LocalDate currentFocusDate = LocalDate.now();
    private LocalDate currentWeekStart;
    private LocalDate selectedCalendarDate;
    
    // Calendar components
    private JPanel calendarMainPanel;
    private JPanel navInner;
    private JTable calendarTable;
    private DefaultTableModel calendarModel;
    private JLabel monthYearLabel;
    private YearMonth currentMonth;
    private JComboBox<String> viewModeComboBox;
    
    // Task list
    private JList<String> taskList;
    private DefaultListModel<String> taskListModel;
    private List<TaskModel> currentTasks;
    
    public CoworkerDashboard(CoworkerModel user) {
        this.currentUser = user;
        this.currentMonth = YearMonth.now();
        this.currentTasks = new ArrayList<>();
        this.currentFocusDate = LocalDate.now();
        this.selectedCalendarDate = currentFocusDate;
        this.currentViewMode = CalendarViewMode.MONTH;
        
        setTitle("My Tasks - " + user.getName() + " " + user.getLastName());
        setSize(1300, 700);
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
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBackground(AppTheme.BACKGROUND);
        
        // Top panel
        JPanel topPanel = createTopPanel();
        container.add(topPanel, BorderLayout.NORTH);
        
        // Center - Calendar
        JPanel calendarPanel = createCalendarPanel();
        
        // Right - Task details
        JPanel taskPanel = createTaskPanel();
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, calendarPanel, taskPanel);
        splitPane.setDividerLocation(700);
        splitPane.setBorder(null);
        container.add(splitPane, BorderLayout.CENTER);
        
        return container;
    }
    
    private void initComponents() {
        // Deprecated, logic moved to constructor and createDashboardPanel
    }
    
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(AppTheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        // User info - vertical layout to prevent overlap
        JLabel userInfoLabel = AppTheme.createSubtitleLabel(currentUser.getName() + " " + currentUser.getLastName());
        JLabel deptLabel = AppTheme.createMutedLabel(getDepartmentName(currentUser.getDepartmentId()));
        
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(AppTheme.BACKGROUND);
        userInfoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        deptLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(userInfoLabel);
        leftPanel.add(deptLabel);
        panel.add(leftPanel, BorderLayout.WEST);
        
        // Month navigation
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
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
        
        JButton reportBtn = AppTheme.createSecondaryButton("Report");
        reportBtn.addActionListener(e -> showReportDialog());
        rightPanel.add(reportBtn);
        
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
        
        JLabel calendarTitle = AppTheme.createHeadingLabel("My Calendar");
        calendarTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        calendarMainPanel.add(calendarTitle, BorderLayout.NORTH);
        
        String[] columnNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        calendarModel = new DefaultTableModel(columnNames, 6) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        calendarTable = new JTable(calendarModel);
        calendarTable.setRowHeight(80);
        calendarTable.setFont(AppTheme.FONT_BODY);
        calendarTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        calendarTable.setDefaultRenderer(Object.class, new CalendarCellRenderer());
        calendarTable.getTableHeader().setFont(AppTheme.FONT_HEADING);
        calendarTable.getTableHeader().setBackground(AppTheme.TABLE_HEADER);
        calendarTable.setGridColor(AppTheme.BORDER_COLOR);
        
        calendarTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = calendarTable.rowAtPoint(e.getPoint());
                int col = calendarTable.columnAtPoint(e.getPoint());
                if (row < 0 || col < 0) {
                    return;
                }
                if (e.getClickCount() == 1) {
                    handleCalendarClick(row, col);
                } else if (e.getClickCount() == 2) {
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
        
        JLabel taskTitle = AppTheme.createHeadingLabel("Task Details");
        taskTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(taskTitle, BorderLayout.NORTH);
        
        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setFont(new Font("Consolas", Font.PLAIN, 12));
        taskList.setBackground(AppTheme.SURFACE);
        
        taskList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                // Selection changed
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBorder(null);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Legend
        JPanel legendPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        legendPanel.setBackground(AppTheme.SURFACE);
        legendPanel.setBorder(BorderFactory.createEmptyBorder(15, 5, 5, 5));
        legendPanel.add(createLegendItem(new Color(76, 175, 80), "On time"));
        legendPanel.add(createLegendItem(new Color(255, 152, 0), "Due soon (< 24h)"));
        legendPanel.add(createLegendItem(new Color(198, 40, 40), "Overdue"));
        
        panel.add(legendPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createLegendItem(Color dotColor, String text) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        item.setBackground(AppTheme.SURFACE);
        
        JLabel dot = new JLabel("●");
        dot.setFont(new Font("Dialog", Font.PLAIN, 14));
        dot.setForeground(dotColor);
        item.add(dot);
        
        item.add(AppTheme.createBodyLabel(text));
        return item;
    }
    
    private void updateMonthYearLabel() {
        switch (currentViewMode) {
            case DAY -> monthYearLabel.setText(currentFocusDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy")));
            case WEEK -> {
                LocalDate weekStart = currentFocusDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
                LocalDate weekEnd = weekStart.plusDays(6);
                monthYearLabel.setText(weekStart.format(DateTimeFormatter.ofPattern("MMM dd")) + " - " + 
                    weekEnd.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
            }
            case MONTH -> monthYearLabel.setText(currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        }
    }
    
    private void updateCalendar() {
        if (calendarTable == null) {
            return;
        }
        currentMonth = YearMonth.from(currentFocusDate);
        switch (currentViewMode) {
            case MONTH -> renderMonthView();
            case WEEK -> renderWeekView();
            case DAY -> renderDayView();
        }
        updateMonthYearLabel();
        calendarMainPanel.revalidate();
        calendarMainPanel.repaint();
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
        calendarTable.setRowHeight(80);
        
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
                
                StringBuilder cellValue = new StringBuilder("<html><b>" + day + "</b>");
                if (!dayTasks.isEmpty()) {
                    for (TaskModel task : dayTasks) {
                        String dot = getTaskStatusDot(task);
                        String timeStr = task.getDueTime() != null ? 
                            task.getDueTime().format(DateTimeFormatter.ofPattern("HH:mm")) : "";
                        cellValue.append("<br>").append(dot).append(" ").append(timeStr).append(" ").append(task.getTitle());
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
                    String dot = getTaskStatusDot(task);
                    String timeStr = task.getDueTime().format(DateTimeFormatter.ofPattern("HH:mm"));
                    cellValue.append("<br>").append(dot).append(" ").append(timeStr).append(" ").append(task.getTitle());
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
        int numRows = endHour - startHour + 1;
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
                    String dot = getTaskStatusDot(task);
                    String timeStr = task.getDueTime().format(DateTimeFormatter.ofPattern("HH:mm"));
                    cellValue.append(" &nbsp; ").append(dot).append(" ").append(timeStr).append(" - ").append(task.getTitle());
                }
            }
            cellValue.append("</html>");
            calendarModel.setValueAt(cellValue.toString(), row, 0);
        }
    }
    
    private List<TaskModel> getTasksForDate(LocalDate date) {
        return currentTasks.stream()
            .filter(task -> task.getDueTime() != null && task.getDueTime().toLocalDate().equals(date))
            .collect(Collectors.toList());
    }
    
    private long countTasksForDate(LocalDate date) {
        return currentTasks.stream()
            .filter(task -> task.getDueTime() != null && task.getDueTime().toLocalDate().equals(date))
            .count();
    }
    
    private void handleCalendarClick(int row, int col) {
        LocalDate clickedDate = resolveClickedDate(row, col);
        if (clickedDate != null) {
            selectedCalendarDate = clickedDate;
            showTasksForDate(clickedDate);
        }
    }
    
    private void handleCalendarDoubleClick(int row, int col) {
        LocalDate clickedDate = resolveClickedDate(row, col);
        if (clickedDate != null) {
            List<TaskModel> dayTasks = getTasksForDate(clickedDate);
            if (dayTasks.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No tasks on " + clickedDate, "No Tasks", JOptionPane.INFORMATION_MESSAGE);
            } else if (dayTasks.size() == 1) {
                showTaskDetailsDialog(dayTasks.get(0));
            } else {
                // Multiple tasks - let user choose
                String[] taskTitles = dayTasks.stream()
                    .map(t -> "[" + t.getTaskId() + "] " + t.getTitle())
                    .toArray(String[]::new);
                
                String selected = (String) JOptionPane.showInputDialog(
                    this, "Select task to view:", "Tasks on " + clickedDate,
                    JOptionPane.QUESTION_MESSAGE, null, taskTitles, taskTitles[0]
                );
                
                if (selected != null) {
                    int taskId = Integer.parseInt(selected.substring(selected.indexOf("[") + 1, selected.indexOf("]")));
                    dayTasks.stream()
                        .filter(t -> t.getTaskId() == taskId)
                        .findFirst()
                        .ifPresent(this::showTaskDetailsDialog);
                }
            }
        }
    }
    
    private LocalDate resolveClickedDate(int row, int col) {
        switch (currentViewMode) {
            case MONTH -> {
                Object value = calendarModel.getValueAt(row, col);
                if (value != null && !value.toString().isEmpty()) {
                    try {
                        // Extract day number from HTML like "<html><b>16</b>..."
                        String text = value.toString();
                        // Find the number between <b> and </b>
                        int start = text.indexOf("<b>") + 3;
                        int end = text.indexOf("</b>");
                        if (start > 2 && end > start) {
                            int day = Integer.parseInt(text.substring(start, end).trim());
                            return currentMonth.atDay(day);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        return null;
                    }
                }
            }
            case WEEK -> {
                if (col >= 0 && col < 7) {
                    // Use currentWeekStart which is set during renderWeekView
                    return currentWeekStart.plusDays(col);
                }
            }
            case DAY -> {
                return currentFocusDate;
            }
        }
        return null;
    }
    
    private void showTasksForDate(LocalDate date) {
        taskListModel.clear();
        List<TaskModel> dayTasks = getTasksForDate(date);
        
        if (dayTasks.isEmpty()) {
            taskListModel.addElement(date + " - No tasks");
        } else {
            taskListModel.addElement(date.toString());
            taskListModel.addElement("-----------------");
            for (TaskModel task : dayTasks) {
                String status = getTaskStatus(task);
                String taskStr = String.format("%s [%d] %s - %s",
                    status, task.getTaskId(), task.getTitle(),
                    task.getDueTime().format(DateTimeFormatter.ofPattern("HH:mm")));
                taskListModel.addElement(taskStr);
            }
        }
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
                taskListModel.addElement(selectedDate + " - No tasks");
            } else {
                taskListModel.addElement(selectedDate.toString());
                taskListModel.addElement("-----------------");
                for (TaskModel task : dayTasks) {
                    String status = getTaskStatus(task);
                    String taskStr = String.format("%s [%d] %s\n   Due: %s",
                        status,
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
    
    private void showDayTaskDetails(String cellValue) {
        try {
            String[] lines = cellValue.split("\n");
            int day = Integer.parseInt(lines[0].trim());
            LocalDate selectedDate = currentMonth.atDay(day);
            
            List<TaskModel> dayTasks = currentTasks.stream()
                .filter(task -> task.getDueTime() != null && task.getDueTime().toLocalDate().equals(selectedDate))
                .collect(Collectors.toList());
            
            if (dayTasks.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No tasks found for " + selectedDate, "No Tasks", JOptionPane.INFORMATION_MESSAGE);
            } else if (dayTasks.size() == 1) {
                // Single task - show details directly
                showTaskDetailsDialog(dayTasks.get(0));
            } else {
                // Multiple tasks - let user choose
                String[] taskTitles = dayTasks.stream()
                    .map(t -> "[" + t.getTaskId() + "] " + t.getTitle())
                    .toArray(String[]::new);
                
                String selected = (String) JOptionPane.showInputDialog(
                    this,
                    "Select task to view details:",
                    "Multiple Tasks on " + selectedDate,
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
                        showTaskDetailsDialog(task);
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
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
                    // Close the dialog by finding and disposing the parent
                    SwingUtilities.getWindowAncestor(markDoneBtn).dispose();
                    // Refresh the calendar
                    loadTasks();
                    updateCalendar();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Failed to update task status", "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            
            buttonPanel.add(markDoneBtn);
            panel.add(buttonPanel, BorderLayout.SOUTH);
        } else {
            JLabel overdueLabel = new JLabel("Task is overdue - cannot mark as done", SwingConstants.CENTER);
            overdueLabel.setForeground(new Color(198, 40, 40));
            panel.add(overdueLabel, BorderLayout.SOUTH);
        }
        
        JOptionPane.showMessageDialog(this, panel, "Task Details", JOptionPane.PLAIN_MESSAGE);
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
    
    private void showSelectedTaskDetails() {
        String selected = taskList.getSelectedValue();
        if (selected == null || !selected.contains("[")) {
            System.out.println("No valid task selected - selection: " + selected);
            return;
        }
        
        try {
            int startIdx = selected.indexOf("[");
            int endIdx = selected.indexOf("]");
            if (startIdx == -1 || endIdx == -1 || endIdx <= startIdx) {
                System.out.println("Invalid task ID format in: " + selected);
                return;
            }
            
            int taskId = Integer.parseInt(selected.substring(startIdx + 1, endIdx));
            System.out.println("Looking for task ID: " + taskId);
            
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
                    "Due: %s\n" +
                    "Created: %s\n" +
                    "Status: %s",
                    task.getTaskId(),
                    task.getTitle(),
                    task.getDescription() != null && !task.getDescription().isEmpty() ? task.getDescription() : "No description",
                    task.getDueTime().format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy 'at' HH:mm")),
                    task.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")),
                    getTaskStatusText(task)
                );
                
                JTextArea textArea = new JTextArea(details);
                textArea.setEditable(false);
                textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                textArea.setCaretPosition(0);
                
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(400, 300));
                
                JOptionPane.showMessageDialog(this, scrollPane, "Task Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    private String getTaskStatus(TaskModel task) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime due = task.getDueTime();
        
        if (now.isAfter(due)) {
            return "[!]";
        } else if (now.plusHours(24).isAfter(due)) {
            return "[~]";
        } else {
            return "[+]";
        }
    }
    
    private String getTaskStatusDot(TaskModel task) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime due = task.getDueTime();
        
        if (now.isAfter(due)) {
            return "<font color='#C62828'>●</font>";
        } else if (now.plusHours(24).isAfter(due)) {
            return "<font color='#FF9800'>●</font>";
        } else {
            return "<font color='#4CAF50'>●</font>";
        }
    }
    
    private String getTaskStatusText(TaskModel task) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime due = task.getDueTime();
        
        if (now.isAfter(due)) {
            return "Overdue";
        } else if (now.plusHours(24).isAfter(due)) {
            return "Due soon (within 24 hours)";
        } else {
            return "On schedule";
        }
    }
    
    private void loadTasks() {
        currentTasks.clear();
        taskListModel.clear();
        
        try (Connection conn = DBConnection.getConnection()) {
            TaskDao taskDao = new TaskDao(conn);
            List<TaskModel> tasks = taskDao.getTasksByDeskId(currentUser.getCoworkerId());
            currentTasks.addAll(tasks);
            
            System.out.println("Loaded " + currentTasks.size() + " tasks for coworker ID: " + currentUser.getCoworkerId());
            
            if (currentTasks.isEmpty()) {
                taskListModel.addElement("No tasks assigned");
            } else {
                taskListModel.addElement(">> All My Tasks (" + currentTasks.size() + ")");
                taskListModel.addElement("-------------------");
                for (TaskModel task : currentTasks) {
                    String status = getTaskStatus(task);
                    String taskStr = String.format("%s [%d] %s - %s",
                        status,
                        task.getTaskId(),
                        task.getTitle(),
                        task.getDueTime().format(DateTimeFormatter.ofPattern("MMM dd, HH:mm")));
                    taskListModel.addElement(taskStr);
                    System.out.println("Added task to list: " + taskStr);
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
    
    private void showReportDialog() {
        JTextArea reportArea = new JTextArea(8, 30);
        reportArea.setLineWrap(true);
        reportArea.setWrapStyleWord(true);
        
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(new JLabel("Describe the issue:"), BorderLayout.NORTH);
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        
        int result = JOptionPane.showConfirmDialog(this, panel, 
            "Report Issue", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String report = reportArea.getText().trim();
            if (!report.isEmpty()) {
                // TODO: Save report to database
                JOptionPane.showMessageDialog(this, 
                    "Report submitted successfully!\nA manager will review it soon.",
                    "Report Sent",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private class CalendarCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null && !value.toString().isEmpty()) {
                setVerticalAlignment(TOP);
                setHorizontalAlignment(LEFT);
                
                try {
                    String[] lines = value.toString().split("\n");
                    int day = Integer.parseInt(lines[0].trim());
                    LocalDate cellDate = currentMonth.atDay(day);
                    
                    if (cellDate.equals(LocalDate.now())) {
                        c.setBackground(new Color(173, 216, 230));
                    } else if (isSelected) {
                        c.setBackground(new Color(255, 255, 200));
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
