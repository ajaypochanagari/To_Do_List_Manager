package org.example;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        TaskManager taskManager = new TaskManager();
        SwingUtilities.invokeLater(() -> {
            /*
            Ensures that GUI code runs on the Event
            Dispatch Thread (Swing rule: never update
            UI from the main thread).
             */
            TodoListFrame frame = new TodoListFrame(taskManager);
            //Creates the main GUI window (extends JFrame).
            frame.setVisible(true);
        });
    }
}