package BUEService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;

public class BUEServiceImpl extends UnicastRemoteObject implements BUEServiceInterface {

    private final List<String> availableTopics;
    private final Map<String, SubscriberInterface> subscribers;
    private final Map<String, Set<String>> topicSubscriptions;
    private final Map<String, List<Event>> storedEvents;
    private final Set<String> publishers;
    private final ServiceLogger logger;

    public BUEServiceImpl(ServiceLogger logger) throws RemoteException {
        super();
        this.logger = logger;
        availableTopics = new ArrayList<>(Arrays.asList(
            "Engineering", "Business", "CS", "Law", "Dentistry"
        ));

        subscribers = new HashMap<>();
        topicSubscriptions = new HashMap<>();
        storedEvents = new HashMap<>();
        publishers = new HashSet<>();

        for (String topic : availableTopics) {
            topicSubscriptions.put(topic, new HashSet<>());
            storedEvents.put(topic, new ArrayList<>());
        }

        log("BUE Service Initialized.");
    }

    private void log(String message) {
        if (logger != null) {
            logger.log(message);
        } else {
            System.out.println(message);
        }
    }

    @Override
    public synchronized void registerPublisher(String name) throws RemoteException {
        if (publishers.add(name)) {
            log("Publisher registered: " + name);
        }
    }

    @Override
    public synchronized void deregisterPublisher(String name) throws RemoteException {
        if (publishers.remove(name)) {
             log("Publisher deregistered: " + name);
        }
    }

    @Override
    public synchronized void registerSubscriber(String name, SubscriberInterface subscriber) throws RemoteException {
        if (!subscribers.containsKey(name)) {
            subscribers.put(name, subscriber);
            log("Subscriber registered: " + name);
        } else {
             log("Subscriber re-registered: " + name);
             subscribers.put(name, subscriber);
        }
    }

    @Override
    public synchronized void deregisterSubscriber(String name) throws RemoteException {
        if (subscribers.remove(name) != null) {
            for (Set<String> subs : topicSubscriptions.values()) {
                subs.remove(name);
            }
            log("Subscriber deregistered: " + name);
        }
    }

    @Override
    public List<String> getAvailableTopics() throws RemoteException {
        return new ArrayList<>(availableTopics);
    }

    @Override
    public synchronized void subscribe(String subscriberName, String topic) throws RemoteException {
        Set<String> subs = topicSubscriptions.get(topic);
        if (subs != null) {
            if (subs.add(subscriberName)) {
                 log(subscriberName + " subscribed to " + topic);
            }
        }
    }

    @Override
    public synchronized void unsubscribe(String subscriberName, String topic) throws RemoteException {
         Set<String> subs = topicSubscriptions.get(topic);
        if (subs != null) {
            if (subs.remove(subscriberName)) {
                 log(subscriberName + " unsubscribed from " + topic);
            }
        }
    }

    @Override
    public synchronized void publishEvent(String publisherName, Event event) throws RemoteException {
        if (!publishers.contains(publisherName)) {
            log("Event received from unregistered publisher: " + publisherName + ". Ignoring.");
            return;
        }

        String topic = event.getTopic();
        log("[" + publisherName + "] Published Event to [" + topic + "]: Title=\'" + event.getTitle() + "\', Message=\'" + event.getMessage() + "\'");

        // Store event
        List<Event> topicEvents = storedEvents.get(topic);
        if (topicEvents != null) {
            topicEvents.add(event);
        }

        Set<String> subs = topicSubscriptions.get(topic);
        if (subs != null && !subs.isEmpty()) {
            Set<String> subscribersToNotify = new HashSet<>(subs);
            for (String subscriberName : subscribersToNotify) {
                SubscriberInterface subscriber = subscribers.get(subscriberName);
                if (subscriber != null) {
                    try {
                        subscriber.receiveNotification(event);
                    } catch (RemoteException e) {
                        log("Failed to notify " + subscriberName + ". Error: " + e.getMessage() + ". Removing potentially dead subscriber.");
                    }
                } else {
                    log("Subscriber object not found for name: " + subscriberName + ", but was in subscription list for topic " + topic + ". Cleaning up.");
                    topicSubscriptions.get(topic).remove(subscriberName);
                }
            }
        }
    }
}