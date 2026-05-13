package com.lms;

import com.lms.ui.LoginFrame;
import com.lms.ui.UITheme;

import javax.swing.*;

/**
 * App — entry point for the Library Management System.
 *
 * Run:  java -cp ".:lib/*" com.lms.App
 * Or:   java -jar LMS.jar
 *
 * Group: Simpsons Rule | ECCI/ECSI 3205
 * Course: ECCI/ECSI 3205 — Object Oriented Programming
 */
public class App {

    public static void main(String[] args) {
        // Apply theme before any Swing component is created
        UITheme.applyTheme();

        // Launch on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                new LoginFrame().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Failed to start the application:\n" + e.getMessage(),
                    "Startup Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
