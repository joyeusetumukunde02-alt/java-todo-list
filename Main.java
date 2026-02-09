package com.todo.app;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); } 
        catch (ClassNotFoundException e) { e.printStackTrace(); }

        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } 
        catch (Exception e) { }

        SwingUtilities.invokeLater(Main::showWelcomeScreen);
    }

    private static void showWelcomeScreen() {
        JFrame welcomeFrame = new JFrame("Welcome to ToDoListApp");
        welcomeFrame.setSize(500, 350);
        welcomeFrame.setLocationRelativeTo(null);
        welcomeFrame.setUndecorated(true);
        welcomeFrame.setResizable(false);
        welcomeFrame.setOpacity(0f);

        JPanel panel = new JPanel(null); // custom positioning
        panel.setBackground(new Color(50, 150, 250));

        // Logo
        ImageIcon logoIcon = new ImageIcon("resources/logo.png"); // add your logo here
        JLabel logoLabel = new JLabel(logoIcon);
        logoLabel.setBounds(150, -100, 200, 100); // start off-screen
        panel.add(logoLabel);

        // Title
        JLabel titleLabel = new JLabel("Welcome to ToDoListApp!", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(50, 100, 400, 30);
        panel.add(titleLabel);

        // Task label
        JLabel taskLabel = new JLabel("Loading tasks...", SwingConstants.CENTER);
        taskLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        taskLabel.setForeground(Color.WHITE);
        taskLabel.setBounds(50, 140, 400, 25);
        panel.add(taskLabel);

        // Progress bar
        JProgressBar progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(0, 200, 100));
        progressBar.setBounds(50, 180, 400, 25);
        panel.add(progressBar);

        welcomeFrame.add(panel);
        welcomeFrame.setVisible(true);

        // Fade-in effect
        new Thread(() -> {
            for (float i = 0; i <= 1f; i += 0.05f) {
                float opacity = i;
                SwingUtilities.invokeLater(() -> welcomeFrame.setOpacity(opacity));
                try { Thread.sleep(50); } catch (InterruptedException ignored) {}
            }
        }).start();

        // Slide-down + bounce animation
        new Thread(() -> {
            int y = -100;
            int targetY = 20;
            while (y < targetY) {
                int finalY = y;
                SwingUtilities.invokeLater(() -> logoLabel.setLocation(logoLabel.getX(), finalY));
                y += 5;
                try { Thread.sleep(20); } catch (InterruptedException ignored) {}
            }
            // Bounce effect
            int[] bounce = {0, -10, 5, -5, 2, -2, 0};
            for (int b : bounce) {
                int finalY = targetY + b;
                SwingUtilities.invokeLater(() -> logoLabel.setLocation(logoLabel.getX(), finalY));
                try { Thread.sleep(80); } catch (InterruptedException ignored) {}
            }
        }).start();

        // Load tasks safely
        new Thread(() -> {
            List<String> taskTitles = new ArrayList<>();
            try {
                TaskDAO dao = new TaskDAO();
                List<Task> tasks = dao.getAllTasks();
                if (!tasks.isEmpty()) {
                    for (Task t : tasks) taskTitles.add(t.getTitle());
                } else {
                    taskTitles.add("No tasks yet");
                }
            } catch (Exception e) {
                Collections.addAll(taskTitles,
                        "Buy groceries", "Finish homework", "Call friend",
                        "Clean room", "Pay bills");
            }

            Collections.shuffle(taskTitles);

            int stepsPerTask = 20;
            int totalSteps = taskTitles.size() * stepsPerTask;
            int step = 0;

            for (String task : taskTitles) {
                for (int i = 0; i < stepsPerTask; i++) {
                    int progress = (int) ((++step * 100.0) / totalSteps);
                    SwingUtilities.invokeLater(() -> {
                        progressBar.setValue(progress);
                        progressBar.setString("Loading tasks... " + progress + "%");
                        taskLabel.setText("Loading: " + task);
                    });
                    try { Thread.sleep(50); } catch (InterruptedException ignored) {}
                }
            }

            SwingUtilities.invokeLater(() -> {
                welcomeFrame.dispose();
                new MainFrame().setVisible(true);
            });
        }).start();
    }
}
