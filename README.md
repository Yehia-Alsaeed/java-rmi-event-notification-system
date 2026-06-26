# Java RMI Event Notification System

A distributed publish/subscribe event-notification system built with Java RMI and Swing. The application models a campus-style event broadcaster where publisher clients create event announcements under topic channels, subscriber clients choose the channels they care about, and a central RMI service delivers live notifications through remote callbacks.

The project demonstrates core distributed-systems concepts including remote interfaces, client registration, topic-based routing, callback-based notification delivery, centralized broker coordination, in-memory state management, and GUI clients running as separate processes.

## Features

- Java RMI service broker running on port `600`.
- Publisher registration and deregistration.
- Subscriber registration, deregistration, topic subscription, and unsubscription.
- Topic discovery for `Engineering`, `Business`, `CS`, `Law`, and `Dentistry`.
- Event publishing with topic, title, message, publisher name, and timestamp.
- Remote callback delivery from the service to subscribed clients.
- Swing publisher GUIs for entering and publishing event announcements.
- Swing subscriber GUIs for receiving live topic notifications.
- Swing service monitor for timestamped server-side logs.
- In-memory event storage per topic during the service lifetime.

## Architecture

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

The service acts as a broker between independent publishers and subscribers. Publishers do not communicate directly with subscribers; they only send events to the remote service. Subscribers expose a remote callback object through `SubscriberInterface`, allowing the service to push matching events back to each subscribed client.

## Project Structure

```text
src/
  BUEService/                 RMI interfaces, service implementation, event model, service GUI
  publisher/                  Publisher Swing clients
  subscriber/                 Subscriber Swing clients and callback implementation
  bueeventnotificationsystem/ Default launcher for the service
nbproject/                    NetBeans project metadata
build.xml                     Ant/NetBeans build entry point
manifest.mf                   JAR manifest
scripts/                      PowerShell helpers for local demos
```

## Key Classes

- `BUEServiceInterface`: remote service contract for publishers and subscribers.
- `BUEServiceImpl`: synchronized broker implementation that tracks publishers, subscribers, topics, subscriptions, and stored events.
- `SubscriberInterface`: remote callback contract used by the service to deliver notifications.
- `Event`: serializable event payload with topic, title, message, timestamp, and publisher name.
- `BUEServiceMain`: starts the RMI registry, creates the service implementation, and binds it as `BUEService`.
- `BUEServiceGUI`: service monitor window for timestamped broker logs.
- `Publisher1`, `Publisher2`, `Publisher3`: standalone publisher clients.
- `Subscriber1`, `Subscriber2`, `Subscriber3`: standalone subscriber clients.

## Requirements

- JDK `21`
- NetBeans is optional, but the project includes NetBeans metadata and an Ant build file.

## Build From Terminal

From the repository root:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$root = (Get-Location).Path + [IO.Path]::DirectorySeparatorChar
Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName.Substring($root.Length) } | Set-Content -Encoding ASCII sources.txt
javac -encoding UTF-8 -d out '@sources.txt'
```

## Run From Terminal

Start the central service first:

```powershell
java -cp out BUEService.BUEServiceMain
```

Then start publishers and subscribers in separate terminals:

```powershell
java -cp out publisher.Publisher1
java -cp out publisher.Publisher2
java -cp out publisher.Publisher3
```

```powershell
java -cp out subscriber.Subscriber1
java -cp out subscriber.Subscriber2
java -cp out subscriber.Subscriber3
```

## Demo Scripts

The `scripts/` folder includes PowerShell launchers that compile the project into the ignored `out/` directory before starting each process.

Start the service:

```powershell
.\scripts\run-service.ps1
```

Start a publisher client:

```powershell
.\scripts\run-publisher.ps1 -Publisher 1
```

Start a subscriber client:

```powershell
.\scripts\run-subscriber.ps1 -Subscriber 1
```

Use `-Publisher 2`, `-Publisher 3`, `-Subscriber 2`, or `-Subscriber 3` to open the other client variants. If the project is already compiled, pass `-SkipBuild` to launch without recompiling.

## Typical Demo Flow

1. Start `BUEService.BUEServiceMain` and keep the service monitor open.
2. Start one or more subscriber clients.
3. Register each subscriber with a unique name.
4. Subscribe each subscriber to one or more topic channels.
5. Start one or more publisher clients.
6. Register each publisher with a unique name.
7. Publish an event by selecting a topic and entering a title and message.
8. Confirm that only subscribers registered to that topic receive the notification.

## Distributed Systems Notes

- The system uses a centralized broker model, which keeps routing logic straightforward and makes the publish/subscribe flow easy to observe.
- RMI remote interfaces define the service contract and subscriber callback contract.
- The service uses synchronized methods to protect shared in-memory maps for publishers, subscribers, topic subscriptions, and stored events.
- Subscriber callbacks are invoked remotely, so subscribers can receive events without polling.
- The current design is intended for local distributed-systems demonstration. It does not include broker replication, persistent event storage, dynamic topic management, or automatic failover.
