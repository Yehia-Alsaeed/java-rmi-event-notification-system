package subscriber;

import BUEService.BUEServiceInterface;
import BUEService.Event;
import BUEService.SubscriberInterface;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class Subscriber1 extends UnicastRemoteObject implements SubscriberInterface {
    private String subscriberName;
    private BUEServiceInterface service;
    private boolean registered = false;

    private JFrame frame;
    private JTextField nameField;
    private JButton registerBtn;
    private JComboBox<String> topicBox;
    private JTextArea notificationArea;
    private JLabel statusLabel;
    private JButton subscribeBtn;
    private JButton unsubscribeBtn;
    private Set<String> currentlySubscribedTopics;

    public Subscriber1() throws RemoteException {
        super();
        this.currentlySubscribedTopics = new HashSet<>();
        System.setProperty("java.rmi.server.hostname", "127.0.0.1");
        createGUI();
    }

    private boolean initService(String name) {
        try {
            this.subscriberName = name;
            service = (BUEServiceInterface) Naming.lookup("rmi://localhost:600/BUEService");
            service.registerSubscriber(subscriberName, this);
            System.out.println("Connected and registered as subscriber: " + subscriberName);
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

    private void createGUI() {
        frame = new JFrame("Subscriber - Not Registered");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                shutdown();
            }
        });

        frame.setSize(550, 450);
        frame.setLayout(new BorderLayout(10, 10));
        frame.getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Registration Panel
        JPanel registrationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel nameLabel = new JLabel("Enter Name:");
        nameField = new JTextField(15);
        registerBtn = new JButton("Register");
        registerBtn.addActionListener(this::registerSubscriberAction);
        registrationPanel.add(nameLabel);
        registrationPanel.add(nameField);
        registrationPanel.add(registerBtn);

        // Subscription Panel
        JPanel subscriptionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel topicLabel = new JLabel("Select Channel:");
        topicBox = new JComboBox<>();
        topicBox.setPreferredSize(new Dimension(150, 25));
        topicBox.setEnabled(false);

        subscribeBtn = new JButton("Subscribe");
        subscribeBtn.addActionListener(this::subscribeToTopic);
        subscribeBtn.setEnabled(false);

        unsubscribeBtn = new JButton("Unsubscribe");
        unsubscribeBtn.addActionListener(this::unsubscribeFromTopic);
        unsubscribeBtn.setEnabled(false);

        subscriptionPanel.add(topicLabel);
        subscriptionPanel.add(topicBox);
        subscriptionPanel.add(subscribeBtn);
        subscriptionPanel.add(unsubscribeBtn);

        JPanel topPanelContainer = new JPanel();
        topPanelContainer.setLayout(new BoxLayout(topPanelContainer, BoxLayout.Y_AXIS));
        topPanelContainer.add(registrationPanel);
        topPanelContainer.add(subscriptionPanel);

        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        JLabel notificationLabel = new JLabel("Received Notifications:");
        notificationArea = new JTextArea(10, 30);
        notificationArea.setEditable(false);
        notificationArea.setLineWrap(true);
        notificationArea.setWrapStyleWord(true);
        JScrollPane notificationScroll = new JScrollPane(notificationArea);

        centerPanel.add(notificationLabel, BorderLayout.NORTH);
        centerPanel.add(notificationScroll, BorderLayout.CENTER);

        statusLabel = new JLabel("Status: Please enter your name and click Register.");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        // Add Panels to Frame
        frame.add(topPanelContainer, BorderLayout.NORTH);
        frame.add(centerPanel, BorderLayout.CENTER);
        frame.add(statusLabel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    private void registerSubscriberAction(ActionEvent e) {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            setStatus("Subscriber name cannot be empty.", true);
            JOptionPane.showMessageDialog(frame, "Subscriber name cannot be empty.", "Registration Error", JOptionPane.WARNING_MESSAGE);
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
                        frame.setTitle("Subscriber - " + subscriberName);
                        setStatus("Registered as " + subscriberName + ". Select a channel.", false);
                        topicBox.setEnabled(true);
                        subscribeBtn.setEnabled(true);
                        unsubscribeBtn.setEnabled(true);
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
                subscribeBtn.setEnabled(false);
                unsubscribeBtn.setEnabled(false);
            } else {
                for (String topic : topics) {
                    topicBox.addItem(topic);
                }
                topicBox.setEnabled(true);
                subscribeBtn.setEnabled(true);
                unsubscribeBtn.setEnabled(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            topicBox.addItem("Error loading channels");
            topicBox.setEnabled(false);
            subscribeBtn.setEnabled(false);
            unsubscribeBtn.setEnabled(false);
            setStatus("Error loading channels: " + e.getMessage(), true);
        }
    }

    private void subscribeToTopic(ActionEvent e) {
        if (!registered) {
            setStatus("Please register first.", true);
            return;
        }
        String topic = (String) topicBox.getSelectedItem();
        if (topic == null || topic.equals("No channels available") || topic.equals("Error loading channels")) {
             setStatus("Please select a valid channel.", true);
             return;
        }

        if (currentlySubscribedTopics.contains(topic)) {
            setStatus("Already subscribed to " + topic + ".", false);
            return;
        }

        setStatus("Subscribing to " + topic + "...", false);
        subscribeBtn.setEnabled(false);
        unsubscribeBtn.setEnabled(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                service.subscribe(subscriberName, topic);
                return true;
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        currentlySubscribedTopics.add(topic);
                        setStatus("Successfully subscribed to " + topic + ". Waiting for notifications...", false);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    String errorMsg = (ex.getCause() != null) ? ex.getCause().getMessage() : ex.getMessage();
                    setStatus("Failed to subscribe to " + topic + ": " + errorMsg, true);
                    JOptionPane.showMessageDialog(frame, "Failed to subscribe to topic: " + errorMsg, "Subscription Error", JOptionPane.ERROR_MESSAGE);
                }
                if (registered && topicBox.getItemCount() > 0 && !topicBox.getSelectedItem().toString().startsWith("No channels") && !topicBox.getSelectedItem().toString().startsWith("Error")) {
                    subscribeBtn.setEnabled(true);
                    unsubscribeBtn.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void unsubscribeFromTopic(ActionEvent e) {
        if (!registered) {
            setStatus("Please register first.", true);
            return;
        }
        String topic = (String) topicBox.getSelectedItem();
        if (topic == null || topic.equals("No channels available") || topic.equals("Error loading channels")) {
             setStatus("Please select a valid channel to unsubscribe from.", true);
             return;
        }

        if (!currentlySubscribedTopics.contains(topic)) {
            setStatus("Not currently subscribed to " + topic + ".", false);
            return;
        }

        setStatus("Unsubscribing from " + topic + "...", false);
        subscribeBtn.setEnabled(false);
        unsubscribeBtn.setEnabled(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                service.unsubscribe(subscriberName, topic);
                return true;
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        currentlySubscribedTopics.remove(topic);
                        setStatus("Successfully unsubscribed from " + topic + ".", false);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    String errorMsg = (ex.getCause() != null) ? ex.getCause().getMessage() : ex.getMessage();
                    setStatus("Failed to unsubscribe from " + topic + ": " + errorMsg, true);
                    JOptionPane.showMessageDialog(frame, "Failed to unsubscribe from topic: " + errorMsg, "Unsubscribe Error", JOptionPane.ERROR_MESSAGE);
                }
                if (registered && topicBox.getItemCount() > 0 && !topicBox.getSelectedItem().toString().startsWith("No channels") && !topicBox.getSelectedItem().toString().startsWith("Error")) {
                    subscribeBtn.setEnabled(true);
                    unsubscribeBtn.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    @Override
    public void receiveNotification(Event event) throws RemoteException {
        if (!registered) return;

        if (currentlySubscribedTopics.contains(event.getTopic())) {
            System.out.println("RMI Callback receiveNotification called for: " + subscriberName + " Channel: " + event.getTopic());
            SwingUtilities.invokeLater(() -> {
                if (notificationArea != null && event != null) {
                    System.out.println("Updating GUI for: " + subscriberName);
                    notificationArea.append(event.toString() + "\n");
                    setStatus("Received notification on channel: " + event.getTopic(), false);
                    notificationArea.setCaretPosition(notificationArea.getDocument().getLength());
                } else {
                    System.err.println("Error updating GUI: notificationArea or event is null for " + subscriberName);
                }
            });
        } else {
             System.out.println("Received notification for unsubscribed topic " + event.getTopic() + " for " + subscriberName + ". Ignoring.");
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
        System.out.println("Shutting down subscriber: " + (registered ? subscriberName : "(Not Registered)"));
        setStatus("Shutting down...", false);
        if (registered && service != null) {
            try {
                service.deregisterSubscriber(subscriberName);
                System.out.println("Deregistered from service: " + subscriberName);
            } catch (RemoteException e) {
                System.err.println("Error deregistering subscriber: " + e.getMessage());
            }
        }
        try {
            UnicastRemoteObject.unexportObject(this, true);
            System.out.println("Unexported subscriber object: " + subscriberName);
        } catch (Exception e) {
            System.err.println("Error unexporting subscriber object: " + e.getMessage());
        }

        if (frame != null) {
             frame.dispose();
        }
        System.exit(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new Subscriber1();
            } catch (RemoteException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Failed to create subscriber object: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}