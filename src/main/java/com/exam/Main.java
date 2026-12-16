package com.exam;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) throws Exception {
        // ===== MongoDB connect =====
        MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase db = mongoClient.getDatabase("examdb");

        //
        EventRepository repo = new MongoEventRepository(db);

        System.out.println("=== ALL EVENTS (MongoDB) ===");
        repo.findAll().forEach(System.out::println);

        System.out.println("\n=== SAVE NEW EVENT ===");
        Event newEvent = new Event(0, "New Year Party", "Celebration",
                LocalDateTime.of(2026, 12, 31, 22, 0), "Astana", 1);
        repo.save(newEvent);
        System.out.println("Saved: " + newEvent);

        System.out.println("\n=== FIND BY ID = 1 ===");
        repo.findById(1).ifPresent(System.out::println);

        System.out.println("\n=== UPDATE ID = 1 ===");
        Event e1 = repo.findById(1).orElseThrow();
        e1.setLocation("Almaty, KazNU");
        repo.update(e1);
        System.out.println("Updated: " + e1);

        System.out.println("\n=== DELETE NEW EVENT ===");
        repo.deleteById(newEvent.getId());
        System.out.println("Deleted id=" + newEvent.getId());

        System.out.println("\n=== FINAL LIST ===");
        repo.findAll().forEach(System.out::println);

        mongoClient.close();
    }
}