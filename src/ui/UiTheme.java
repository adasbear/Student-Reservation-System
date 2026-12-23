package ui;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

// Shared style for the whole GUI.
// The colors and fonts come from the SIT (Shaggar Institute of Technology) website.
// All windows use these values so the app looks the same everywhere.
public final class UiTheme {
    private UiTheme() {
    }

    // ---- Colors from the SIT website ----
    public static final Color PRIMARY = new Color(0x0C4852);       // deep teal: headings, table header
    public static final Color DARK = new Color(0x02272F);          // darker teal: header gradient start, footer
    public static final Color ACCENT = new Color(0xF15A24);        // orange: small labels and main buttons
    public static final Color ACCENT_DARK = new Color(0xD0461A);   // orange hover / pressed
    public static final Color MINT = new Color(0xCFDFDC);          // pale mint: text on dark, row selection
    public static final Color AQUA = new Color(0x8AC4C7);          // soft aqua: second accent
    public static final Color WHITE = Color.WHITE;                 // page background, cards
    public static final Color TEXT = new Color(0x171717);          // body text
    public static final Color SUB = new Color(0x5E7370);           // small grey text
    public static final Color SUB_DARK = new Color(0x353535);      // table text
    public static final Color LIGHT = new Color(0xF5F5F5);         // light neutral panels / alternating rows
    public static final Color GREY = new Color(0x7C8C8A);          // maintenance / failed status
    public static final Color LINE = new Color(0xE3ECEA);          // soft borders

    // ---- Fonts ----
    // Poppins is loaded from resources/fonts. If it is not found, the app uses Segoe UI.
    private static final String FALLBACK_FONT = "Segoe UI";
    private static Font poppinsRegular;
    private static Font poppinsMedium;
    private static Font poppinsBold;

    static {
        poppinsRegular = loadPoppins("Poppins-Regular.ttf", Font.PLAIN);
        poppinsMedium = loadPoppins("Poppins-Medium.ttf", Font.PLAIN);
        poppinsBold = loadPoppins("Poppins-Bold.ttf", Font.BOLD);
        installDefaults();
    }

    private static Font loadPoppins(String fileName, int fallbackStyle) {
        Font font = null;
        try {
            // First look in the repo folder where the app is started
            File file = new File("resources/fonts/" + fileName);
            if (!file.isFile()) {
                file = new File(System.getProperty("user.dir"), "resources/fonts/" + fileName);
            }
            if (file.isFile()) {
                font = Font.createFont(Font.TRUETYPE_FONT, file);
            }
            // Then look in the classpath (in case fonts are copied next to the classes)
            if (font == null) {
                InputStream in = UiTheme.class.getResourceAsStream("/fonts/" + fileName);
                if (in != null) {
                    try (in) {
                        font = Font.createFont(Font.TRUETYPE_FONT, in);
                    }
                }
            }
        } catch (Exception e) {
            font = null; // never fail because of a missing font
        }
        if (font != null) {
            return font;
        }
        return new Font(FALLBACK_FONT, fallbackStyle, 12);
    }

    public static Font regular(float size) {
        return poppinsRegular.deriveFont(size);
    }

    public static Font medium(float size) {
        return poppinsMedium.deriveFont(size);
    }

    public static Font bold(float size) {
        return poppinsBold.deriveFont(size);
    }

    // Add letter spacing to a font (used for the small uppercase labels)
    public static Font spaced(Font base, float tracking) {
        Map<TextAttribute, Object> attributes = new HashMap<>();
        attributes.put(TextAttribute.TRACKING, tracking);
        return base.deriveFont(attributes);
    }

    // Make the standard dialogs (JOptionPane) use the same font and colors
    private static void installDefaults() {
        UIManager.put("Label.font", regular(13));
        UIManager.put("Button.font", medium(13));
        UIManager.put("OptionPane.messageFont", regular(13));
        UIManager.put("OptionPane.buttonFont", medium(13));
        UIManager.put("TextField.font", regular(14));
        UIManager.put("PasswordField.font", regular(14));
        UIManager.put("ComboBox.font", regular(14));
        UIManager.put("List.font", regular(13));
        UIManager.put("Table.font", regular(13));
        UIManager.put("TableHeader.font", bold(12));
        UIManager.put("Panel.background", WHITE);
        UIManager.put("OptionPane.background", WHITE);
    }

    // ---- Small building blocks ----

    public static JPanel transparentPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel transparentPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    // Plain text label with a chosen font and color
    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    // Tiny orange uppercase label with wide letter spacing, e.g. "COMPUTER LAB"
    public static JLabel kicker(String text) {
        JLabel label = new JLabel(text.toUpperCase());
        label.setFont(spaced(bold(11), 0.18f));
        label.setForeground(ACCENT);
        return label;
    }

    // Dark teal gradient header bar (#02272F -> #0C4852)
    public static JPanel gradientPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, DARK, getWidth(), getHeight(), PRIMARY));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    // Header with an orange kicker, a big bold white heading, a pale mint line, and an optional right button
    public static JPanel header(String kickerText, String titleText, JComponent subLabel, JComponent right) {
        JPanel header = gradientPanel();
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(22, 32, 22, 32));

        JPanel texts = transparentPanel();
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        JLabel k = kicker(kickerText);
        k.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel t = label(titleText, bold(26), WHITE);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        texts.add(k);
        texts.add(javax.swing.Box.createVerticalStrut(6));
        texts.add(t);
        if (subLabel != null) {
            subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            texts.add(javax.swing.Box.createVerticalStrut(4));
            texts.add(subLabel);
        }
        header.add(texts, BorderLayout.WEST);

        if (right != null) {
            JPanel rightBox = transparentPanel(new GridBagLayout());
            rightBox.add(right);
            header.add(rightBox, BorderLayout.EAST);
        }
        return header;
    }

    // Dark teal footer strip with pale mint text
    public static JPanel footer(String text) {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(DARK);
        JLabel label = label(text, regular(12), MINT);
        label.setBorder(new EmptyBorder(12, 32, 12, 32));
        footer.add(label, BorderLayout.WEST);
        return footer;
    }

    // White card with rounded corners (18px) and a soft light shadow
    public static JPanel card(int padding) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int inset = 8;
                int radius = 18;
                // soft shadow: a few translucent layers under the card
                for (int i = 6; i >= 1; i--) {
                    g2.setColor(new Color(2, 39, 47, 5));
                    g2.fillRoundRect(inset - i, inset - i + 2,
                            getWidth() - 2 * (inset - i) - 1, getHeight() - 2 * (inset - i) - 1,
                            radius + i, radius + i);
                }
                g2.setColor(WHITE);
                g2.fillRoundRect(inset, inset, getWidth() - 2 * inset - 1, getHeight() - 2 * inset - 1,
                        radius, radius);
                g2.setColor(LINE);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(inset, inset, getWidth() - 2 * inset - 1, getHeight() - 2 * inset - 1,
                        radius, radius);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(8, 8, 8, 8),
                new EmptyBorder(padding, padding, padding, padding)));
        return card;
    }

    // ---- Buttons ----

    // Main button: orange fill, white bold text
    public static JButton primaryButton(String text) {
        return new RoundedButton(text, ACCENT, ACCENT_DARK, WHITE, null);
    }

    // Second button: white fill, teal outline, teal text
    public static JButton secondaryButton(String text) {
        return new RoundedButton(text, WHITE, LIGHT, PRIMARY, PRIMARY);
    }

    // Button for dark header bars: no fill, pale mint outline and text
    public static JButton ghostButton(String text) {
        return new RoundedButton(text, null, new Color(255, 255, 255, 28), WHITE, MINT);
    }

    // Rounded button with a hover color
    public static class RoundedButton extends JButton {
        private final Color bg;
        private final Color hover;
        private final Color outline;
        private boolean hovered = false;

        public RoundedButton(String text, Color bg, Color hover, Color fg, Color outline) {
            super(text);
            this.bg = bg;
            this.hover = hover;
            this.outline = outline;
            setFont(medium(13));
            setForeground(fg);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(11, 20, 11, 20));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = bg;
            if (hovered) {
                fill = hover;
            }
            if (getModel().isPressed() && bg != null) {
                fill = hover.darker();
            }
            if (fill != null) {
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }
            if (outline != null) {
                g2.setColor(outline);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---- Input fields ----

    // Rounded border that paints its own fill, so fields and combos can have round corners
    public static class RoundedBorder extends AbstractBorder {
        private final Color fill;
        private final Color line;
        private final int radius;
        private final int pad;

        public RoundedBorder(Color fill, Color line, int radius, int pad) {
            this.fill = fill;
            this.line = line;
            this.radius = radius;
            this.pad = pad;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (fill != null) {
                g2.setColor(fill);
                g2.fillRoundRect(x, y, width - 1, height - 1, radius, radius);
            }
            if (line != null) {
                g2.setColor(line);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            }
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(pad, pad + 5, pad, pad + 5);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(pad, pad + 5, pad, pad + 5);
            return insets;
        }
    }

    public static JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        styleField(field);
        return field;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        styleField(field);
        return field;
    }

    private static void styleField(JTextField field) {
        field.setOpaque(false);
        field.setFont(regular(14));
        field.setForeground(TEXT);
        field.setCaretColor(PRIMARY);
        field.setSelectionColor(MINT);
        field.setSelectedTextColor(DARK);
        // Only the outline is painted here. The fill would cover the typed text.
        field.setBorder(new RoundedBorder(null, MINT, 12, 9));
    }

    // Rounded combo box with the same font and colors as the text fields
    public static <T> void styleCombo(JComboBox<T> box) {
        box.setFont(regular(14));
        box.setForeground(TEXT);
        box.setOpaque(false);
        box.setBackground(WHITE);
        // Only the outline is painted here. The fill would cover the selected text.
        box.setBorder(new RoundedBorder(null, MINT, 12, 6));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(regular(14));
                setBorder(new EmptyBorder(6, 10, 6, 10));
                if (isSelected) {
                    setBackground(MINT);
                    setForeground(DARK);
                } else {
                    setBackground(WHITE);
                    setForeground(TEXT);
                }
                return this;
            }
        });
    }

    // ---- Table ----

    // Teal header row with white bold text, white rows, light alternating rows,
    // pale mint selection color, and no grid lines.
    public static void styleTable(JTable table) {
        table.setFont(regular(13));
        table.setForeground(SUB_DARK);
        table.setBackground(WHITE);
        table.setSelectionBackground(MINT);
        table.setSelectionForeground(DARK);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setShowHorizontalLines(false);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setFocusable(false);
        table.setBorder(new EmptyBorder(0, 0, 0, 0));

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 42));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setOpaque(true);
                setBackground(PRIMARY);
                setForeground(WHITE);
                setFont(bold(12));
                setBorder(new EmptyBorder(0, 14, 0, 14));
                setHorizontalAlignment(SwingConstants.LEFT);
                return this;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setOpaque(true);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                setHorizontalAlignment(SwingConstants.LEFT);
                if (isSelected) {
                    setBackground(MINT);
                    setForeground(DARK);
                } else {
                    setBackground(row % 2 == 0 ? WHITE : LIGHT);
                    setForeground(SUB_DARK);
                }
                if (t.getModel() instanceof ComputerTableModel && column == 3) {
                    // Status column: colored by status (teal / orange / grey)
                    ComputerTableModel model = (ComputerTableModel) t.getModel();
                    setForeground(model.getStatusColor(row));
                    setFont(medium(13));
                } else {
                    setFont(regular(13));
                }
                return this;
            }
        });
    }

    // Scroll pane with a soft rounded border
    public static JScrollPane scroll(JComponent view) {
        JScrollPane scrollPane = new JScrollPane(view);
        scrollPane.setBorder(BorderFactory.createLineBorder(LINE, 1, true));
        scrollPane.getViewport().setBackground(WHITE);
        scrollPane.setBackground(WHITE);
        return scrollPane;
    }
}
