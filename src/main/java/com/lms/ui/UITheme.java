package com.lms.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

/**
 * UITheme — centralised colours, fonts and component factory.
 * Matches the mockup design (dark ink / warm paper palette).
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class UITheme {

    // ── Palette ──────────────────────────────────────────────
    public static final Color INK        = new Color(0x0F, 0x19, 0x23);
    public static final Color INK_2      = new Color(0x2C, 0x3E, 0x50);
    public static final Color INK_3      = new Color(0x5D, 0x6D, 0x7E);
    public static final Color PAPER      = new Color(0xF7, 0xF4, 0xEE);
    public static final Color PAPER_2    = new Color(0xED, 0xE9, 0xE0);
    public static final Color PAPER_3    = new Color(0xE0, 0xD9, 0xCC);
    public static final Color GOLD       = new Color(0xC8, 0x97, 0x3A);
    public static final Color GOLD_LT    = new Color(0xF0, 0xD0, 0x8A);
    public static final Color EMERALD    = new Color(0x1B, 0x6B, 0x4A);
    public static final Color EMERALD_LT = new Color(0xE8, 0xF5, 0xEE);
    public static final Color CRIMSON    = new Color(0x9B, 0x23, 0x35);
    public static final Color CRIMSON_LT = new Color(0xFC, 0xEE, 0xF0);
    public static final Color SKY        = new Color(0x1A, 0x4E, 0x7A);
    public static final Color SKY_LT     = new Color(0xE8, 0xF0, 0xF8);
    public static final Color ORANGE     = new Color(0xE6, 0x7E, 0x22);
    public static final Color WHITE      = Color.WHITE;
    public static final Color MID_GREY   = new Color(0xCC, 0xCC, 0xCC);

    // ── Fonts ─────────────────────────────────────────────────
    public static final Font FONT_TITLE  = new Font("Serif",      Font.BOLD,  22);
    public static final Font FONT_H2     = new Font("Serif",      Font.BOLD,  18);
    public static final Font FONT_H3     = new Font("SansSerif",  Font.BOLD,  14);
    public static final Font FONT_BODY   = new Font("SansSerif",  Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("SansSerif",  Font.PLAIN, 11);
    public static final Font FONT_BOLD   = new Font("SansSerif",  Font.BOLD,  13);
    public static final Font FONT_MONO   = new Font("Monospaced", Font.PLAIN, 12);
    public static final Font FONT_BTN    = new Font("SansSerif",  Font.BOLD,  12);
    public static final Font FONT_LABEL  = new Font("SansSerif",  Font.BOLD,  11);

    private UITheme() {}

    // ── Global LAF setup ─────────────────────────────────────
    public static void applyTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background",            PAPER);
        UIManager.put("OptionPane.background",        PAPER);
        UIManager.put("OptionPane.messageFont",       FONT_BODY);
        UIManager.put("OptionPane.buttonFont",        FONT_BTN);
        UIManager.put("TextField.font",               FONT_BODY);
        UIManager.put("TextArea.font",                FONT_BODY);
        UIManager.put("ComboBox.font",                FONT_BODY);
        UIManager.put("Label.font",                   FONT_BODY);
        UIManager.put("Button.font",                  FONT_BTN);
        UIManager.put("Table.font",                   FONT_BODY);
        UIManager.put("TableHeader.font",             FONT_BOLD);
        UIManager.put("TabbedPane.font",              FONT_BOLD);
        UIManager.put("ScrollPane.border",            BorderFactory.createEmptyBorder());
    }

    // ── Component factories ──────────────────────────────────

    /** Primary button (dark ink background). */
    public static JButton primaryBtn(String text) {
        return styledBtn(text, INK, WHITE);
    }

    /** Gold accent button. */
    public static JButton goldBtn(String text) {
        return styledBtn(text, GOLD, WHITE);
    }

    /** Success / green button. */
    public static JButton successBtn(String text) {
        return styledBtn(text, EMERALD, WHITE);
    }

    /** Danger / red button. */
    public static JButton dangerBtn(String text) {
        return styledBtn(text, CRIMSON, WHITE);
    }

    /** Outline (ghost) button. */
    public static JButton outlineBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setForeground(INK_2);
        btn.setBackground(WHITE);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PAPER_3, 1, true),
            BorderFactory.createEmptyBorder(7, 16, 7, 16)));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    private static JButton styledBtn(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        return btn;
    }

    /** Styled text field. */
    public static JTextField textField(String placeholder) {
        JTextField f = new JTextField(20);
        f.setFont(FONT_BODY);
        f.setBackground(PAPER);
        f.setForeground(INK);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PAPER_3, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        f.putClientProperty("placeholder", placeholder);
        return f;
    }

    /** Password field. */
    public static JPasswordField passwordField() {
        JPasswordField f = new JPasswordField(20);
        f.setFont(FONT_BODY);
        f.setBackground(PAPER);
        f.setForeground(INK);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PAPER_3, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return f;
    }

    /** Field label (all-caps small). */
    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(FONT_LABEL);
        l.setForeground(INK_3);
        return l;
    }

    /** Section heading label. */
    public static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_H2);
        l.setForeground(INK);
        return l;
    }

    /** Card panel (white, rounded-ish, with shadow border). */
    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PAPER_3, 1),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        return p;
    }

    /** Styled scroll pane. */
    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(WHITE);
        sp.setBackground(WHITE);
        return sp;
    }

    /** Style a JTable to match the design. */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(34);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(PAPER_2);
        table.setBackground(WHITE);
        table.setForeground(INK_2);
        table.setSelectionBackground(SKY_LT);
        table.setSelectionForeground(SKY);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        table.getTableHeader().setFont(FONT_LABEL);
        table.getTableHeader().setBackground(PAPER);
        table.getTableHeader().setForeground(INK_3);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, PAPER_3));

        // Alternating rows
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!sel) setBackground(row % 2 == 0 ? WHITE : PAPER);
                return this;
            }
        });
    }

    /** Badge label (coloured pill). */
    public static JLabel badge(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(FONT_SMALL);
        l.setForeground(fg);
        l.setBackground(bg);
        l.setOpaque(true);
        l.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return l;
    }

    /** Stat card panel for dashboard. */
    public static JPanel statCard(String label, String value, Color accent) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(3, 0, 0, 0, accent),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PAPER_3, 1),
                BorderFactory.createEmptyBorder(14, 18, 14, 18))));

        JLabel lbl = new JLabel(label.toUpperCase());
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(INK_3);

        JLabel val = new JLabel(value);
        val.setFont(new Font("Serif", Font.BOLD, 30));
        val.setForeground(INK);

        p.add(lbl, BorderLayout.NORTH);
        p.add(val, BorderLayout.CENTER);
        return p;
    }

    /** Horizontal rule separator. */
    public static JSeparator separator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(PAPER_3);
        return sep;
    }
}
