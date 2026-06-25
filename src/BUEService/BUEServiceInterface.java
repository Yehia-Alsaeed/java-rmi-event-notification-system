package BUEService;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface BUEServiceInterface extends Remote {
    void registerPublisher(String name) throws RemoteException;
    void deregisterPublisher(String name) throws RemoteException;

    void registerSubscriber(String name, SubscriberInterface subscriber) throws RemoteException;
    void deregisterSubscriber(String name) throws RemoteException;

    List<String> getAvailableTopics() throws RemoteException;
    void subscribe(String subscriberName, String topic) throws RemoteException;
    void unsubscribe(String subscriberName, String topic) throws RemoteException;

    void publishEvent(String publisherName, Event event) throws RemoteException;
}