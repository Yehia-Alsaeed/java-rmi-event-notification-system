package BUEService;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Events published.
public class Event implements Serializable {
    private String topic;
    private String title;
    private String message;
    private LocalDateTime timestamp;
    private String publisherName;

    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");

    public Event(String topic, String title, String message, String publisherName) {
        this.topic = topic;
        this.title = title;
        this.message = message;
        this.publisherName = publisherName;
        this.timestamp = LocalDateTime.now();
    }

    public String getTopic() { return topic; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getPublisherName() { return publisherName; }

    @Override
    public String toString() {
        return "[" + topic + "] From [" + publisherName + "] " + title + ": " + message + " (" + timestamp.format(TIMESTAMP_FORMATTER) + ")";
    }
}