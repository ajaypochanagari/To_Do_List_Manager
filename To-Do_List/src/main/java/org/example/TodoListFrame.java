package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TodoListFrame extends JFrame implements TaskChangeListener {
    private TaskManager taskManager;
    private DefaultListModel<String> listModel;
    private JList<String> taskList;

    public TodoListFrame(TaskManager taskManager) {
        this.taskManager = taskManager;
        taskManager.addTaskChangeListener(this);

        setTitle("To-Do List Manager");
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Task input panel
        JPanel inputPanel = new JPanel();
        JTextField taskInput = new JTextField(20);
        JButton addButton = new JButton("Add Task");

        addButton.addActionListener(e -> {
            String taskDesc = taskInput.getText().trim();
            if (!taskDesc.isEmpty()) {
                taskManager.addTask(taskDesc);
                taskInput.setText("");
            }
        });

        inputPanel.add(taskInput);
        inputPanel.add(addButton);
        add(inputPanel, BorderLayout.NORTH);

        // Task list panel
        listModel = new DefaultListModel<>();
        taskList = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(taskList);
        add(scrollPane, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonPanel = new JPanel();
        JButton completeButton = new JButton("Mark Completed");
        JButton deleteButton = new JButton("Delete Task");

        completeButton.addActionListener(e -> {
            int selectedIndex = taskList.getSelectedIndex();
            if (selectedIndex != -1) {
                taskManager.markTaskCompleted(selectedIndex);
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedIndex = taskList.getSelectedIndex();
            if (selectedIndex != -1) {
                taskManager.deleteTask(selectedIndex);
            }
        });

        buttonPanel.add(completeButton);
        buttonPanel.add(deleteButton);
        add(buttonPanel, BorderLayout.SOUTH);

        updateTaskList(); // Initial load
    }

    @Override
    public void onTaskChanged() {
        updateTaskList();
    }

    private void updateTaskList() {
        listModel.clear();
        for (Task task : taskManager.getTasks()) {
            listModel.addElement(task.toString());
        }
    }
}