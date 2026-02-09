package com.todo.app;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MainFrame extends JFrame {

    private TaskDAO taskDAO = new TaskDAO();
    private JTable table;
    private DefaultTableModel model;

    public MainFrame() {
        setTitle("To-Do List App");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ---------- HEADER ----------
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220,220,220)));

        JLabel title = new JLabel("My Tasks");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));
        header.add(title, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        JButton addBtn = createButton("Add", new Color(40, 167, 69));
        JButton toggleBtn = createButton("Toggle", new Color(108, 117, 125));
        JButton deleteBtn = createButton("Delete", new Color(220, 53, 69));
        JButton refreshBtn = createButton("Refresh", new Color(23, 162, 184));

        buttonPanel.add(addBtn);
        buttonPanel.add(toggleBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(refreshBtn);

        header.add(buttonPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ---------- TABLE ----------
        model = new DefaultTableModel(
                new Object[]{"ID", "Title", "Description", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        table.removeColumn(table.getColumnModel().getColumn(0)); // hide ID
        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setFillsViewportHeight(true);
        table.setShowGrid(false);

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(248, 249, 250));
        table.getTableHeader().setForeground(Color.DARK_GRAY);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(new Color(245, 247, 250));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        add(scrollPane, BorderLayout.CENTER);

        // ---------- APPLY CUSTOM CELL RENDERER ----------
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(new TaskCellRenderer());
        }

        // ---------- BUTTON ACTIONS ----------
        addBtn.addActionListener(e -> addTask());
        toggleBtn.addActionListener(e -> toggleDone());
        deleteBtn.addActionListener(e -> deleteTask());
        refreshBtn.addActionListener(e -> loadTasks());

        loadTasks(); // load tasks on startup
    }

    // ---------- BUTTON STYLE + HOVER ----------
    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(100, 34));

        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(bg.brighter());
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(bg);
            }
        });

        return btn;
    }

    // ---------- LOAD TASKS ----------
    private void loadTasks() {
        model.setRowCount(0);
        try {
            List<Task> tasks = taskDAO.getAllTasks();
            for (Task t : tasks) {
                model.addRow(new Object[]{
                        t.getId(),
                        t.getTitle(),
                        t.getDescription(),
                        t.isDone() ? "Done" : "Pending"  // Status text
                });
            }
        } catch (SQLException e) {
            showError(e);
        }
    }

    // ---------- ADD TASK ----------
    private void addTask() {
        JTextField titleField = new JTextField();
        JTextArea descArea = new JTextArea(5, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        // Bold Title label, normal Description label
        JLabel titleLabel = new JLabel("Title:");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        Object[] fields = {
                titleLabel, titleField,
                descLabel, new JScrollPane(descArea)
        };

        int option = JOptionPane.showConfirmDialog(
                this, fields, "Add Task", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            if (titleField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title cannot be empty");
                return;
            }
            try {
                taskDAO.addTask(new Task(
                        titleField.getText(),
                        descArea.getText(),
                        false
                ));
                loadTasks();
            } catch (SQLException e) {
                showError(e);
            }
        }
    }

    // ---------- TOGGLE DONE ----------
    private void toggleDone() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a task first");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (int) model.getValueAt(modelRow, 0);

        String status = (String) model.getValueAt(modelRow, 3); // Done / Pending
        boolean done = "Done".equalsIgnoreCase(status);

        try {
            taskDAO.updateTaskStatus(id, !done); // toggle in DB
            loadTasks(); // refresh table
        } catch (SQLException e) {
            showError(e);
        }
    }

    // ---------- DELETE TASK ----------
    private void deleteTask() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a task first");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (int) model.getValueAt(modelRow, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this, "Delete this task?", "Confirm",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                taskDAO.deleteTask(id);
                loadTasks();
            } catch (SQLException e) {
                showError(e);
            }
        }
    }

    private void showError(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
        e.printStackTrace();
    }

    // ---------- CUSTOM CELL RENDERER ----------
    private class TaskCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            // Title column → bold, black
            if (column == 0) {
                setFont(getFont().deriveFont(Font.BOLD));
                setForeground(Color.BLACK);
            }
            // Description column → plain, dark gray
            else if (column == 1) {
                setFont(getFont().deriveFont(Font.PLAIN));
                setForeground(Color.DARK_GRAY);
            }
            // Status column → green
            else if (column == 2) {
                setFont(new Font("Segoe UI Symbol", Font.PLAIN, 14));
                //setFont(getFont().deriveFont(Font.PLAIN));
                String status = value.toString();
                if ("Done".equalsIgnoreCase(status)) {
                    setText("✓");
                    setForeground(new Color(0, 128, 0)); // dark green
                } else {
                    setForeground(new Color(0, 180, 0)); // lighter green for Pending
                }
            }
            // ID column or others → plain black
            else {
                setFont(getFont().deriveFont(Font.PLAIN));
                setForeground(Color.BLACK);
            }

            // Row selection highlight
            if (isSelected) {
                setBackground(new Color(220, 240, 255));
            } else {
                setBackground(Color.WHITE);
            }

            return this;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
