package com.exam;

import com.mongodb.client.*;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.time.LocalDateTime;
import java.util.*;

public class MongoEventRepository implements EventRepository {
    private final MongoCollection<Document> col;

    public MongoEventRepository(MongoDatabase db) {
        this.col = db.getCollection("event");
    }

    @Override
    public Event save(Event e) {
        if (e.getId() == 0) {
            Document last = col.find().sort(new Document("id", -1)).first();
            int nextId = (last == null) ? 1 : last.getInteger("id") + 1;
            e.setId(nextId);
        }
        Document d = toDoc(e);
        d.remove("_id");
        col.insertOne(d);
        return e;
    }

    @Override
    public Optional<Event> findById(int id) {
        Document d = col.find(Filters.eq("id", id)).first();
        return d == null ? Optional.empty() : Optional.of(fromDoc(d));
    }

    @Override
    public List<Event> findAll() {
        List<Event> list = new ArrayList<>();
        for (Document d : col.find()) list.add(fromDoc(d));
        return list;
    }

    @Override
    public Event update(Event e) {
        col.updateOne(Filters.eq("id", e.getId()),
                new Document("$set", toDoc(e)));
        return e;
    }

    @Override
    public void deleteById(int id) {
        col.deleteOne(Filters.eq("id", id));
    }

    private Document toDoc(Event e) {
        return new Document("id", e.getId())
                .append("title", e.getTitle())
                .append("description", e.getDescription())
                .append("eventDate", e.getEventDate().toString())
                .append("location", e.getLocation())
                .append("creatorId", e.getCreatorId());
    }

    private Event fromDoc(Document d) {
        Event e = new Event();
        e.setId(d.getInteger("id"));
        e.setTitle(d.getString("title"));
        e.setDescription(d.getString("description"));
        e.setEventDate(LocalDateTime.parse(d.getString("eventDate")));
        e.setLocation(d.getString("location"));
        e.setCreatorId(d.getInteger("creatorId"));
        return e;
    }
}
