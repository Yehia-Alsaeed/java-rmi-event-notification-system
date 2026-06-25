package BUEService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// GUI for the BUE Service Monitor
public class BUEServiceGUI implements ServiceLogger {
    private JFrame frame;
    private JTextArea logArea;
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");

    public BUEServiceGUI() {
        createAndShowGUI();
    }

    private void createAndShowGUI() {
        frame = new JFrame("BUE Service Monitor");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 400);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(logArea);

        frame.getContentPane().add(scrollPane, BorderLayout.CENTER);

        SwingUtilities.invokeLater(() -> frame.setVisible(true));
    }

    @Override
    public void log(String message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = dtf.format(LocalDateTime.now());
            logArea.append("[" + timestamp + "] " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

}