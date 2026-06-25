package publisher;

import BUEService.BUEServiceInterface;
import BUEService.Event;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class Publisher1 extends UnicastRemoteObject {
    private String publisherName;
    private BUEServiceInterface service;
    private boolean registered = false;

    private JFrame frame;
    private JTextField nameField;
    private JButton registerBtn;
    private JComboBox<String> topicBox;
    private JTextField titleField;
    private JTextArea messageArea;
    private JButton publishBtn;
    private JLabel statusLabel;

    public Publisher1() throws RemoteException {
        super();
        System.setProperty("java.rmi.server.hostname", "127.0.0.1");
        createGUI();
    }

    private boolean initService(String name) {
        try {
            this.publisherName = name;
            service = (BUEServiceInterface) Naming.lookup("rmi://localhost:600/BUEService");
            service.registerPublisher(publisherName);
            System.out.println("Connected and registered as publisher: " + publisherName);
            this.registered = true;
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            setStatus("Failed to connect/register with BUE Service: " + e.getMessage(), true);
            JOptionPane.showMessageDialog(frame, "Failed to connect/register with BUE Service: " + e.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
            this.registered = false;
            return false;
        }
    }

        // Handle deregistration on close
    private void createGUI() {
        frame = new JFrame("Publisher - Not Registered");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                shutdown();
            }
        });

        frame.setSize(450, 450);
        frame.setLayout(new BorderLayout(10, 10));
        frame.getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Registration Panel
        JPanel registrationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel nameLabel = new JLabel("Enter Name:");
        nameField = new JTextField(15);
        registerBtn = new JButton("Register");
        registerBtn.addActionListener(this::registerPublisherAction);
        registrationPanel.add(nameLabel);
        registrationPanel.add(nameField);
        registrationPanel.add(registerBtn);

        // Publishing Panel
        JPanel publishingPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 2, 2, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel topicLabel = new JLabel("Select Channel:");
        topicBox = new JComboBox<>();
        topicBox.setPreferredSize(new Dimension(200, 25));
        topicBox.setEnabled(false);

        JLabel titleLabel = new JLabel("Event Title:");
        titleField = new JTextField();
        titleField.setEnabled(false);

        JLabel messageLabel = new JLabel("Event Message:");
        messageArea = new JTextArea(5, 20);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setEnabled(false);
        JScrollPane messageScroll = new JScrollPane(messageArea);

        publishBtn = new JButton("Publish Event");
        publishBtn.addActionListener(this::publishEvent);
        publishBtn.setEnabled(false);

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        publishingPanel.add(topicLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        publishingPanel.add(topicBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.WEST; gbc.weightx = 0.0;
        publishingPanel.add(titleLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        publishingPanel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.NORTHWEST; gbc.weightx = 0.0;
        publishingPanel.add(messageLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1.0; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
        publishingPanel.add(messageScroll, gbc);

        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.add(registrationPanel);
        topContainer.add(publishingPanel);

        statusLabel = new JLabel("Status: Please enter your name and click Register.");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        frame.add(statusLabel, BorderLayout.NORTH);
        frame.add(topContainer, BorderLayout.CENTER);
        frame.add(publishBtn, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    private void registerPublisherAction(ActionEvent e) {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            setStatus("Publisher name cannot be empty.", true);
            JOptionPane.showMessageDialog(frame, "Publisher name cannot be empty.", "Registration Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setStatus("Registering " + name + "...", false);
        nameField.setEnabled(false);
        registerBtn.setEnabled(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return initService(name);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        frame.setTitle("Publisher - " + publisherName);
                        setStatus("Registered as " + publisherName + ". Ready to publish.", false);
                        topicBox.setEnabled(true);
                        titleField.setEnabled(true);
                        messageArea.setEnabled(true);
                        publishBtn.setEnabled(true);
                        loadTopics();
                    } else {
                        nameField.setEnabled(true);
                        registerBtn.setEnabled(true);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    setStatus("Registration failed: " + ex.getMessage(), true);
                    JOptionPane.showMessageDialog(frame, "Registration failed: " + ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
                    nameField.setEnabled(true);
                    registerBtn.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void loadTopics() {
        try {
            List<String> topics = service.getAvailableTopics();
            topicBox.removeAllItems();
            if (topics.isEmpty()) {
                topicBox.addItem("No channels available");
                topicBox.setEnabled(false);
                publishBtn.setEnabled(false);
            } else {
                for (String topic : topics) {
                    topicBox.addItem(topic);
                }
                topicBox.setEnabled(true);
                publishBtn.setEnabled(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            topicBox.addItem("Error loading channels");
            topicBox.setEnabled(false);
            publishBtn.setEnabled(false);
            setStatus("Error loading channels: " + e.getMessage(), true);
        }
    }

    private void publishEvent(ActionEvent e) {
        if (!registered) {
            setStatus("Please register first.", true);
            return;
        }
        try {
            String topic = (String) topicBox.getSelectedItem();
            String title = titleField.getText().trim();
            String message = messageArea.getText().trim();

            if (topic == null || topic.equals("No channels available") || topic.equals("Error loading channels")) {
                setStatus("Please select a valid channel.", true);
                JOptionPane.showMessageDialog(frame, "Please select a valid channel.", "Publish Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (title.isEmpty() || message.isEmpty()) {
                setStatus("Title and message cannot be empty.", true);
                JOptionPane.showMessageDialog(frame, "Title and message cannot be empty.", "Publish Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Event event = new Event(topic, title, message, publisherName);
            service.publishEvent(publisherName, event);
            setStatus("Event published successfully to channel: " + topic, false);
            JOptionPane.showMessageDialog(frame, "Event published successfully to channel: " + topic, "Publish Success", JOptionPane.INFORMATION_MESSAGE);

            messageArea.setText("");

        } catch (Exception ex) {
            ex.printStackTrace();
            setStatus("Failed to publish event: " + ex.getMessage(), true);
            JOptionPane.showMessageDialog(frame, "Failed to publish event: " + ex.getMessage(), "Publish Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setStatus(String message, boolean isError) {
        if (statusLabel != null) {
            SwingUtilities.invokeLater(() -> {
                statusLabel.setText("Status: " + message);
                statusLabel.setForeground(isError ? Color.RED : Color.BLUE);
            });
        }
    }

    private void shutdown() {
        System.out.println("Shutting down publisher: " + (registered ? publisherName : "(Not Registered)"));
        setStatus("Shutting down...", false);
        if (registered && service != null) {
            try {
                service.deregisterPublisher(publisherName);
                System.out.println("Deregistered from service: " + publisherName);
            } catch (RemoteException e) {
                System.err.println("Error deregistering publisher: " + e.getMessage());
            }
        }

        if (frame != null) {
             frame.dispose();
        }
        System.exit(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new Publisher1();
            } catch (RemoteException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Failed to create publisher object: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}