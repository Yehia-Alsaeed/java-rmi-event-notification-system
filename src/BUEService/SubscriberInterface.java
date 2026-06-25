package BUEService;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface SubscriberInterface extends Remote {
    void receiveNotification(Event event) throws RemoteException;
}