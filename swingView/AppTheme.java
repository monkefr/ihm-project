package swingView;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;

/**
 * Modern theme configuration for the application.
 * Provides consistent colors, fonts, and styled components.
 */
public class AppTheme {
    
    // Color Palette - Modern Blue Theme
    public static final Color PRIMARY = new Color(59, 130, 246);       // Blue
    public static final Color PRIMARY_DARK = new Color(37, 99, 235);   // Darker blue
    public static final Color PRIMARY_LIGHT = new Color(147, 197, 253); // Light blue
    
    public static final Color SECONDARY = new Color(100, 116, 139);    // Slate gray
    public static final Color SUCCESS = new Color(34, 197, 94);        // Green
    public static final Color WARNING = new Color(234, 179, 8);        // Yellow
    public static final Color DANGER = new Color(239, 68, 68);         // Red
    
    public static final Color BACKGROUND = new Color(248, 250, 252);   // Light gray background
    public static final Color SURFACE = Color.WHITE;                    // White surface
    public static final Color CARD_BACKGROUND = Color.WHITE;
    
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);    // Almost black
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105); // Darker Gray
    public static final Color TEXT_MUTED = new Color(100, 116, 139);   // Slate Gray (Darker than before)
    
    public static final Color BORDER_COLOR = new Color(226, 232, 240); // Light border
    public static final Color BORDER_FOCUS = PRIMARY;
    
    public static final Color TABLE_HEADER = new Color(241, 245, 249);
    public static final Color TABLE_STRIPE = new Color(248, 250, 252);
    public static final Color TABLE_HOVER = new Color(241, 245, 249);
    
    // Sidebar Colors
    public static final Color SIDEBAR_BG = new Color(30, 41, 59);      // Dark Slate
    public static final Color SIDEBAR_TEXT = new Color(148, 163, 184); // Light Gray
    public static final Color SIDEBAR_TEXT_ACTIVE = Color.WHITE;
    public static final Color SIDEBAR_HOVER = new Color(51, 65, 85);   // Lighter Slate
    public static final Color SIDEBAR_ACTIVE = PRIMARY;
    
    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 12);
    
    // Dimensions
    public static final int BORDER_RADIUS = 8;
    public static final int PADDING_SMALL = 8;
    public static final int PADDING_MEDIUM = 12;
    public static final int PADDING_LARGE = 20;
    
    /**
     * Apply the modern theme to the entire application
     */
    public static void apply() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Panel backgrounds
        UIManager.put("Panel.background", BACKGROUND);
        
        // Button styling
        UIManager.put("Button.background", PRIMARY);
        UIManager.put("Button.foreground", TEXT_PRIMARY); // Changed from White to Dark for standard buttons (JOptionPane)
        UIManager.put("Button.font", FONT_BUTTON);
        UIManager.put("Button.focus", new ColorUIResource(PRIMARY_DARK));
        
        // TextField styling
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("TextField.caretForeground", PRIMARY);
        
        // PasswordField styling
        UIManager.put("PasswordField.background", SURFACE);
        UIManager.put("PasswordField.foreground", TEXT_PRIMARY);
        UIManager.put("PasswordField.font", FONT_BODY);
        
        // ComboBox styling
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("ComboBox.font", FONT_BODY);
        
        // Label styling
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Label.font", FONT_BODY);
        
        // Table styling
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.foreground", TEXT_PRIMARY);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("Table.gridColor", BORDER_COLOR);
        UIManager.put("Table.selectionBackground", PRIMARY_LIGHT);
        UIManager.put("Table.selectionForeground", TEXT_PRIMARY);
        UIManager.put("TableHeader.background", TABLE_HEADER);
        UIManager.put("TableHeader.foreground", TEXT_PRIMARY);
        UIManager.put("TableHeader.font", FONT_HEADING);
        
        // TabbedPane styling
        UIManager.put("TabbedPane.background", BACKGROUND);
        UIManager.put("TabbedPane.foreground", TEXT_PRIMARY);
        UIManager.put("TabbedPane.font", FONT_BODY);
        UIManager.put("TabbedPane.selected", SURFACE);
        
        // ScrollPane styling
        UIManager.put("ScrollPane.background", SURFACE);
        
        // List styling
        UIManager.put("List.background", SURFACE);
        UIManager.put("List.foreground", TEXT_PRIMARY);
        UIManager.put("List.selectionBackground", PRIMARY_LIGHT);
        UIManager.put("List.selectionForeground", TEXT_PRIMARY);
        
        // OptionPane styling
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
    }
    
    /**
     * Custom Sidebar Button class
     */
    public static class SidebarButton extends JButton {
        private boolean isActive;

        public SidebarButton(String text, boolean isActive) {
            super(text);
            this.isActive = isActive;
            
            setFont(FONT_HEADING);
            setForeground(isActive ? SIDEBAR_TEXT_ACTIVE : SIDEBAR_TEXT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(10, 15, 10, 15));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        }

        public void setActive(boolean active) {
            this.isActive = active;
            setForeground(active ? SIDEBAR_TEXT_ACTIVE : SIDEBAR_TEXT);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (isActive) {
                g2.setColor(SIDEBAR_ACTIVE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), BORDER_RADIUS, BORDER_RADIUS);
            } else if (getModel().isRollover()) {
                g2.setColor(SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), BORDER_RADIUS, BORDER_RADIUS);
            }
            
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Create a styled sidebar button
     */
    public static SidebarButton createSidebarButton(String text, boolean isActive) {
        return new SidebarButton(text, isActive);
    }

    /**
     * Create a styled primary button
     */
    public static JButton createPrimaryButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(PRIMARY_DARK);
                } else if (getModel().isRollover()) {
                    g2.setColor(PRIMARY_DARK);
                } else {
                    g2.setColor(PRIMARY);
                }
                
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), BORDER_RADIUS, BORDER_RADIUS);
                g2.dispose();
                
                super.paintComponent(g);
            }
        };
        
        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 36));
        
        return button;
    }
    
    /**
     * Create a styled secondary button
     */
    public static JButton createSecondaryButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(226, 232, 240));
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(241, 245, 249));
                } else {
                    g2.setColor(SURFACE);
                }
                
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), BORDER_RADIUS, BORDER_RADIUS);
                
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, BORDER_RADIUS, BORDER_RADIUS);
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        
        button.setFont(FONT_BUTTON);
        button.setForeground(TEXT_PRIMARY);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 36));
        
        return button;
    }
    
    /**
     * Create a styled danger button (for delete actions)
     */
    public static JButton createDangerButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(220, 38, 38));
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(220, 38, 38));
                } else {
                    g2.setColor(DANGER);
                }
                
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), BORDER_RADIUS, BORDER_RADIUS);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        
        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 36));
        
        return button;
    }
    
    /**
     * Create a styled success button
     */
    public static JButton createSuccessButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(22, 163, 74));
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(22, 163, 74));
                } else {
                    g2.setColor(SUCCESS);
                }
                
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), BORDER_RADIUS, BORDER_RADIUS);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        
        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 36));
        
        return button;
    }
    
    /**
     * Create a styled text field with rounded border
     */
    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        styleTextField(field);
        return field;
    }
    
    /**
     * Create a styled password field with rounded border
     */
    public static JPasswordField createPasswordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        styleTextField(field);
        return field;
    }
    
    /**
     * Apply styling to a text field
     */
    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(SURFACE);
        field.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(BORDER_COLOR, BORDER_RADIUS),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setCaretColor(PRIMARY);
    }
    
    /**
     * Apply styling to a combo box
     */
    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(FONT_BODY);
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setBackground(SURFACE);
        comboBox.setFocusable(false);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(BORDER_COLOR, BORDER_RADIUS),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }
    
    /**
     * Create a styled panel with card appearance
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Shadow
                g2.setColor(new Color(0, 0, 0, 20));
                g2.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, BORDER_RADIUS, BORDER_RADIUS);
                
                // Card background
                g2.setColor(CARD_BACKGROUND);
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, BORDER_RADIUS, BORDER_RADIUS);
                
                g2.dispose();
            }
        };
        
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(PADDING_MEDIUM, PADDING_MEDIUM, PADDING_MEDIUM, PADDING_MEDIUM));
        
        return panel;
    }
    
    /**
     * Create a styled label with title styling
     */
    public static JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_TITLE);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }
    
    /**
     * Create a styled label with subtitle styling
     */
    public static JLabel createSubtitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SUBTITLE);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }
    
    /**
     * Create a styled label with heading styling
     */
    public static JLabel createHeadingLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_HEADING);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }
    
    /**
     * Create a styled label with body text styling
     */
    public static JLabel createBodyLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BODY);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }
    
    /**
     * Create a styled label with muted text styling
     */
    public static JLabel createMutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL);
        label.setForeground(TEXT_MUTED);
        return label;
    }
    
    /**
     * Style a JFrame with the app theme
     */
    public static void styleFrame(JFrame frame) {
        frame.getContentPane().setBackground(BACKGROUND);
    }
    
    /**
     * Custom rounded border class
     */
    public static class RoundedBorder implements Border {
        private Color color;
        private int radius;
        
        public RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }
        
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
        
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }
        
        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }
}
