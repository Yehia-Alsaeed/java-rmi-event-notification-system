# Java RMI Event Notification System

A fully functional, distributed publish/subscribe event-notification system built with Java RMI and Swing. The application models a campus-style event broadcaster where publisher clients create event announcements under topic channels, subscriber clients choose the channels they care about, and a central RMI service delivers live notifications through remote callbacks.

The project demonstrates core distributed-systems concepts including remote interfaces, client registration, topic-based routing, callback-based notification delivery, centralized broker coordination, in-memory state management, and GUI clients running as separate processes.

## Tech Stack & Core Skills

- **Language:** Java (JDK 21)
- **Distributed Systems:** Java RMI (Remote Method Invocation), Remote Callbacks, Centralized Broker Coordination
- **Architecture Pattern:** Publish/Subscribe (Pub/Sub)
- **Concurrency:** Thread Synchronization, Thread-safe state management
- **UI:** Java Swing (GUI)
- **Build/Tools:** PowerShell, NetBeans/Ant

## System Architecture & Distributed Design

The service acts as a broker between independent publishers and subscribers. Publishers do not communicate directly with subscribers; they only send events to the remote service. Subscribers expose a remote callback object through `SubscriberInterface`, allowing the service to push matching events back to each subscribed client.

```text
Publisher GUI clients
        |
        | registerPublisher / publishEvent
        v
Central BUE RMI Service
        |
        | topic matching and subscriber lookup
        v
Subscriber RMI callbacks
        |
        | receiveNotification(Event)
        v
Subscriber GUI notification panels
```

**Distributed System Highlights:**
- **Centralized Broker Model:** The system uses a centralized broker, keeping routing logic robust and making the publish/subscribe flow scalable and easy to observe.
- **RMI Interfaces:** Remote interfaces strictly define the service contract (`BUEServiceInterface`) and the subscriber callback contract (`SubscriberInterface`).
- **Callback Delivery:** Subscriber callbacks are invoked remotely, meaning subscribers receive events instantly via push notifications without polling.
- **State Synchronization:** The service utilizes synchronized methods to protect shared in-memory maps for publishers, subscribers, topic subscriptions, and stored events.

## Features & Key Components

- **Central Broker (`BUEServiceImpl`):** A synchronized RMI service (running on port `600`) that tracks publishers, subscribers, topics, subscriptions, and stored events in memory.
- **Publishers:** Standalone GUI clients capable of registering, deregistering, and publishing events with a topic, title, message, publisher name, and timestamp.
- **Subscribers:** Standalone GUI clients capable of registering, discovering topics (e.g., `Engineering`, `Business`, `CS`, `Law`, `Dentistry`), subscribing/unsubscribing, and receiving live topic notifications.
- **Event Payload (`Event`):** A strictly defined serializable event payload passed across the network.
- **Log Monitor (`BUEServiceGUI`):** A live Swing monitor tracking timestamped server-side logs.

## Project Structure

```text
src/
  BUEService/                 RMI interfaces, service implementation, event model, service GUI
  publisher/                  Publisher Swing clients
  subscriber/                 Subscriber Swing clients and callback implementation
  bueeventnotificationsystem/ Default launcher for the service
nbproject/                    NetBeans project metadata
build.xml                     Ant/NetBeans build entry point
scripts/                      PowerShell helpers for local demos
```

## Requirements & Build

If you wish to compile and test this distributed system locally:
- **Requirements:** JDK 21, Windows (for PowerShell helper scripts).
- **Build:** From the repository root, run `.\scripts\run-service.ps1` (or compile manually with `javac` pointing to the `src` files).
- **Run:** First start the central service (`.\scripts\run-service.ps1`). Then, in separate terminals, start the publisher and subscriber clients (e.g., `.\scripts\run-publisher.ps1 -Publisher 1`, `.\scripts\run-subscriber.ps1 -Subscriber 1`). Detailed execution flow and manual steps are documented within the scripts themselves.
